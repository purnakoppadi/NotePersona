// All URLs of the app. The pages under /app need a login and share one layout.
// lazy() loads the code of a page only when the page is opened, so the first load is smaller.
import { lazy, Suspense } from 'react';
import {
  createBrowserRouter,
  createRoutesFromElements,
  Navigate,
  Outlet,
  Route,
  RouterProvider,
} from 'react-router-dom';
import PageError from './components/ui/PageError';
import PageSkeleton from './components/ui/PageSkeleton';
import { AuthProvider, useAuth } from './context/AuthContext';
import { ThemeProvider } from './context/ThemeContext';

const AppLayout = lazy(() => import('./components/layout/AppLayout'));
const DashboardPage = lazy(() => import('./pages/DashboardPage'));
const GeneratePage = lazy(() => import('./pages/GeneratePage'));
const LandingPage = lazy(() => import('./pages/LandingPage'));
const LoginPage = lazy(() => import('./pages/LoginPage'));
const NotesPage = lazy(() => import('./pages/NotesPage'));
const ProblemsPage = lazy(() => import('./pages/ProblemsPage'));
const ProfilePage = lazy(() => import('./pages/ProfilePage'));
const RegisterPage = lazy(() => import('./pages/RegisterPage'));
const RevisePage = lazy(() => import('./pages/RevisePage'));

function FullPageSkeleton() {
  return (
    <div className="mx-auto max-w-6xl px-4 py-8 sm:px-6">
      <PageSkeleton />
    </div>
  );
}

function ProtectedRoute({ children }) {
  const { user, token, loading } = useAuth();

  if (loading) return <FullPageSkeleton />;
  if (!token || !user) return <Navigate to="/login" replace />;
  return children;
}

// The login data is inside the router, because login and logout open another page
function Root() {
  return (
    <AuthProvider>
      <Suspense fallback={<FullPageSkeleton />}>
        <Outlet />
      </Suspense>
    </AuthProvider>
  );
}

const router = createBrowserRouter(
  createRoutesFromElements(
    <Route element={<Root />} errorElement={<PageError />}>
      <Route path="/" element={<LandingPage />} />
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />
      <Route
        path="/app"
        element={
          <ProtectedRoute>
            <AppLayout />
          </ProtectedRoute>
        }
      >
        {/* If a page has an error, the menu stays and the user can open another page */}
        <Route errorElement={<PageError />}>
          <Route path="dashboard" element={<DashboardPage />} />
          <Route path="generate" element={<GeneratePage />} />
          <Route path="notes/:noteId?" element={<NotesPage />} />
          <Route path="revise" element={<RevisePage />} />
          <Route path="problems" element={<ProblemsPage />} />
          <Route path="profile" element={<ProfilePage />} />
          <Route index element={<Navigate to="/app/dashboard" replace />} />
          <Route path="*" element={<Navigate to="/app/dashboard" replace />} />
        </Route>
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Route>
  )
);

export default function App() {
  return (
    <ThemeProvider>
      <RouterProvider router={router} />
    </ThemeProvider>
  );
}
