import type { FormEvent } from "react";
import type { useAccount } from "./useAccount";

interface AccountPanelProps {
  account: ReturnType<typeof useAccount>;
  showOffer: (id: number) => void;
}

export default function AccountPanel({ account, showOffer }: Readonly<AccountPanelProps>) {
  const { session, favorites, checking, busy, error, failedOffer } = account;

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = event.currentTarget;
    const data = new FormData(form);
    const password = form.elements.namedItem("password");
    if (password instanceof HTMLInputElement) password.value = "";
    void account.login(String(data.get("username")).trim(), String(data.get("password")));
  }

  return (
    <section className="account-section" id="account" aria-labelledby="account-title">
      <div className="account-heading">
        <h2 id="account-title">Личный кабинет</h2>
        {session && (
          <div className="account-identity">
            <span>{session.username}</span>
            <button className="text-button" type="button" disabled={busy} onClick={() => void account.logout()}>
              Выйти
            </button>
          </div>
        )}
      </div>

      {error && failedOffer === null && <p className="account-error" role="alert">{error}</p>}
      {error && failedOffer !== null && !session && <p className="account-error">{error}</p>}
      {checking ? (
        <p role="status">Проверяем сеанс…</p>
      ) : !session ? (
        <form className="account-form" onSubmit={submit}>
          <p>Войдите с демо-аккаунтом LaesaGo.</p>
          <label>
            Имя пользователя
            <input name="username" autoComplete="username" placeholder="demo-buyer" required />
          </label>
          <label>
            Пароль
            <input name="password" type="password" autoComplete="current-password" required />
          </label>
          <button className="filter-submit" type="submit" disabled={busy}>Войти</button>
          {error && (
            <button className="text-button" type="button" disabled={busy} onClick={() => void account.refresh()}>
              Проверить сеанс
            </button>
          )}
        </form>
      ) : session.role === "Client" && (
        <div className="saved-offers">
          <h3>Избранное</h3>
          {!favorites ? (
            <>
              <p>Не удалось загрузить избранное.</p>
              <button className="text-button" type="button" disabled={busy} onClick={() => void account.refresh()}>
                Повторить
              </button>
            </>
          ) : favorites.length === 0 ? (
            <p>Сохранённые объявления появятся здесь. <a href="#catalog">Перейти в каталог</a></p>
          ) : (
            <ul className="saved-offer-list">
              {favorites.map((offer) => (
                <li key={offer.id}>
                  <button className="saved-offer-title" type="button" onClick={() => showOffer(offer.id)}>
                    {offer.title}
                  </button>
                  <button
                    className="text-button"
                    type="button"
                    disabled={busy}
                    onClick={() => account.changeFavorite(offer, false)}
                    aria-label={`Удалить из избранного: ${offer.title}`}
                  >
                    Удалить
                  </button>
                </li>
              ))}
            </ul>
          )}
          {failedOffer !== null && <p className="account-error">{error}</p>}
        </div>
      )}
    </section>
  );
}
