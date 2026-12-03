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

function apiUrl(path: string): string {
  const baseUrl = window.__LAESAGO_CONFIG__?.apiBaseUrl.replace(/\/+$/, "") ?? "";
  return `${baseUrl}${path}`;
}

export async function getOffers(filters: OfferFilters = {}): Promise<Offer[]> {
  const params = new URLSearchParams();
  for (const [key, value] of Object.entries(filters)) {
    if (value) params.set(key, value);
  }
  params.set("size", "100");

  const response = await fetch(apiUrl(`/api/offers?${params.toString()}`), {
    credentials: "include",
  });
  if (!response.ok) {
    throw new Error("Не удалось загрузить каталог. Попробуйте ещё раз.");
  }
  return response.json() as Promise<Offer[]>;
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
