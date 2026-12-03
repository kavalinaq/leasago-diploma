import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { getOffer, getOffers, type Offer } from "../src/api";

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

function response(body: unknown, status = 200): Response {
  return {
    ok: status >= 200 && status < 300,
    status,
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
  it("encodes provided filters and requests up to 100 offers", async () => {
    fetchMock.mockResolvedValue(response([offer]));

    await expect(
      getOffers({ brand: "Volvo", model: "XC60", maxPrice: "30000" }),
    ).resolves.toEqual([offer]);

    expect(fetchMock).toHaveBeenCalledWith(
      "/api/offers?brand=Volvo&model=XC60&maxPrice=30000&size=100",
      { credentials: "include" },
    );
  });

  it("uses the runtime API URL when configured", async () => {
    window.__LAESAGO_CONFIG__ = { apiBaseUrl: "http://localhost:8080///" };
    fetchMock.mockResolvedValue(response([offer]));

    await getOffers();

    expect(fetchMock).toHaveBeenCalledWith(
      "http://localhost:8080/api/offers?size=100",
      { credentials: "include" },
    );
  });

  it("reports catalogue request failures", async () => {
    fetchMock.mockResolvedValue(response(null, 500));

    await expect(getOffers()).rejects.toThrow("Не удалось загрузить каталог");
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
