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
  submitContactRequest: vi.fn(),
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
  mockGetOffers.mockResolvedValue({ offers: [offer], hasNext: false });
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
    mockGetOffers.mockResolvedValueOnce({ offers: [offerWithImage], hasNext: false });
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

  it("shows a fallback if a listing image fails to load", async () => {
    mockGetOffers.mockResolvedValueOnce({
      offers: [{ ...offer, imageUrl: "/missing.webp" }],
      hasNext: false,
    });
    render(<App />);

    fireEvent.error(await screen.findByRole("img", { name: offer.title }));

    expect(screen.queryByRole("img", { name: offer.title })).toBeNull();
    expect(screen.getByRole("button", { name: `Подробнее: ${offer.title}` })).toBeTruthy();
  });

  it("browses filtered pages and resets to page one when the filters change", async () => {
    mockGetOffers
      .mockResolvedValueOnce({ offers: [offer], hasNext: false })
      .mockResolvedValueOnce({ offers: [offer], hasNext: true })
      .mockResolvedValueOnce({
        offers: [{ ...offer, id: 2, title: "Next Volvo" }],
        hasNext: false,
      })
      .mockResolvedValueOnce({ offers: [offer], hasNext: true });
    render(<App />);
    await screen.findByText(offer.title);

    fireEvent.change(screen.getByLabelText("Марка"), { target: { value: "Volvo" } });
    fireEvent.click(screen.getByRole("button", { name: "Применить фильтры" }));
    fireEvent.click(await screen.findByRole("button", { name: "Далее" }));
    expect(await screen.findByText("Next Volvo")).toBeTruthy();
    expect(screen.getByText("Страница 2")).toBeTruthy();
    expect(mockGetOffers).toHaveBeenLastCalledWith(expect.objectContaining({ brand: "Volvo" }), 1);

    fireEvent.click(screen.getByRole("button", { name: "Назад" }));
    expect(await screen.findByText("Страница 1")).toBeTruthy();

    fireEvent.click(screen.getByRole("button", { name: "Далее" }));
    await screen.findByText(offer.title);
    fireEvent.change(screen.getByLabelText("Марка"), { target: { value: "Toyota" } });
    fireEvent.click(screen.getByRole("button", { name: "Применить фильтры" }));
    expect(mockGetOffers).toHaveBeenLastCalledWith(expect.objectContaining({ brand: "Toyota" }), 0);
    await screen.findByText(offer.title);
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
      }, 0),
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
    mockGetOffers.mockResolvedValueOnce({ offers: [], hasNext: false });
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
