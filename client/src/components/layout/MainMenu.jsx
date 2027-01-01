// The menu of the app: all pages, and at the bottom the theme switch, the user name and logout.
import { cn } from 'cn';
import { BookMarked, FilePlus2, LayoutDashboard, ListChecks, LogOut, UserRound, Zap } from 'lucide-react';
import { NavLink } from 'react-router-dom';
import Button, { buttonStyles } from '@/components/ui/Button';
import { useAppData } from '@/context/AppDataContext';
import { useAuth } from '@/context/AuthContext';
import Logo from './Logo';
import ThemeToggle from './ThemeToggle';

const PAGES = [
  { to: '/app/dashboard', label: 'Dashboard', icon: LayoutDashboard },
  { to: '/app/generate', label: 'Generate', icon: FilePlus2 },
  { to: '/app/notes', label: 'My Notes', icon: BookMarked },
  { to: '/app/revise', label: 'Quick Revise', icon: Zap },
  { to: '/app/problems', label: 'Solved Problems', icon: ListChecks },
  { to: '/app/profile', label: 'Profile', icon: UserRound },
];

export default function MainMenu() {
  const { user, logout } = useAuth();
  const { noteCount } = useAppData();

  return (
    <div className="flex h-full flex-col gap-6 overflow-y-auto p-4">
      <div className="px-2 pt-1">
        <Logo />
      </div>

      <nav aria-label="Main menu" className="flex flex-1 flex-col gap-1">
        {PAGES.map(({ to, label, icon: Icon }) => (
          <NavLink
            key={to}
            to={to}
            className={({ isActive }) =>
              cn(buttonStyles('ghost'), 'justify-start gap-3 px-3', isActive && 'bg-primary/10 text-primary hover:bg-primary/10 hover:text-primary')
            }
          >
            <Icon className="size-4" aria-hidden="true" />
            {label}
            {to === '/app/notes' && <span className="ml-auto text-xs">{noteCount}</span>}
          </NavLink>
        ))}
      </nav>

      <div className="flex flex-col gap-2 border-t border-border pt-3">
        <ThemeToggle showLabel />
        <div className="flex items-center justify-between gap-2 pl-3">
          <span className="truncate text-sm font-semibold" title={user?.email}>
            {user?.name || user?.email}
          </span>
          <Button variant="ghost" size="icon" onClick={() => logout('/login')} aria-label="Log out" title="Log out">
            <LogOut className="size-4" />
          </Button>
        </div>
      </div>
    </div>
  );
}
