import { Link, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider, RequireAdmin, useAuth } from './context/AuthContext';
import { CatalogSync } from './pages/CatalogSync';
import { LoginPage } from './pages/LoginPage';
import { OpsDashboard } from './pages/OpsDashboard';
import { OrdersAdmin } from './pages/OrdersAdmin';

function Shell() {
  const { user, logout } = useAuth();

  return (
    <div className="min-h-dvh">
      {user && (
        <header className="border-b border-white/10 bg-pitch-900/80">
          <div className="mx-auto flex max-w-6xl items-center justify-between px-4 py-3">
            <span className="font-semibold text-gold-400">Admin · Prata 925</span>
            <nav className="flex items-center gap-4 text-sm">
              <Link to="/" className="text-zinc-300 hover:text-gold-400">Ops</Link>
              <Link to="/catalogo" className="text-zinc-300 hover:text-gold-400">Catálogo</Link>
              <Link to="/pedidos" className="text-zinc-300 hover:text-gold-400">Pedidos</Link>
              <button type="button" onClick={() => void logout()} className="text-zinc-500 hover:text-zinc-300">
                Sair
              </button>
            </nav>
          </div>
        </header>
      )}
      <div className="mx-auto max-w-6xl px-4 py-8">
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route
            path="/"
            element={
              <RequireAdmin>
                <OpsDashboard />
              </RequireAdmin>
            }
          />
          <Route
            path="/catalogo"
            element={
              <RequireAdmin>
                <CatalogSync />
              </RequireAdmin>
            }
          />
          <Route
            path="/pedidos"
            element={
              <RequireAdmin>
                <OrdersAdmin />
              </RequireAdmin>
            }
          />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </div>
    </div>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <Shell />
    </AuthProvider>
  );
}
