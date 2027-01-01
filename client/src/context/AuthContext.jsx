// The logged-in user and the login token. It also has the functions login, register and logout.
import { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  clearStoredAuth,
  fetchCurrentUser,
  getStoredToken,
  loginUser,
  registerUser,
  setUnauthorizedHandler,
  TOKEN_STORAGE_KEY,
  USER_STORAGE_KEY,
} from '@/services/api';

const AuthContext = createContext(null);

function readStoredUser() {
  try {
    const raw = localStorage.getItem(USER_STORAGE_KEY);
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

export function AuthProvider({ children }) {
  const navigate = useNavigate();
  const [token, setToken] = useState(() => getStoredToken());
  const [user, setUser] = useState(() => readStoredUser());
  const [loading, setLoading] = useState(() => Boolean(getStoredToken()));

  const persistSession = useCallback((nextToken, nextUser) => {
    setToken(nextToken);
    setUser(nextUser);
    try {
      localStorage.setItem(TOKEN_STORAGE_KEY, nextToken);
      localStorage.setItem(USER_STORAGE_KEY, JSON.stringify(nextUser));
    } catch {
      // Ignore storage errors
    }
  }, []);

  const logout = useCallback(
    (redirectPath = '/login') => {
      clearStoredAuth();
      setToken('');
      setUser(null);
      if (redirectPath) {
        navigate(redirectPath, { replace: true });
      }
    },
    [navigate]
  );

  useEffect(() => {
    setUnauthorizedHandler(() => {
      clearStoredAuth();
      setToken('');
      setUser(null);
      navigate('/login', { replace: true });
    });
    return () => setUnauthorizedHandler(null);
  }, [navigate]);

  useEffect(() => {
    let active = true;
    const existingToken = getStoredToken();

    if (!existingToken) {
      setLoading(false);
      return () => {
        active = false;
      };
    }

    fetchCurrentUser()
      .then((currentUser) => {
        if (!active) return;
        setUser(currentUser);
        try {
          localStorage.setItem(USER_STORAGE_KEY, JSON.stringify(currentUser));
        } catch {
          // Ignore storage errors
        }
      })
      .catch(() => {
        if (!active) return;
        clearStoredAuth();
        setToken('');
        setUser(null);
      })
      .finally(() => {
        if (active) setLoading(false);
      });

    return () => {
      active = false;
    };
  }, []);

  const login = useCallback(
    async (credentials) => {
      const data = await loginUser(credentials);
      persistSession(data.token, data.user);
      return data;
    },
    [persistSession]
  );

  const register = useCallback(
    async (payload) => {
      const data = await registerUser(payload);
      persistSession(data.token, data.user);
      return data;
    },
    [persistSession]
  );

  return (
    <AuthContext.Provider
      value={{
        user,
        token,
        loading,
        login,
        register,
        logout,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return ctx;
}
