import {
  cleanup,
  fireEvent,
  render,
  screen,
  waitFor,
  within,
} from "@testing-library/react";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import App from "../src/App";
import { getOffer, getOffers, type Offer } from "../src/api";

vi.mock("../src/api", () => ({
  getOffer: vi.fn(),
  getOffers: vi.fn(),
}));

const offer: Offer = {
  id: 1,
  title: "Test Volvo XC60",
  category: null,
  brand: null,
  model: null,
  description: null,
  price: 25000,
  imageUrl: null,
};

const mockGetOffer = vi.mocked(getOffer);
const mockGetOffers = vi.mocked(getOffers);

beforeEach(() => {
  mockGetOffer.mockResolvedValue(offer);
  mockGetOffers.mockResolvedValue([offer]);
});

afterEach(() => {
  cleanup();
  vi.clearAllMocks();
});

describe("catalogue", () => {
  it("shows offers and opens their details", async () => {
    render(<App />);

    expect(await screen.findByText(offer.title)).toBeTruthy();
    expect(screen.getByText("Автомобиль")).toBeTruthy();
    expect(screen.getByText("Предложение")).toBeTruthy();

    fireEvent.click(screen.getByRole("button", { name: "Подробнее" }));
    await screen.findByText("Стоимость автомобиля");
    expect(
      within(screen.getByRole("dialog")).getByRole("heading", {
        name: offer.title,
      }),
    ).toBeTruthy();

    fireEvent.click(screen.getByRole("button", { name: "Закрыть" }));
    expect(screen.queryByRole("dialog")).toBeNull();
  });

  it("uses the offer image in the card and details", async () => {
    const offerWithImage = { ...offer, imageUrl: "/volvo.jpg" };
    mockGetOffers.mockResolvedValueOnce([offerWithImage]);
    mockGetOffer.mockResolvedValueOnce(offerWithImage);
    render(<App />);

    expect(await screen.findAllByRole("img", { name: offer.title })).toHaveLength(
      1,
    );
    fireEvent.click(screen.getByRole("button", { name: "Подробнее" }));

    await waitFor(() =>
      expect(
        within(screen.getByRole("dialog")).getByRole("img", {
          name: offer.title,
        }),
      ).toBeTruthy(),
    );
  });

  it("applies valid search filters", async () => {
    render(<App />);
    await screen.findByText(offer.title);

    fireEvent.change(screen.getByLabelText("Марка"), {
      target: { value: "Volvo" },
    });
    fireEvent.change(screen.getByLabelText("Модель"), {
      target: { value: "XC60" },
    });
    fireEvent.change(screen.getByLabelText("Цена от, BYN"), {
      target: { value: "1000" },
    });
    fireEvent.change(screen.getByLabelText("Цена до, BYN"), {
      target: { value: "30000" },
    });
    fireEvent.click(screen.getByRole("button", { name: "Применить фильтры" }));

    await waitFor(() =>
      expect(mockGetOffers).toHaveBeenLastCalledWith({
        brand: "Volvo",
        model: "XC60",
        minPrice: "1000",
        maxPrice: "30000",
      }),
    );
  });

  it("rejects a minimum price above the maximum", async () => {
    render(<App />);
    await screen.findByText(offer.title);

    fireEvent.change(screen.getByLabelText("Цена от, BYN"), {
      target: { value: "30000" },
    });
    fireEvent.change(screen.getByLabelText("Цена до, BYN"), {
      target: { value: "10000" },
    });
    fireEvent.click(screen.getByRole("button", { name: "Применить фильтры" }));

    expect(
      await screen.findByText("Цена «от» не может быть выше цены «до»."),
    ).toBeTruthy();
    expect(mockGetOffers).toHaveBeenCalledTimes(1);
  });

  it("shows an empty state and resets filters", async () => {
    mockGetOffers.mockResolvedValueOnce([]);
    render(<App />);

    expect(await screen.findByText("Пока ничего не нашлось")).toBeTruthy();
    fireEvent.click(screen.getByRole("button", { name: "Сбросить фильтры" }));

    await waitFor(() => expect(screen.getByText(offer.title)).toBeTruthy());
    expect(mockGetOffers).toHaveBeenCalledTimes(2);
  });

  it("shows an API error and retries the catalogue request", async () => {
    mockGetOffers.mockRejectedValueOnce(new Error("Service unavailable"));
    render(<App />);

    expect((await screen.findByRole("alert")).textContent).toContain(
      "Service unavailable",
    );
    fireEvent.click(screen.getByRole("button", { name: "Обновить" }));

    expect(await screen.findByText(offer.title)).toBeTruthy();
  });

  it("uses a fallback for non-Error failures", async () => {
    mockGetOffers.mockRejectedValueOnce("unexpected failure");
    render(<App />);

    expect((await screen.findByRole("alert")).textContent).toContain(
      "Не удалось загрузить каталог",
    );
  });

  it("shows errors when an offer cannot be opened", async () => {
    mockGetOffer.mockRejectedValueOnce(new Error("Offer unavailable"));
    render(<App />);
    await screen.findByText(offer.title);

    fireEvent.click(screen.getByRole("button", { name: "Подробнее" }));

    expect((await screen.findByRole("alert")).textContent).toContain(
      "Offer unavailable",
    );
  });
});
