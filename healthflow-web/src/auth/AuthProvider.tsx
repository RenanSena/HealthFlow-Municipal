import { createContext, useContext, useEffect, useState, useRef, ReactNode } from "react";
import { keycloak } from "./keycloak";

interface AuthContextType {
  token: string | null;
  username: string | null;
  logout: () => void;
}

const AuthContext = createContext<AuthContextType | null>(null);

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error("useAuth must be used within AuthProvider");
  }
  return context;
}

interface AuthProviderProps {
  children: ReactNode;
}

export function AuthProvider({ children }: AuthProviderProps) {
  const [token, setToken] = useState<string | null>(null);
  const [username, setUsername] = useState<string | null>(null);
  const [initialized, setInitialized] = useState(false);
  const didInit = useRef(false);

  useEffect(() => {
    if (didInit.current) return;
    didInit.current = true;

    keycloak
      .init({ 
        onLoad: "login-required",
        checkLoginIframe: false,
        pkceMethod: "S256"
      })
      .then((authenticated) => {
        console.log("Keycloak authenticated:", authenticated);
        if (authenticated) {
          setToken(keycloak.token || null);
          setUsername(keycloak.tokenParsed?.preferred_username || null);
        }
        setInitialized(true);
      })
      .catch((err) => {
        console.error("Keycloak init error:", err);
        setInitialized(true);
      });
  }, []);

  useEffect(() => {
    if (!initialized || !keycloak.authenticated) return;

    const interval = setInterval(() => {
      keycloak
        .updateToken(30)
        .then((refreshed) => {
          if (refreshed) {
            setToken(keycloak.token || null);
          }
        })
        .catch(() => {
          console.error("Failed to refresh token");
          keycloak.logout();
        });
    }, 10000);

    return () => clearInterval(interval);
  }, [initialized]);

  const logout = () => {
    keycloak.logout({ redirectUri: window.location.origin });
  };

  if (!initialized) {
    return (
      <div style={{ display: "flex", justifyContent: "center", alignItems: "center", height: "100vh" }}>
        Loading...
      </div>
    );
  }

  if (!keycloak.authenticated) {
    return (
      <div style={{ display: "flex", justifyContent: "center", alignItems: "center", height: "100vh" }}>
        Redirecting to login...
      </div>
    );
  }

  return (
    <AuthContext.Provider value={{ token, username, logout }}>
      {children}
    </AuthContext.Provider>
  );
}
