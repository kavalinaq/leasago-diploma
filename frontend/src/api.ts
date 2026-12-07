export interface Offer {
  id: number;
  title: string;
  category: string | null;
  brand: string | null;
  model: string | null;
  description: string | null;
  price: number;
  imageUrl: string | null;
}

export interface OfferFilters {
  brand?: string;
  model?: string;
  minPrice?: string;
  maxPrice?: string;
}

export interface OfferPage {
  offers: Offer[];
  hasNext: boolean;
}

export interface ContactRequest {
  name: string;
  phone: string;
}

export interface AccountSession {
  username: string;
  role: "Client" | "Manager" | "RiskManager" | "ContractSpecialist" | "Administration";
}

export class SessionExpiredError extends Error {
  constructor() {
    super("Сеанс завершён. Войдите снова.");
  }
}

function apiUrl(path: string): string {
  const configuredBaseUrl = window.__LAESAGO_CONFIG__?.apiBaseUrl ?? "";
  let baseUrlEnd = configuredBaseUrl.length;
  while (baseUrlEnd > 0 && configuredBaseUrl[baseUrlEnd - 1] === "/") {
    baseUrlEnd -= 1;
  }
  const baseUrl = configuredBaseUrl.slice(0, baseUrlEnd);
  return `${baseUrl}${path}`;
}

export async function getOffers(filters: OfferFilters = {}, page = 0): Promise<OfferPage> {
  const params = new URLSearchParams({ page: String(page), size: "12" });
  for (const [key, value] of Object.entries(filters)) {
    if (value) params.set(key, value);
  }
  const response = await fetch(apiUrl(`/api/offers?${params.toString()}`), {
    credentials: "include",
  });
  if (!response.ok) {
    throw new Error("Не удалось загрузить каталог. Попробуйте ещё раз.");
  }
  return {
    offers: (await response.json()) as Offer[],
    hasNext: response.headers.get("X-Has-Next-Page") === "true",
  };
}

export async function getOffer(id: number): Promise<Offer> {
  const response = await fetch(apiUrl(`/api/offers/${id}`), {
    credentials: "include",
  });
  if (response.status === 404) {
    throw new Error("Это объявление больше недоступно.");
  }
  if (!response.ok) {
    throw new Error("Не удалось загрузить объявление. Попробуйте ещё раз.");
  }
  return response.json() as Promise<Offer>;
}

async function csrfHeader(): Promise<Record<string, string>> {
  const response = await fetch(apiUrl("/api/csrf"), { credentials: "include" });
  if (!response.ok) {
    throw new Error("Не удалось подготовить отправку запроса.");
  }
  const csrf = (await response.json()) as { headerName: string; token: string };
  return { [csrf.headerName]: csrf.token };
}

export async function submitContactRequest(input: ContactRequest): Promise<void> {
  const response = await fetch(apiUrl("/api/contact-requests"), {
    method: "POST",
    credentials: "include",
    headers: { "Content-Type": "application/json", ...(await csrfHeader()) },
    body: JSON.stringify(input),
  });
  if (!response.ok) {
    throw new Error("Не удалось отправить запрос. Попробуйте ещё раз.");
  }
}

export async function getSession(): Promise<AccountSession | null> {
  const response = await fetch(apiUrl("/api/session"), {
    credentials: "include",
    headers: { Accept: "application/json" },
  });
  if (response.status === 401) return null;
  if (!response.ok) throw new Error("Не удалось открыть личный кабинет.");
  return response.json() as Promise<AccountSession>;
}

export async function signIn(username: string, password: string): Promise<AccountSession> {
  const response = await fetch(apiUrl("/api/session"), {
    method: "POST",
    credentials: "include",
    headers: await csrfHeader(),
    body: new URLSearchParams({ username, password }),
  });
  if (response.status === 401) throw new Error("Неверное имя пользователя или пароль.");
  if (!response.ok) throw new Error("Не удалось войти. Попробуйте ещё раз.");
  const session = await getSession();
  if (!session) throw new Error("Не удалось открыть сеанс.");
  return session;
}

export async function signOut(): Promise<void> {
  const response = await fetch(apiUrl("/api/session/logout"), {
    method: "POST",
    credentials: "include",
    headers: await csrfHeader(),
  });
  if (!response.ok) throw new Error("Не удалось выйти. Попробуйте ещё раз.");
}

export async function getFavorites(): Promise<Offer[]> {
  const response = await fetch(apiUrl("/api/me/favorites"), {
    credentials: "include",
    headers: { Accept: "application/json" },
  });
  if (response.status === 401) throw new SessionExpiredError();
  if (!response.ok) throw new Error("Не удалось загрузить избранное.");
  return response.json() as Promise<Offer[]>;
}

export async function updateFavorite(id: number, save: boolean): Promise<void> {
  const response = await fetch(apiUrl(`/api/me/favorites/${id}`), {
    method: save ? "PUT" : "DELETE",
    credentials: "include",
    headers: { Accept: "application/json", ...(await csrfHeader()) },
  });
  if (response.status === 401) throw new SessionExpiredError();
  if (!response.ok) throw new Error("Не удалось обновить избранное.");
}
