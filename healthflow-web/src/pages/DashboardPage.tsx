import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { useAuth } from "../auth/AuthProvider";
import { httpGet, downloadFile } from "../api/http";
import "./DashboardPage.css";

interface DashboardSummary {
  totalOpen: number;
  totalBreached: number;
  totalCritical: number;
  avgCompletionHours: number;
  breachRate: number;
}

interface HealthRequest {
  id: string;
  citizenId: string;
  requestType: string;
  priority: string;
  status: string;
  channel: string;
  createdAt: string;
  dueAt: string;
  slaBreached: boolean;
}

interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
}

export function DashboardPage() {
  const { token, username, logout } = useAuth();
  const [summary, setSummary] = useState<DashboardSummary | null>(null);
  const [outOfSla, setOutOfSla] = useState<HealthRequest[]>([]);
  const [allRequests, setAllRequests] = useState<HealthRequest[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!token) return;

    const fetchData = async () => {
      try {
        setLoading(true);
        setError(null);

        const [summaryData, outOfSlaData, allRequestsData] = await Promise.all([
          httpGet<DashboardSummary>("/api/dashboard/summary", token),
          httpGet<PageResponse<HealthRequest>>("/api/requests/out-of-sla?page=0&size=20&sort=dueAt,asc", token),
          httpGet<PageResponse<HealthRequest>>("/api/requests?page=0&size=20&sort=createdAt,desc", token),
        ]);

        setSummary(summaryData);
        setOutOfSla(outOfSlaData.content);
        setAllRequests(allRequestsData.content);
      } catch (err) {
        console.error("Dashboard fetch error:", err);
        setError(err instanceof Error ? err.message : "Unknown error");
      } finally {
        setLoading(false);
      }
    };

    fetchData();
  }, [token]);

  const handleDownload = async (url: string, filename: string) => {
    if (!token) return;
    try {
      await downloadFile(url, filename, token);
    } catch (err) {
      if (err instanceof Error && err.message === "Unauthorized") {
        logout();
      } else {
        alert(`Download failed: ${err instanceof Error ? err.message : "Unknown error"}`);
      }
    }
  };

  if (loading) {
    return <div className="loading">Loading dashboard...</div>;
  }

  if (error) {
    return <div className="error">Error: {error}</div>;
  }

  return (
    <div className="dashboard">
      <header className="dashboard-header">
        <h1>Dashboard</h1>
        <div className="user-info">
          <span>Welcome, {username}</span>
          <button onClick={logout} className="logout-btn">Logout</button>
        </div>
      </header>

      <section className="kpis">
        <div className="kpi-card">
          <h3>Total Open</h3>
          <span className="kpi-value">{summary?.totalOpen ?? 0}</span>
        </div>
        <div className="kpi-card breached">
          <h3>Total Breached</h3>
          <span className="kpi-value">{summary?.totalBreached ?? 0}</span>
        </div>
        <div className="kpi-card critical">
          <h3>Total Critical</h3>
          <span className="kpi-value">{summary?.totalCritical ?? 0}</span>
        </div>
        <div className="kpi-card">
          <h3>Avg Completion (hrs)</h3>
          <span className="kpi-value">{summary?.avgCompletionHours?.toFixed(2) ?? "0.00"}</span>
        </div>
        <div className="kpi-card">
          <h3>Breach Rate</h3>
          <span className="kpi-value">{((summary?.breachRate ?? 0) * 100).toFixed(1)}%</span>
        </div>
      </section>

      <section className="downloads">
        <h2>Export Reports</h2>
        <div className="download-buttons">
          <button onClick={() => handleDownload("/api/export/dashboard.csv", "dashboard.csv")}>
            Download Dashboard CSV
          </button>
          <button onClick={() => handleDownload("/api/export/dashboard.pdf", "dashboard.pdf")}>
            Download Dashboard PDF
          </button>
          <button onClick={() => handleDownload("/api/export/out-of-sla.csv", "out-of-sla.csv")}>
            Download Out-of-SLA CSV
          </button>
        </div>
      </section>

      <section className="out-of-sla">
        <h2>Out of SLA Requests (Top 20)</h2>
        {outOfSla.length === 0 ? (
          <p>No breached requests.</p>
        ) : (
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Type</th>
                <th>Priority</th>
                <th>Status</th>
                <th>Created At</th>
                <th>Due At</th>
              </tr>
            </thead>
            <tbody>
              {outOfSla.map((req) => (
                <tr key={req.id}>
                  <td>
                    <Link to={`/requests/${req.id}`} className="case-link">
                      {req.id.substring(0, 8)}
                    </Link>
                  </td>
                  <td>{req.requestType}</td>
                  <td>{req.priority}</td>
                  <td>{req.status}</td>
                  <td>{new Date(req.createdAt).toLocaleString()}</td>
                  <td>{new Date(req.dueAt).toLocaleString()}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>

      <section className="all-requests">
        <h2>Recent Requests (Top 20)</h2>
        {allRequests.length === 0 ? (
          <p>No requests found.</p>
        ) : (
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Type</th>
                <th>Priority</th>
                <th>Status</th>
                <th>SLA</th>
                <th>Created At</th>
              </tr>
            </thead>
            <tbody>
              {allRequests.map((req) => (
                <tr key={req.id}>
                  <td>
                    <Link to={`/requests/${req.id}`} className="case-link">
                      {req.id.substring(0, 8)}
                    </Link>
                  </td>
                  <td>{req.requestType}</td>
                  <td>{req.priority}</td>
                  <td>{req.status}</td>
                  <td className={req.slaBreached ? "sla-breached" : "sla-ok"}>
                    {req.slaBreached ? "BREACHED" : "OK"}
                  </td>
                  <td>{new Date(req.createdAt).toLocaleString()}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>
    </div>
  );
}
