import { useEffect, useState } from "react";
import { useParams, useNavigate } from "react-router-dom";
import { useAuth } from "../auth/AuthProvider";
import { httpGet, downloadFile, httpPatch } from "../api/http";
import "./CaseDetailsPage.css";

interface CitizenResponse {
  id: string;
  fullName: string;
  nationalId: string | null;
  birthDate: string | null;
  phone: string | null;
  email: string | null;
  address: string | null;
}

interface HealthRequestResponse {
  id: string;
  citizenId: string;
  requestType: string;
  priority: string;
  status: string;
  channel: string;
  createdAt: string;
  dueAt: string | null;
  slaBreached: boolean;
}

interface AuditEvent {
  id: string;
  eventType: string;
  actorType: string;
  actorUsername: string | null;
  actorId: string;
  payloadJson: string | null;
  createdAt: string;
}

interface HealthRequestDetails {
  request: HealthRequestResponse;
  citizen: CitizenResponse;
  auditTrail: AuditEvent[];
}

export function CaseDetailsPage() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { token } = useAuth();
  const [details, setDetails] = useState<HealthRequestDetails | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [expandedPayloads, setExpandedPayloads] = useState<Set<string>>(new Set());

  const fetchDetails = async () => {
    if (!token || !id) return;
    try {
      setLoading(true);
      setError(null);
      const data = await httpGet<HealthRequestDetails>(`/api/requests/${id}/details`, token);
      setDetails(data);
    } catch (err) {
      console.error("Failed to fetch case details:", err);
      setError(err instanceof Error ? err.message : "Unknown error");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchDetails();
  }, [token, id]);

  const handleDownloadPdf = async () => {
    if (!token || !id) return;
    try {
      await downloadFile(`/api/export/requests/${id}.pdf`, `case-${id.substring(0, 8)}.pdf`, token);
    } catch (err) {
      alert(`Download failed: ${err instanceof Error ? err.message : "Unknown error"}`);
    }
  };

  const handleMarkCompleted = async () => {
    if (!token || !id) return;
    try {
      await httpPatch(`/api/requests/${id}/complete`, token);
      await fetchDetails();
    } catch (err) {
      alert(`Failed to complete: ${err instanceof Error ? err.message : "Unknown error"}`);
    }
  };

  const togglePayload = (eventId: string) => {
    setExpandedPayloads((prev) => {
      const next = new Set(prev);
      if (next.has(eventId)) {
        next.delete(eventId);
      } else {
        next.add(eventId);
      }
      return next;
    });
  };

  const formatPayload = (payload: string | null): string => {
    if (!payload) return "";
    try {
      return JSON.stringify(JSON.parse(payload), null, 2);
    } catch {
      return payload;
    }
  };

  if (loading) {
    return <div className="loading">Loading case details...</div>;
  }

  if (error) {
    return (
      <div className="error-container">
        <div className="error">Error: {error}</div>
        <button onClick={() => navigate("/")}>Back to Dashboard</button>
      </div>
    );
  }

  if (!details) {
    return <div className="error">Case not found</div>;
  }

  const { request, citizen, auditTrail } = details;
  const canComplete = request.status !== "COMPLETED";

  return (
    <div className="case-details">
      <header className="case-header">
        <button className="back-btn" onClick={() => navigate("/")}>
          ← Back to Dashboard
        </button>
        <h1>Case Details</h1>
        <div className="case-actions">
          <button onClick={handleDownloadPdf} className="download-btn">
            Download Case PDF
          </button>
          {canComplete && (
            <button onClick={handleMarkCompleted} className="complete-btn">
              Mark Completed
            </button>
          )}
        </div>
      </header>

      <div className="cards-container">
        <section className="card request-card">
          <h2>Request Information</h2>
          <div className="info-grid">
            <div className="info-item">
              <span className="label">ID</span>
              <span className="value">{request.id.substring(0, 8)}</span>
            </div>
            <div className="info-item">
              <span className="label">Type</span>
              <span className="value">{request.requestType}</span>
            </div>
            <div className="info-item">
              <span className="label">Priority</span>
              <span className={`badge priority-${request.priority.toLowerCase()}`}>
                {request.priority}
              </span>
            </div>
            <div className="info-item">
              <span className="label">Status</span>
              <span className={`badge status-${request.status.toLowerCase()}`}>
                {request.status}
              </span>
            </div>
            <div className="info-item">
              <span className="label">Channel</span>
              <span className="value">{request.channel}</span>
            </div>
            <div className="info-item">
              <span className="label">Created At</span>
              <span className="value">{new Date(request.createdAt).toLocaleString()}</span>
            </div>
            <div className="info-item">
              <span className="label">Due At</span>
              <span className="value">
                {request.dueAt ? new Date(request.dueAt).toLocaleString() : "N/A"}
              </span>
            </div>
            <div className="info-item">
              <span className="label">SLA Breached</span>
              <span className={`badge ${request.slaBreached ? "breached" : "ok"}`}>
                {request.slaBreached ? "YES" : "NO"}
              </span>
            </div>
          </div>
        </section>

        <section className="card citizen-card">
          <h2>Citizen Information</h2>
          <div className="info-grid">
            <div className="info-item">
              <span className="label">Full Name</span>
              <span className="value">{citizen.fullName}</span>
            </div>
            <div className="info-item">
              <span className="label">National ID</span>
              <span className="value">{citizen.nationalId || "N/A"}</span>
            </div>
            <div className="info-item">
              <span className="label">Birth Date</span>
              <span className="value">{citizen.birthDate || "N/A"}</span>
            </div>
            <div className="info-item">
              <span className="label">Phone</span>
              <span className="value">{citizen.phone || "N/A"}</span>
            </div>
            <div className="info-item">
              <span className="label">Email</span>
              <span className="value">{citizen.email || "N/A"}</span>
            </div>
            <div className="info-item full-width">
              <span className="label">Address</span>
              <span className="value">{citizen.address || "N/A"}</span>
            </div>
          </div>
        </section>
      </div>

      <section className="card timeline-card">
        <h2>Audit Trail</h2>
        {auditTrail.length === 0 ? (
          <p className="no-events">No audit events recorded.</p>
        ) : (
          <div className="timeline">
            {auditTrail.map((event) => (
              <div key={event.id} className="timeline-item">
                <div className="timeline-marker"></div>
                <div className="timeline-content">
                  <div className="timeline-header">
                    <span className={`event-type ${event.eventType.toLowerCase().replace("_", "-")}`}>
                      {event.eventType.replace("_", " ")}
                    </span>
                    <span className="event-time">
                      {new Date(event.createdAt).toLocaleString()}
                    </span>
                  </div>
                  <div className="timeline-actor">
                    By: {event.actorUsername || event.actorType}
                  </div>
                  {event.payloadJson && (
                    <div className="timeline-payload">
                      <button
                        className="payload-toggle"
                        onClick={() => togglePayload(event.id)}
                      >
                        {expandedPayloads.has(event.id) ? "Hide Details" : "Show Details"}
                      </button>
                      {expandedPayloads.has(event.id) && (
                        <pre className="payload-content">
                          {formatPayload(event.payloadJson)}
                        </pre>
                      )}
                    </div>
                  )}
                </div>
              </div>
            ))}
          </div>
        )}
      </section>
    </div>
  );
}
