import { ReactNode } from "react";
import { useMunicipality } from "../context/MunicipalityContext";
import "./AppLayout.css";

interface AppLayoutProps {
  children: ReactNode;
}

export function AppLayout({ children }: AppLayoutProps) {
  const { municipality, loading } = useMunicipality();

  if (loading) {
    return (
      <div className="app-loading">
        Loading...
      </div>
    );
  }

  return (
    <div className="app-layout">
      <header className="app-header">
        <div className="header-brand">
          <span className="brand-name">{municipality?.name || "HealthFlow Municipal"}</span>
        </div>
      </header>

      <main className="app-main">
        {children}
      </main>

      {municipality?.legalDisclaimer && (
        <footer className="app-footer">
          <p className="legal-disclaimer">{municipality.legalDisclaimer}</p>
          {municipality.supportEmail && (
            <p className="support-email">
              Suporte: <a href={`mailto:${municipality.supportEmail}`}>{municipality.supportEmail}</a>
            </p>
          )}
        </footer>
      )}
    </div>
  );
}
