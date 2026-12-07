import { useEffect, useState } from "react";
import {
  getFavorites,
  getSession,
  SessionExpiredError,
  signIn,
  signOut,
  updateFavorite,
  type AccountSession,
  type Offer,
} from "./api";

type AccountData = { session: AccountSession | null; favorites: Offer[] | null };
const guest: AccountData = { session: null, favorites: null };

async function loadFavorites(session: AccountSession | null): Promise<AccountData> {
  if (session?.role !== "Client") return { session, favorites: null };
  try {
    return { session, favorites: await getFavorites() };
  } catch (error) {
    if (error instanceof SessionExpiredError) return guest;
    return { session, favorites: null };
  }
}

export function useAccount() {
  const [data, setData] = useState<AccountData>(guest);
  const [checking, setChecking] = useState(true);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const [failedOffer, setFailedOffer] = useState<number | null>(null);

  useEffect(() => {
    let active = true;
    getSession()
      .then(loadFavorites)
      .then((account) => { if (active) setData(account); })
      .catch(() => { if (active) setError("Не удалось проверить сеанс."); })
      .finally(() => { if (active) setChecking(false); });
    return () => { active = false; };
  }, []);

  async function act(action: () => Promise<AccountData>, offerId?: number) {
    setBusy(true);
    setError("");
    setFailedOffer(null);
    try {
      setData(await action());
    } catch (cause) {
      if (cause instanceof SessionExpiredError) {
        setData(guest);
      }
      setError(cause instanceof Error ? cause.message : "Попробуйте ещё раз.");
      setFailedOffer(offerId ?? null);
    } finally {
      setBusy(false);
    }
  }

  return {
    ...data,
    checking,
    busy,
    error,
    failedOffer,
    login: (username: string, password: string) =>
      act(async () => loadFavorites(await signIn(username, password))),
    logout: () => act(async () => {
      await signOut();
      return guest;
    }),
    refresh: () => act(async () => loadFavorites(await getSession())),
    changeFavorite: (offer: Offer, save: boolean) => {
      const { session, favorites } = data;
      if (!session || !favorites || busy) return;
      void act(async () => {
        await updateFavorite(offer.id, save);
        const remaining = favorites.filter((item) => item.id !== offer.id);
        return { session, favorites: save ? [...remaining, offer] : remaining };
      }, offer.id);
    },
  };
}
