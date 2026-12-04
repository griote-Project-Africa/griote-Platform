// src/routes/AdminRoutes.tsx

import { Routes, Route, Navigate } from "react-router-dom";
import ProtectedRoute from "../auth/ProtectedRoute";
import AdminLayout from "../components/admin/AdminLayout"; // ou ton chemin exact

import AdminDashboard from "../pages/admin/AdminDashboard";
import AdminAudience from "../pages/admin/AdminAudience";
import AdminMonitoring from "../pages/admin/AdminMonitoring";
import AdminAnnouncements from "../pages/admin/announcements/AdminAnnouncements";
import AdminUsers from "../pages/admin/users/AdminUsers";
import AdminCategories from "../pages/admin/categories/AdminCategories";
import AdminTags from "../pages/admin/tags/AdminTags";
import AdminDepots from "../pages/admin/AdminDepots";
import AdminDepotReview from "../pages/admin/AdminDepotReview";
import AdminArticles from "../pages/admin/articles/AdminArticles";
import AdminSite from "../pages/admin/site/AdminSite";
import AdminGallery from "../pages/admin/AdminGallery";
import NotFound from "@/pages/common/NotFound";

export default function AdminRoutes() {
  return (
    <ProtectedRoute adminOnly>
      <Routes>
        {/* Route parent avec le layout */}
        <Route element={<AdminLayout />}>
          <Route index element={<AdminDashboard />} />
          <Route path="dashboard" element={<Navigate to="/admin" replace />} />
          <Route path="stats" element={<Navigate to="/admin" replace />} />
          <Route path="audience" element={<AdminAudience />} />
          <Route path="monitoring" element={<AdminMonitoring />} />
          <Route path="announcements" element={<AdminAnnouncements />} />
          <Route path="users" element={<AdminUsers />} />
          <Route path="categories" element={<AdminCategories />} />
          <Route path="tags" element={<AdminTags />} />
          <Route path="depots" element={<AdminDepots />} />
          <Route path="depots/:id" element={<AdminDepotReview />} />
          <Route path="articles" element={<AdminArticles />} />
          <Route path="site" element={<AdminSite />} />
          <Route path="gallery" element={<AdminGallery />} />
          <Route path="*" element={<NotFound />} />
        </Route>
      </Routes>
    </ProtectedRoute>
  );
}
