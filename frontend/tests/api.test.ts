import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import {
  getFavorites,
  getOffer,
  getOffers,
  getSession,
  SessionExpiredError,
  signIn,
  signOut,
  submitContactRequest,
  updateFavorite,
  type Offer,
} from "../src/api";

const offer: Offer = {
  id: 1,
  title: "Test Volvo",
  category: "Car",
  brand: "Volvo",
  model: "XC60",
  description: "Test offer",
  price: 25000,
  imageUrl: null,
};

const fetchMock = vi.fn<typeof fetch>();

function response(body: unknown, status = 200, headers = new Headers()): Response {
  return {
    ok: status >= 200 && status < 300,
    status,
    headers,
    json: async () => body,
  } as Response;
}

beforeEach(() => {
  window.__LAESAGO_CONFIG__ = undefined;
  vi.stubGlobal("fetch", fetchMock);
});

afterEach(() => {
  window.__LAESAGO_CONFIG__ = undefined;
  vi.unstubAllGlobals();
  fetchMock.mockReset();
});

describe("getOffers", () => {
  it("encodes filters and the page, and reads the next-page header", async () => {
    fetchMock.mockResolvedValue(response([offer], 200, new Headers({ "X-Has-Next-Page": "true" })));

    await expect(
      getOffers({ brand: "Volvo", model: "XC60", maxPrice: "30000" }, 1),
    ).resolves.toEqual({ offers: [offer], hasNext: true });

    expect(fetchMock).toHaveBeenCalledWith(
      "/api/offers?page=1&size=12&brand=Volvo&model=XC60&maxPrice=30000",
      { credentials: "include" },
    );
  });

  it("uses the runtime API URL when configured", async () => {
    window.__LAESAGO_CONFIG__ = { apiBaseUrl: "http://localhost:8080///" };
    fetchMock.mockResolvedValue(response([offer]));

    await getOffers();

    expect(fetchMock).toHaveBeenCalledWith(
      "http://localhost:8080/api/offers?page=0&size=12",
      { credentials: "include" },
    );
  });

  it("reports catalogue request failures", async () => {
    fetchMock.mockResolvedValue(response(null, 500));

    await expect(getOffers()).rejects.toThrow("Не удалось загрузить каталог");
  });
});

describe("submitContactRequest", () => {
  const request = { name: "Guest", phone: "+375291234567" };
  const csrf = { headerName: "X-XSRF-TOKEN", token: "test-token" };

  it("fetches a CSRF token and sends it with the JSON request", async () => {
    fetchMock.mockResolvedValueOnce(response(csrf)).mockResolvedValueOnce(response(null, 204));

    await expect(submitContactRequest(request)).resolves.toBeUndefined();
    expect(fetchMock).toHaveBeenNthCalledWith(1, "/api/csrf", {
      credentials: "include",
    });
    expect(fetchMock).toHaveBeenCalledWith("/api/contact-requests", {
      method: "POST",
      credentials: "include",
      headers: { "Content-Type": "application/json", "X-XSRF-TOKEN": "test-token" },
      body: JSON.stringify(request),
    });
  });

  it("reports failed mail delivery", async () => {
    fetchMock.mockResolvedValueOnce(response(csrf)).mockResolvedValueOnce(response(null, 503));

    await expect(submitContactRequest(request)).rejects.toThrow("Не удалось отправить запрос");
  });

  it("does not submit if CSRF preparation fails", async () => {
    fetchMock.mockResolvedValueOnce(response(null, 503));

    await expect(submitContactRequest(request)).rejects.toThrow("Не удалось подготовить отправку");
    expect(fetchMock).toHaveBeenCalledTimes(1);
  });
});

describe("session and favourites", () => {
  const csrf = { headerName: "X-XSRF-TOKEN", token: "test-token" };
  const buyer = { username: "demo-buyer", role: "Client" };

  it("uses the cookie and CSRF header for sign-in and reads the new session", async () => {
    fetchMock.mockResolvedValueOnce(response(csrf))
      .mockResolvedValueOnce(response(null, 204))
      .mockResolvedValueOnce(response(buyer));
    await expect(signIn("demo-buyer", "test-password")).resolves.toEqual(buyer);
    expect(fetchMock).toHaveBeenNthCalledWith(2, "/api/session", {
      method: "POST",
      credentials: "include",
      headers: { "X-XSRF-TOKEN": "test-token" },
      body: new URLSearchParams({ username: "demo-buyer", password: "test-password" }),
    });
  });

  it("returns an anonymous session and reports other failures", async () => {
    fetchMock.mockResolvedValueOnce(response(null, 401)).mockResolvedValueOnce(response(null, 403));
    await expect(getSession()).resolves.toBeNull();
    await expect(getSession()).rejects.toThrow("Не удалось открыть личный кабинет");
  });

  it("reports invalid credentials", async () => {
    fetchMock.mockResolvedValueOnce(response(csrf)).mockResolvedValueOnce(response(null, 401));
    await expect(signIn("demo-buyer", "wrong")).rejects.toThrow("Неверное имя");
  });

  it("logs out with a CSRF-protected POST", async () => {
    fetchMock.mockResolvedValueOnce(response(csrf)).mockResolvedValueOnce(response(null, 204));
    await expect(signOut()).resolves.toBeUndefined();
    expect(fetchMock).toHaveBeenLastCalledWith("/api/session/logout", {
      method: "POST",
      credentials: "include",
      headers: { "X-XSRF-TOKEN": "test-token" },
    });
  });

  it("lists favourites and identifies an expired session", async () => {
    fetchMock.mockResolvedValueOnce(response([offer])).mockResolvedValueOnce(response(null, 401));
    await expect(getFavorites()).resolves.toEqual([offer]);
    await expect(getFavorites()).rejects.toBeInstanceOf(SessionExpiredError);
  });

  it("uses the appropriate CSRF-protected method to save and remove an offer", async () => {
    for (const [save, method] of [[true, "PUT"], [false, "DELETE"]] as const) {
      fetchMock.mockResolvedValueOnce(response(csrf)).mockResolvedValueOnce(response(null, 204));
      await updateFavorite(-1, save);
      expect(fetchMock).toHaveBeenLastCalledWith("/api/me/favorites/-1", {
        method,
        credentials: "include",
        headers: { Accept: "application/json", "X-XSRF-TOKEN": "test-token" },
      });
    }
  });
});

describe("getOffer", () => {
  it("returns an offer by id", async () => {
    fetchMock.mockResolvedValue(response(offer));

    await expect(getOffer(1)).resolves.toEqual(offer);
    expect(fetchMock).toHaveBeenCalledWith("/api/offers/1", {
      credentials: "include",
    });
  });

  it("reports missing offers separately", async () => {
    fetchMock.mockResolvedValue(response(null, 404));

    await expect(getOffer(1)).rejects.toThrow("Это объявление больше недоступно");
  });

  it("reports other detail request failures", async () => {
    fetchMock.mockResolvedValue(response(null, 500));

    await expect(getOffer(1)).rejects.toThrow("Не удалось загрузить объявление");
  });
});
