
import { lazy, Suspense } from "react";
import {
  BrowserRouter,
  Routes,
  Route,
  Navigate,
} from "react-router-dom";

import { AuthProvider } from "./context/AuthContext";
import LoginPage from "./pages/LoginPage";
import ProtectedRoute from "./components/ProtectedRoute";
import ErrorBoundary from "./ErrorBoundary";
import ForbiddenPage from "./pages/ForbiddenPage";

import { BannerProvider } from "./components/alerts/BannerProvider";
import { BannerRegion } from "./components/alerts/BannerRegion";

import "./App.css";

const DashboardPage = lazy(() => import("./pages/DashboardPage"));
const LedgerPage = lazy(() => import("./pages/LedgerPage"));
const AnalyticsPage = lazy(() => import("./pages/AnalyticsPage"));
const SecuritySettingsPage = lazy(
  () => import("./pages/SecuritySettingsPage")
);

function App(): React.ReactElement {
  return (
    <BrowserRouter>
      <AuthProvider>
        <BannerProvider>
          <ErrorBoundary>
            <BannerRegion />

            <Suspense
              fallback={
                <p className="loading-message">
                  Loading page...
                </p>
              }
            >
              <Routes>
                <Route path="/login" element={<LoginPage />} />

                <Route path="/forbidden" element={<ForbiddenPage />} />

                <Route element={<ProtectedRoute />}>
                  <Route
                    path="/dashboard"
                    element={<DashboardPage />}
                  />

                  <Route
                    path="/ledger"
                    element={<LedgerPage />}
                  />

                  <Route
                    path="/analytics"
                    element={<AnalyticsPage />}
                  />

                  <Route
                    path="/settings/security"
                    element={<SecuritySettingsPage />}
                  />
                </Route>

                <Route
                  path="/"
                  element={<Navigate to="/dashboard" replace />}
                />

                <Route
                  path="*"
                  element={<Navigate to="/dashboard" replace />}
                />
              </Routes>
            </Suspense>
          </ErrorBoundary>
        </BannerProvider>
      </AuthProvider>
    </BrowserRouter>
  );
}

export default App;
