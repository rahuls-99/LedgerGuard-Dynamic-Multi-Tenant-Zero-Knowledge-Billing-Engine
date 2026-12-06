
import { useEffect, useState } from "react";
import api from "../services/api";
import { useAuth } from "../context/AuthContext";
import CopyableValue from "../components/security/CopyableValue";

export default function LedgerPage() {
  const { user } = useAuth();

  const [invoices, setInvoices] = useState<unknown>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [traceId, setTraceId] = useState("");

  useEffect(() => {
    if (!user?.orgId) {
      setLoading(false);
      setError("Organization information not found.");
      return;
    }

    let cancelled = false;

    const fetchInvoices = async () => {
      try {
        setLoading(true);
        setError("");
        setTraceId("");

        const response = await api.get("/invoices", {
          headers: {
            "X-Tenant-ID": "alpha",
            "X-Org-Id": user.orgId,
          },
        });

        if (!cancelled) {
          setInvoices(response.data);
        }
      } catch (error: unknown) {
        if (!cancelled) {
          const err = error as {
            traceId?: string;
            response?: {
              status?: number;
              headers?: Record<string, unknown>;
              data?: {
                message?: string;
                error?: string;
                traceId?: string;
              };
            };
          };

          const status = err.response?.status;
          const message =
            err.response?.data?.message ||
            err.response?.data?.error;

          const responseTraceId =
            err.response?.headers?.["x-trace-id"];

          setTraceId(
            err.traceId ||
            err.response?.data?.traceId ||
            (typeof responseTraceId === "string"
              ? responseTraceId
              : "")
          );

          if (status === 401) {
            setError("Session expired. Please login again.");
          } else if (status === 403) {
            setError(
              "Access Denied: Cross-Tenant Action Not Allowed."
            );
          } else if (status === 400) {
            setError(
              message || "Bad Request. Please check request headers."
            );
          } else if (status === 500) {
            setError(
              message || "Backend Server Error. Please contact the backend team."
            );
          } else {
            setError(
              message || "Unable to load invoices. Please try again."
            );
          }
        }
      } finally {
        if (!cancelled) {
          setLoading(false);
        }
      }
    };

    void fetchInvoices();

    return () => {
      cancelled = true;
    };
  }, [user?.orgId]);

  return (
    <div className="dashboard-container">
      <header className="dashboard-header">
        <h1>LedgerGuard</h1>
      </header>

      <main className="dashboard-content">
        <h2>Transaction Ledger</h2>
        <p>View and manage your transactions here.</p>

        {loading && <p role="status">Loading invoices...</p>}

        {error && (
          <div role="alert">
            <p>{error}</p>
            {traceId && (
              <p>
                Trace ID:{" "}
                <CopyableValue
                  value={traceId}
                  label="trace ID"
                />
              </p>
            )}
          </div>
        )}

        {invoices !== null && !loading && (
          <div>
            <h3>Invoice Data</h3>
            <pre>
              {JSON.stringify(invoices, null, 2)}
            </pre>
          </div>
        )}
      </main>
    </div>
  );
}
