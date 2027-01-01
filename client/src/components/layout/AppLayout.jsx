// The frame around every page after login: the menu on the left, or a top bar on phones and tablets.
// The shared data and the toast messages are also here, because only the pages after login need them.
import { Suspense, useEffect } from 'react';
import { Outlet, useLocation, useNavigationType } from 'react-router-dom';
import PageSkeleton from '@/components/ui/PageSkeleton';
import ToastArea from '@/components/ui/Toast';
import { AppDataProvider } from '@/context/AppDataContext';
import MainMenu from './MainMenu';
import MobileBar from './MobileBar';

export default function AppLayout() {
  const { pathname } = useLocation();
  const navigationType = useNavigationType();

  // Every page starts at the top. After "back" the browser goes to the old place itself.
  useEffect(() => {
    if (navigationType !== 'POP') window.scrollTo({ top: 0, behavior: 'instant' });
  }, [pathname]);

  return (
    <AppDataProvider>
      <div className="min-h-dvh lg:flex">
        <aside className="sticky top-0 hidden h-dvh w-60 shrink-0 border-r border-border bg-card lg:block">
          <MainMenu />
        </aside>
        <MobileBar />
        <main className="min-w-0 flex-1 px-4 py-6 sm:px-6 lg:p-8">
          <div className="mx-auto max-w-6xl">
            <Suspense fallback={<PageSkeleton />}>
              <Outlet />
            </Suspense>
          </div>
        </main>
      </div>
      <ToastArea />
    </AppDataProvider>
  );
}
