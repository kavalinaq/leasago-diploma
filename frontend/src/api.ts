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

export async function submitContactRequest(input: ContactRequest): Promise<void> {
  const csrfResponse = await fetch(apiUrl("/api/contact-requests/csrf"), {
    credentials: "include",
  });
  if (!csrfResponse.ok) {
    throw new Error("Не удалось подготовить отправку запроса.");
  }
  const csrf = (await csrfResponse.json()) as { headerName: string; token: string };

  const response = await fetch(apiUrl("/api/contact-requests"), {
    method: "POST",
    credentials: "include",
    headers: { "Content-Type": "application/json", [csrf.headerName]: csrf.token },
    body: JSON.stringify(input),
  });
  if (!response.ok) {
    throw new Error("Не удалось отправить запрос. Попробуйте ещё раз.");
  }
}
