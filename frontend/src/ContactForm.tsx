import { useState, type FormEvent } from "react";
import { submitContactRequest } from "./api";

type Submission = "idle" | "sending" | "sent" | "invalid" | "failed";

export default function ContactForm() {
  const [submission, setSubmission] = useState<Submission>("idle");

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = event.currentTarget;
    const values = new FormData(form);
    const name = String(values.get("name")).trim();
    const phone = String(values.get("phone")).replaceAll(/[\s()-]/g, "");

    if (!name || !/^\+?[0-9]{7,15}$/.test(phone)) {
      setSubmission("invalid");
      return;
    }

    setSubmission("sending");
    try {
      await submitContactRequest({ name, phone });
      form.reset();
      setSubmission("sent");
    } catch {
      setSubmission("failed");
    }
  }

  return (
    <section className="contact-section" id="contacts" aria-labelledby="contact-title">
      <div>
        <h2 id="contact-title">Заказать звонок</h2>
        <p>Менеджер свяжется с вами и ответит на вопросы о лизинге.</p>
      </div>
      <form className="contact-form" onSubmit={(event) => void submit(event)}>
        <label>
          Ваше имя
          <input name="name" autoComplete="name" required maxLength={100} />
        </label>
        <label>
          Номер телефона
          <input
            name="phone"
            type="tel"
            autoComplete="tel"
            required
            maxLength={32}
            placeholder="+375 29 123-45-67"
          />
        </label>
        <button className="filter-submit" type="submit" disabled={submission === "sending"}>
          {submission === "sending" ? "Отправляем…" : "Отправить запрос"}
        </button>
        <div className="contact-status">
          {submission === "sent" && <p role="status">Запрос отправлен.</p>}
          {submission === "invalid" && <p role="alert">Укажите имя и номер телефона из 7–15 цифр.</p>}
          {submission === "failed" && <p role="alert">Не удалось отправить запрос. Попробуйте ещё раз.</p>}
        </div>
      </form>
    </section>
  );
}
