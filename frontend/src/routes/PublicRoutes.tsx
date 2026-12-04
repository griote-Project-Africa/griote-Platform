// src/routes/PublicRoutes.tsx
import { Routes, Route, Navigate } from "react-router-dom"
import { useAuth } from "@/auth/useAuth"
import { EDIT_MODE } from "@/lib/site/content"
import MainLayout from "@/components/layout/PublicLayout"
import AuthLayout from "@/components/layout/AuthLayout"

import Home from "@/pages/home"
import { ExploreDepots, DepotDetail } from "@/pages/depots"
import { Annonces } from "@/pages/annonces"
import { Connexion, Inscription, VerifyEmail } from "@/pages/auth"
import { APropos, ExecutiveBoard } from "@/pages/a-propos"
import AnnouncementDetail from "@/pages/annonces/AnnouncementDetail"
import { Articles, ArticleDetail } from "@/pages/articles"
import NotFound from "@/pages/common/NotFound"

export default function PublicRoutes() {
  const { isAuthenticated, isLoading, user } = useAuth()

  if (isLoading) return null
  // The preview of the back office shows the sign-in pages to the admin who edits them.
  const signedIn = isAuthenticated && !EDIT_MODE
  const home = user?.role === "ADMIN" ? "/admin" : "/mon-compte"

  return (
    <Routes>
      {/* ── Auth pages (no header/footer) ── */}
      <Route element={<AuthLayout />}>
        <Route
          path="/connexion"
          element={signedIn ? <Navigate to={home} replace /> : <Connexion />}
        />
        <Route
          path="/inscription"
          element={signedIn ? <Navigate to={home} replace /> : <Inscription />}
        />
      </Route>

      {/* ── Public pages (with header/footer) ── */}
      <Route element={<MainLayout />}>

        {/* Landing — accessible to everyone */}
        <Route path="/" element={<Home />} />

        {/* Listing pages — public */}
        <Route path="/depots"   element={<ExploreDepots />} />
        <Route path="/articles" element={<Articles />} />
        <Route path="/annonces" element={<Annonces />} />

        {/* Detail pages — public: the description of a thesis is open, its full text is for members */}
        <Route path="/depots/:id" element={<DepotDetail />} />
        <Route path="/articles/:id" element={<ArticleDetail />} />
        <Route path="/annonces/:id" element={<AnnouncementDetail />} />

        {/* Other public routes */}
        <Route path="/verify-email"               element={<VerifyEmail />} />
        <Route path="/a-propos"                   element={<APropos />} />
        <Route path="/a-propos/bureau-executif"   element={<ExecutiveBoard />} />
        <Route path="/a-propos/contributeurs"     element={<Navigate to="/a-propos/bureau-executif" replace />} />
        <Route path="*" element={<NotFound />} />

      </Route>
    </Routes>
  )
}
