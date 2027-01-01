// The frame of the login and register pages: the form, and on large screens a sample note next to it.
import { Link } from 'react-router-dom';
import DemoNote from '@/components/landing/DemoNote';
import { usePageTitle } from '@/hooks/usePageTitle';
import Logo from './Logo';
import ThemeToggle from './ThemeToggle';

export default function AuthLayout({ title, text, children }) {
  usePageTitle(title);

  return (
    <div className="grid min-h-dvh lg:grid-cols-2">
      <div className="flex flex-col">
        <header className="flex items-center justify-between px-4 py-3 sm:px-8">
          <Link to="/" aria-label="NotePersona start page" className="rounded-md">
            <Logo />
          </Link>
          <ThemeToggle />
        </header>
        <main className="flex flex-1 items-center justify-center px-4 py-10 sm:px-8">
          <div className="w-full max-w-sm">
            <h1 className="text-3xl font-bold">{title}</h1>
            <p className="mt-2 mb-8 text-muted-foreground">{text}</p>
            {children}
          </div>
        </main>
      </div>

      <aside aria-label="Example" className="hidden items-center justify-center border-l border-border bg-muted/50 p-10 lg:flex">
        <div className="w-full max-w-lg">
          <p className="mb-4 font-heading text-2xl font-bold">You solved it. The note is already written.</p>
          <DemoNote defaultTab="optimal" />
        </div>
      </aside>
    </div>
  );
}
