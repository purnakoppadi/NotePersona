// The bar at the top of the landing page. On phones the links are behind a menu button.
import { useState } from 'react';
import { cn } from 'cn';
import { Menu, X } from 'lucide-react';
import { Link } from 'react-router-dom';
import Logo from '@/components/layout/Logo';
import ThemeToggle from '@/components/layout/ThemeToggle';
import Button, { buttonStyles } from '@/components/ui/Button';

const LINKS = [
  { href: '#how-it-works', label: 'How it works' },
  { href: '#features', label: 'Features' },
];

export default function Navbar() {
  const [open, setOpen] = useState(false);
  const MenuIcon = open ? X : Menu;

  return (
    <header className="sticky top-0 z-30 border-b border-border bg-background">
      <div className="mx-auto flex h-16 max-w-6xl items-center gap-2 px-4 sm:px-6">
        <Link to="/" aria-label="NotePersona start page" className="mr-auto rounded-md">
          <Logo />
        </Link>

        <nav aria-label="Sections" className="mr-2 hidden md:flex">
          {LINKS.map((link) => (
            <a key={link.href} href={link.href} className={buttonStyles('ghost')}>
              {link.label}
            </a>
          ))}
        </nav>
        <ThemeToggle />
        <Link to="/login" className={cn(buttonStyles('outline'), 'hidden md:inline-flex')}>
          Log in
        </Link>
        <Link to="/register" className={cn(buttonStyles(), 'hidden md:inline-flex')}>
          Get started
        </Link>
        <Button
          variant="outline"
          size="icon"
          className="md:hidden"
          aria-expanded={open}
          aria-controls="mobile-menu"
          aria-label={open ? 'Close menu' : 'Open menu'}
          onClick={() => setOpen(!open)}
        >
          <MenuIcon className="size-5" />
        </Button>
      </div>

      {open && (
        <nav id="mobile-menu" aria-label="Menu" className="grid gap-2 border-t border-border p-4 md:hidden">
          {LINKS.map((link) => (
            <a
              key={link.href}
              href={link.href}
              onClick={() => setOpen(false)}
              className={cn(buttonStyles('ghost'), 'justify-start')}
            >
              {link.label}
            </a>
          ))}
          <Link to="/login" className={buttonStyles('outline')}>
            Log in
          </Link>
          <Link to="/register" className={buttonStyles()}>
            Get started
          </Link>
        </nav>
      )}
    </header>
  );
}
