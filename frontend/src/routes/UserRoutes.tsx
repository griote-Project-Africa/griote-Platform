// src/routes/UserRoutes.tsx
import { Routes, Route } from "react-router-dom";
import ProtectedRoute from "@/auth/ProtectedRoute";
import MainLayout from "@/components/layout/PublicLayout";

import { Account } from "@/pages/account";
import { DepotCreation } from "@/pages/depots";
import NotFound from "@/pages/common/NotFound";

export default function UserRoutes() {
  return (
    <Routes>
      <Route element={<MainLayout />}>
        <Route
          path="/"
          element={
            <ProtectedRoute memberOnly>
              <Account />
            </ProtectedRoute>
          }
        />
        <Route
          path="/depot-creation"
          element={
            <ProtectedRoute memberOnly>
              <DepotCreation />
            </ProtectedRoute>
          }
        />
        <Route path="*" element={<NotFound />} />
      </Route>
    </Routes>
  );
}
