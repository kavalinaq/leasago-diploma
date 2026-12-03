import { cleanup, fireEvent, render, screen } from "@testing-library/react";
import { afterEach, expect, it, vi } from "vitest";
import ContactForm from "../src/ContactForm";
import { submitContactRequest } from "../src/api";

vi.mock("../src/api", () => ({ submitContactRequest: vi.fn() }));
const submitRequest = vi.mocked(submitContactRequest);

afterEach(() => {
  cleanup();
  submitRequest.mockReset();
});

function enterRequest(phone: string) {
  render(<ContactForm />);
  const number = screen.getByLabelText<HTMLInputElement>("Номер телефона");
  fireEvent.change(screen.getByLabelText("Ваше имя"), { target: { value: " Гость " } });
  fireEvent.change(number, { target: { value: phone } });
  fireEvent.click(screen.getByRole("button", { name: "Отправить запрос" }));
  return number;
}

it("normalizes the phone number and confirms a successful callback request", async () => {
  submitRequest.mockResolvedValue(undefined);
  const number = enterRequest("+375 (29) 123-45-67");

  expect(submitRequest).toHaveBeenCalledWith({ name: "Гость", phone: "+375291234567" });
  expect((await screen.findByRole("status")).textContent).toBe("Запрос отправлен.");
  expect(number.value).toBe("");
});

it("prompts for a valid phone number before sending a request", () => {
  enterRequest("123");

  expect(screen.getByRole("alert").textContent).toContain("7–15 цифр");
  expect(submitRequest).not.toHaveBeenCalled();
});

it("keeps the form values after delivery fails so the guest can retry", async () => {
  submitRequest.mockRejectedValue(new Error("Service unavailable"));
  const number = enterRequest("+375291234567");

  expect((await screen.findByRole("alert")).textContent).toContain("Попробуйте ещё раз.");
  expect(number.value).toBe("+375291234567");
});
