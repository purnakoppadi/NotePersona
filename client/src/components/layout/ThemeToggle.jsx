// The switch between light and dark mode. With showLabel it also has a text, like the other items of the menu.
import { cn } from 'cn';
import { Moon, Sun } from 'lucide-react';
import { buttonStyles } from '@/components/ui/Button';
import { useTheme } from '@/context/ThemeContext';

export default function ThemeToggle({ showLabel = false }) {
  const { theme, toggleTheme } = useTheme();
  const isDark = theme === 'dark';
  const Icon = isDark ? Sun : Moon;
  const hint = isDark ? 'Switch to light mode' : 'Switch to dark mode';

  return (
    <button
      type="button"
      onClick={toggleTheme}
      aria-label={hint}
      title={hint}
      className={showLabel ? cn(buttonStyles('ghost'), 'w-full justify-start gap-3 px-3') : buttonStyles('outline', 'icon')}
    >
      <Icon className="size-4" aria-hidden="true" />
      {showLabel && (isDark ? 'Light mode' : 'Dark mode')}
    </button>
  );
}
