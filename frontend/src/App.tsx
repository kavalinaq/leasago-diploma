import { useEffect, useState, type FormEvent } from "react";
import { getOffer, getOffers, type Offer } from "./api";
import AccountPanel from "./AccountPanel";
import ContactForm from "./ContactForm";
import { useAccount } from "./useAccount";

const currency = new Intl.NumberFormat("ru-BY", {
  style: "currency",
  currency: "BYN",
  minimumFractionDigits: 0,
  maximumFractionDigits: 2,
});

const emptyFilters = { brand: "", model: "", minPrice: "", maxPrice: "" };

function App() {
  const account = useAccount();
  const [offers, setOffers] = useState<Offer[]>([]);
  const [hasNext, setHasNext] = useState(false);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [selectedOffer, setSelectedOffer] = useState<Offer | null>(null);
  const [detailLoading, setDetailLoading] = useState(false);
  const [filters, setFilters] = useState(emptyFilters);
  const [search, setSearch] = useState({ filters: emptyFilters, page: 0 });

  useEffect(() => {
    let active = true;

    getOffers(search.filters, search.page)
      .then((result) => {
        if (active) {
          setOffers(result.offers);
          setHasNext(result.hasNext);
        }
      })
      .catch((cause: unknown) => {
        if (active) {
          setError(
            cause instanceof Error
              ? cause.message
              : "Не удалось загрузить каталог. Попробуйте ещё раз.",
          );
        }
      })
      .finally(() => {
        if (active) setLoading(false);
      });

    return () => {
      active = false;
    };
  }, [search]);

  async function openOffer(id: number) {
    setSelectedOffer(null);
    setDetailLoading(true);
    try {
      setSelectedOffer(await getOffer(id));
    } catch (cause) {
      setError(
        cause instanceof Error
          ? cause.message
          : "Не удалось загрузить объявление.",
      );
    } finally {
      setDetailLoading(false);
    }
  }

  function submitFilters(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (
      filters.minPrice &&
      filters.maxPrice &&
      Number(filters.minPrice) > Number(filters.maxPrice)
    ) {
      setError("Цена «от» не может быть выше цены «до».");
      return;
    }
    loadPage(filters, 0);
  }

  function clearFilters() {
    setFilters(emptyFilters);
    loadPage(emptyFilters, 0);
  }

  function loadPage(nextFilters: typeof emptyFilters, page: number) {
    setLoading(true);
    setError("");
    setSearch({ filters: nextFilters, page });
  }

  return (
    <>
      <header className="site-header">
        <a className="wordmark" href="#" aria-label="LaesaGo — на главную">
          <span className="wordmark-icon" aria-hidden="true">
            L
          </span>
          LaesaGo
        </a>
        <nav className="main-nav" aria-label="Главная навигация">
          <a href="#catalog">Каталог</a>
          <a href="#how-it-works">Как это работает</a>
          <a href="#contacts">Контакты</a>
        </nav>
        <a className="header-cta" href="#account">
          Личный кабинет <span aria-hidden="true">↗</span>
        </a>
      </header>

      <main>
        <section className="hero">
          <div className="hero-copy">
            <p className="eyebrow"><span /> Лизинг, который движет вперёд</p>
            <h1>
              Ваш следующий
              <br />
              шаг — <em>за рулём.</em>
            </h1>
            <p className="hero-description">
              Выберите автомобиль, который подходит именно вам. Начните с
              простого — посмотрите, что есть в каталоге.
            </p>
            <a className="primary-button" href="#catalog">
              Смотреть автомобили <span aria-hidden="true">↓</span>
            </a>
            <div className="hero-note">
              <span className="note-icon" aria-hidden="true">✳</span>
              <span>Подберём понятный путь<br />к вашему автомобилю</span>
            </div>
          </div>
          <div className="hero-art" aria-label="Иллюстрация автомобиля">
            <div className="art-sun" />
            <div className="art-road" />
            <div className="art-caption">
              <span>Новый маршрут</span>
              <strong>начинается здесь</strong>
            </div>
            <svg className="hero-car" viewBox="0 0 640 300" role="img" aria-label="Автомобиль">
              <path d="M92 195h35l36-72c11-22 29-34 55-37l118-13c26-3 49 6 68 27l79 89 47 15c17 6 26 18 26 36v18H79v-30c0-19 4-29 13-33Z" fill="#162d27" />
              <path d="m187 123-33 66h133v-92l-69 8c-13 2-23 7-31 18Zm120-29v95h178l-67-76c-12-13-26-20-44-21l-67 2Z" fill="#c6d9cd" />
              <path d="M85 215h486" stroke="#f2a765" strokeWidth="8" strokeLinecap="round" />
              <circle cx="181" cy="247" r="37" fill="#f3f1e9" />
              <circle cx="181" cy="247" r="20" fill="#162d27" />
              <circle cx="480" cy="247" r="37" fill="#f3f1e9" />
              <circle cx="480" cy="247" r="20" fill="#162d27" />
            </svg>
            <div className="art-stamp">ТВОЙ ПУТЬ<br /><b>НАЧИНАЕТСЯ</b></div>
          </div>
          <div className="hero-index">01 <span>/</span> 04</div>
        </section>

        <section className="catalog-section" id="catalog">
          <div className="section-heading">
            <div>
              <p className="eyebrow"><span /> Выбери свой маршрут</p>
              <h2>Автомобили в каталоге</h2>
            </div>
            <p className="section-intro">
              Найдите вариант для города, путешествий и всего, что впереди.
            </p>
          </div>

          <form className="filter-bar" onSubmit={submitFilters}>
            <label>
              <span>Марка</span>
              <input
                value={filters.brand}
                onChange={(event) =>
                  setFilters({ ...filters, brand: event.target.value })
                }
                placeholder="Например, Volvo"
              />
            </label>
            <label>
              <span>Модель</span>
              <input
                value={filters.model}
                onChange={(event) =>
                  setFilters({ ...filters, model: event.target.value })
                }
                placeholder="Например, XC60"
              />
            </label>
            <label>
              <span>Цена от, BYN</span>
              <input
                type="number"
                min="0"
                step="0.01"
                value={filters.minPrice}
                onChange={(event) =>
                  setFilters({ ...filters, minPrice: event.target.value })
                }
                placeholder="0"
              />
            </label>
            <label>
              <span>Цена до, BYN</span>
              <input
                type="number"
                min="0"
                step="0.01"
                value={filters.maxPrice}
                onChange={(event) =>
                  setFilters({ ...filters, maxPrice: event.target.value })
                }
                placeholder="Без ограничений"
              />
            </label>
            <button className="filter-submit" type="submit" aria-label="Применить фильтры">
              <span>Найти</span><span aria-hidden="true">↗</span>
            </button>
          </form>

          {error && (
            <div className="notice error-notice" role="alert">
              <span>{error}</span>
              <button
                onClick={() => loadPage(search.filters, search.page)}
              >
                Обновить
              </button>
            </div>
          )}

          {loading ? (
            <div className="catalog-message" role="status">Загружаем автомобили…</div>
          ) : !error && offers.length === 0 ? (
            <div className="catalog-message empty-state">
              <span className="empty-icon" aria-hidden="true">⌕</span>
              <h3>Пока ничего не нашлось</h3>
                <p>{search.page > 0 ? "Перейдите на предыдущую страницу." : "Попробуйте изменить параметры поиска."}</p>
              <button className="text-button" onClick={clearFilters}>Сбросить фильтры</button>
            </div>
          ) : (
            <div className="offer-grid">
              {offers.map((offer) => (
                <article className="offer-card" key={offer.id}>
                  <button
                    className="offer-visual"
                    onClick={() => void openOffer(offer.id)}
                    aria-label={`Подробнее: ${offer.title}`}
                  >
                    <OfferImage offer={offer} />
                    <span className="offer-category">{offer.category === "Car" ? "Автомобиль" : offer.category || "Автомобиль"}</span>
                    <span className="visual-arrow" aria-hidden="true">↗</span>
                  </button>
                  <div className="offer-content">
                    <p className="offer-make">
                      {[offer.brand, offer.model].filter(Boolean).join(" ") || "Предложение"}
                    </p>
                    <h3>{offer.title}</h3>
                    <p className="offer-description">
                      {offer.description || "Подробности об автомобиле уточняйте у менеджера."}
                    </p>
                    <div className="offer-footer">
                      <div>
                        <span className="price-label">Стоимость</span>
                        <strong>{currency.format(offer.price)}</strong>
                      </div>
                      <div className="offer-actions">
                        <FavoriteControl offer={offer} account={account} />
                        <button className="details-button" onClick={() => void openOffer(offer.id)}>
                          Подробнее <span aria-hidden="true">↗</span>
                        </button>
                      </div>
                    </div>
                    {account.failedOffer === offer.id && <p className="account-error" role="alert">{account.error}</p>}
                  </div>
                </article>
              ))}
            </div>
          )}
          {(search.page > 0 || hasNext) && (
            <nav className="catalog-pages" aria-label="Страницы каталога">
              <button
                type="button"
                className="text-button"
                disabled={loading || search.page === 0}
                onClick={() => loadPage(search.filters, search.page - 1)}
              >
                Назад
              </button>
              <span>Страница {search.page + 1}</span>
              <button
                type="button"
                className="text-button"
                disabled={loading || !hasNext || Boolean(error)}
                onClick={() => loadPage(search.filters, search.page + 1)}
              >
                Далее
              </button>
            </nav>
          )}
        </section>

        <AccountPanel account={account} showOffer={(id) => void openOffer(id)} />

        <section className="how-section" id="how-it-works">
          <div>
            <p className="eyebrow"><span /> Всё по шагам</p>
            <h2>Начать проще,<br /><em>чем кажется.</em></h2>
          </div>
          <div className="steps">
            <div className="step">
              <span>01</span><div><h3>Выберите автомобиль</h3><p>Посмотрите доступные предложения и найдите то, что подходит.</p></div>
            </div>
            <div className="step">
              <span>02</span><div><h3>Обсудите условия</h3><p>Наш менеджер поможет разобраться в деталях и ответит на вопросы.</p></div>
            </div>
            <div className="step">
              <span>03</span><div><h3>Двигайтесь вперёд</h3><p>Подготовим документы и поможем оформить договор лизинга.</p></div>
            </div>
          </div>
        </section>
        <ContactForm />
      </main>

      <footer>
        <a className="wordmark footer-brand" href="#">
          <span className="wordmark-icon" aria-hidden="true">L</span>
          LaesaGo
        </a>
        <p>Ваш путь начинается здесь.</p>
        <span>© LaesaGo</span>
      </footer>

      {(selectedOffer || detailLoading) && (
        <div className="modal-backdrop">
          <section
            className="offer-modal"
            role="dialog"
            aria-modal="true"
            aria-labelledby="modal-title"
          >
            <button
              className="modal-close"
              onClick={() => setSelectedOffer(null)}
              aria-label="Закрыть"
            >×</button>
            {detailLoading ? (
              <p className="catalog-message">Загружаем объявление…</p>
            ) : selectedOffer ? (
              <>
                <div className="modal-visual">
                  <OfferImage offer={selectedOffer} />
                </div>
                <p className="offer-make">
                  {[selectedOffer.brand, selectedOffer.model].filter(Boolean).join(" ")}
                </p>
                <h2 id="modal-title">{selectedOffer.title}</h2>
                <p className="modal-description">
                  {selectedOffer.description || "Подробности об автомобиле уточняйте у менеджера."}
                </p>
                <div className="modal-price">
                  <span>Стоимость автомобиля</span>
                  <strong>{currency.format(selectedOffer.price)}</strong>
                </div>
                <p className="modal-note">
                  Условия лизинга рассчитываются индивидуально.
                </p>
                <a className="details-button" href="#contacts" onClick={() => setSelectedOffer(null)}>
                  Заказать звонок <span aria-hidden="true">↗</span>
                </a>
              </>
            ) : null}
          </section>
        </div>
      )}
    </>
  );
}

function FavoriteControl({ offer, account }: Readonly<{
  offer: Offer;
  account: ReturnType<typeof useAccount>;
}>) {
  if (account.checking) return null;
  if (!account.session) {
    return (
      <a className="favorite-control" href="#account" aria-label={`Войти, чтобы сохранить: ${offer.title}`}>
        <span aria-hidden="true">♡</span>
      </a>
    );
  }
  if (account.session.role !== "Client") return null;

  const saved = account.favorites?.some((item) => item.id === offer.id) ?? false;
  return (
    <button
      className="favorite-control"
      type="button"
      aria-pressed={saved}
      aria-label={`Избранное: ${offer.title}`}
      disabled={account.busy || !account.favorites}
      onClick={() => account.changeFavorite(offer, !saved)}
    >
      <span aria-hidden="true">{saved ? "♥" : "♡"}</span>
    </button>
  );
}

function OfferImage({ offer }: Readonly<{ offer: Offer }>) {
  const [failedUrl, setFailedUrl] = useState<string | null>(null);

  if (!offer.imageUrl || offer.imageUrl === failedUrl) {
    return <CarIllustration />;
  }

  return (
    <img src={offer.imageUrl} alt={offer.title} onError={() => setFailedUrl(offer.imageUrl)} />
  );
}

function CarIllustration() {
  return (
    <div className="car-placeholder" aria-hidden="true">
      <span className="placeholder-sun" />
      <svg viewBox="0 0 400 180">
        <path d="M48 117h25l26-48c8-15 20-23 38-25l76-8c19-2 34 4 48 19l54 62 33 11c11 4 17 12 17 24v11H39v-20c0-13 3-20 9-26Z" fill="#18332b" />
        <path d="m110 77-24 40h95V52l-47 5c-10 1-18 8-24 20Zm85-26v66h111l-47-51c-8-9-18-14-31-15l-33 0Z" fill="#d2e0d5" />
        <circle cx="111" cy="151" r="22" fill="#f6f7f4" /><circle cx="111" cy="151" r="12" fill="#18332b" />
        <circle cx="306" cy="151" r="22" fill="#f6f7f4" /><circle cx="306" cy="151" r="12" fill="#18332b" />
      </svg>
    </div>
  );
}

export default App;
