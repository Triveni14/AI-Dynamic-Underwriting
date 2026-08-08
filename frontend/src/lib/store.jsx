import { createContext, useContext, useState, useCallback } from "react";
import { api, setToken, getToken } from "./api";

const StoreContext = createContext(null);

const USER_KEY = "ledgerline_user";

function loadStoredUser() {
  try {
    const raw = localStorage.getItem(USER_KEY);
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

export function StoreProvider({ children }) {
  const [user, setUser] = useState(() => (getToken() ? loadStoredUser() : null));

  const persistSession = useCallback((authResponse) => {
    const nextUser = {
      customerId: authResponse.customerId,
      name: authResponse.name,
      email: authResponse.email,
      role: authResponse.role,
    };
    setToken(authResponse.token);
    localStorage.setItem(USER_KEY, JSON.stringify(nextUser));
    setUser(nextUser);
    return nextUser;
  }, []);

  const login = useCallback(async (email, password) => {
    const res = await api.login({ email, password });
    return persistSession(res);
  }, [persistSession]);

  const register = useCallback(async ({ name, email, password, phone }) => {
    const res = await api.register({ name, email, password, phone });
    return persistSession(res);
  }, [persistSession]);

  const logout = useCallback(() => {
    setToken(null);
    localStorage.removeItem(USER_KEY);
    setUser(null);
  }, []);

  const value = { user, login, register, logout };
  return <StoreContext.Provider value={value}>{children}</StoreContext.Provider>;
}

export function useStore() {
  const ctx = useContext(StoreContext);
  if (!ctx) throw new Error("useStore must be used within StoreProvider");
  return ctx;
}
