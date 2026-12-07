
import { useEffect, useState } from "react";
import api from "../services/api";
import { useAuth } from "../context/AuthContext";
import { StatCard } from "../components/StatCard/StatCard";
import { DateRangePicker } from "../components/DateRangePicker";
import type { DateRangeValue } from "../components/DateRangePicker";
import { addDays } from "../utils/utcDate";

interface InvoiceStats {
  success: boolean;
  orgId: string;
  totalRevenue: number;
  totalInvoices: number;
  pendingInvoices: number;
  overdueInvoices: number;
}

export default function AnalyticsPage() {
  const { user } = useAuth();

  const [stats, setStats] = useState<InvoiceStats | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const [maxDate] = useState(
    () => new Date().toISOString().slice(0, 10)
  );

  const [dateRange, setDateRange] = useState<DateRangeValue>(() => ({
    from: addDays(maxDate, -6) ?? maxDate,
    to: maxDate,
  }));

  useEffect(() => {
    if (!user?.orgId) {
      setLoading(false);
      setError("Organization information not found.");
      return;
    }

    let cancelled = false;

    const fetchStats = async () => {
      try {
        setLoading(true);
        setError("");

        const response = await api.get<InvoiceStats>(
          "/invoices/stats",
          {
            headers: {
              "X-Tenant-ID": "alpha",
              "X-Org-Id": user.orgId,
            },
          }
        );

        if (!cancelled) {
          setStats(response.data);
        }
      } catch (err: unknown) {
        if (!cancelled) {
          const apiError = err as {
            response?: {
              status?: number;
              data?: {
                message?: string;
                error?: string;
              };
            };
          };

          const status = apiError.response?.status;
          const message =
            apiError.response?.data?.message ||
            apiError.response?.data?.error;

          if (status === 401) {
            setError("Session expired. Please login again.");
          } else if (status === 403) {
            setError("Access Denied: Cross-Tenant Action Not Allowed.");
          } else {
            setError(
              message || "Unable to load analytics. Please try again."
            );
          }
        }
      } finally {
        if (!cancelled) {
          setLoading(false);
        }
      }
    };

    void fetchStats();

    return () => {
      cancelled = true;
    };
  }, [user?.orgId]);

  const formatCurrency = (value: number) =>
    new Intl.NumberFormat("en-IN", {
      style: "currency",
      currency: "INR",
      maximumFractionDigits: 2,
    }).format(value);

  return (
    <div className="dashboard-container">
      <header className="dashboard-header">
        <h1>LedgerGuard</h1>
      </header>

      <main className="dashboard-content">
        <h2>Analytics</h2>
        <p>View your organization invoice statistics here.</p>

        <section aria-labelledby="analytics-date-heading">
          <h3 id="analytics-date-heading">Select date range</h3>

          <DateRangePicker
            value={dateRange}
            onChange={setDateRange}
            maxDate={maxDate}
          />

          <p aria-live="polite">
            Selected period: {dateRange.from} to {dateRange.to}
          </p>
        </section>

        <section aria-labelledby="invoice-stats-heading">
          <h3 id="invoice-stats-heading">
            Organization invoice statistics
          </h3>

          <p>
            These figures show all organization invoices. They are not
            filtered by the selected date range.
          </p>

          {error && <p role="alert">{error}</p>}

          <div className="analytics-stats-grid">
            <StatCard
              title="Total Revenue"
              value={
                stats
                  ? formatCurrency(Number(stats.totalRevenue))
                  : "—"
              }
              loading={loading}
              error={Boolean(error)}
            />

            <StatCard
              title="Total Invoices"
              value={stats?.totalInvoices ?? "—"}
              loading={loading}
              error={Boolean(error)}
            />

            <StatCard
              title="Pending Invoices"
              value={stats?.pendingInvoices ?? "—"}
              loading={loading}
              error={Boolean(error)}
            />

            <StatCard
              title="Overdue Invoices"
              value={stats?.overdueInvoices ?? "—"}
              loading={loading}
              error={Boolean(error)}
            />
          </div>
        </section>
      </main>
    </div>
  );
}
