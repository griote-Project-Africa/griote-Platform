import { Navigate, useLocation } from "react-router-dom";
import { useAuth } from "./useAuth";

interface ProtectedRouteProps {
  children: JSX.Element;
  adminOnly?: boolean;
  /** Administrators only run the platform: the member space sends them back to the back office. */
  memberOnly?: boolean;
}

export default function ProtectedRoute({
  children,
  adminOnly = false,
  memberOnly = false,
}: ProtectedRouteProps) {
  const { isAuthenticated, user, isLoading } = useAuth();
  const location = useLocation();

  if (isLoading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="w-8 h-8 border-2 border-amber-500 border-t-transparent rounded-full animate-spin" />
      </div>
    );
  }

  if (!isAuthenticated) {
    return (
      <Navigate
        to="/connexion"
        replace
        state={{ from: location }}
      />
    );
  }

  if (adminOnly && user?.role !== "ADMIN") {
    return <Navigate to="/" replace />;
  }

  if (memberOnly && user?.role === "ADMIN") {
    return <Navigate to="/admin" replace />;
  }

  return children;
}
