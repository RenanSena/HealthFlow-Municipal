import { createContext, useContext, useEffect, useState, ReactNode } from "react";
import { API_BASE_URL } from "../config";

interface Municipality {
  name: string;
  legalDisclaimer: string;
  supportEmail: string;
}

interface MunicipalityContextType {
  municipality: Municipality | null;
  loading: boolean;
}

const MunicipalityContext = createContext<MunicipalityContextType>({
  municipality: null,
  loading: true,
});

export function useMunicipality() {
  return useContext(MunicipalityContext);
}

interface MunicipalityProviderProps {
  children: ReactNode;
}

export function MunicipalityProvider({ children }: MunicipalityProviderProps) {
  const [municipality, setMunicipality] = useState<Municipality | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetch(`${API_BASE_URL}/api/public/municipality`)
      .then((res) => {
        if (!res.ok) throw new Error("Failed to fetch municipality");
        return res.json();
      })
      .then((data) => {
        setMunicipality(data);
      })
      .catch((err) => {
        console.error("Failed to load municipality config:", err);
        setMunicipality({
          name: "HealthFlow Municipal",
          legalDisclaimer: "",
          supportEmail: "",
        });
      })
      .finally(() => {
        setLoading(false);
      });
  }, []);

  return (
    <MunicipalityContext.Provider value={{ municipality, loading }}>
      {children}
    </MunicipalityContext.Provider>
  );
}
