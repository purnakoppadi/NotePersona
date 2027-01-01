// The top bar on phones and tablets. Its button opens the main menu from the left side.
import { useEffect, useState } from 'react';
import { Menu } from 'lucide-react';
import { useLocation } from 'react-router-dom';
import { buttonStyles } from '@/components/ui/Button';
import { Dialog, DialogContent, DialogTrigger } from '@/components/ui/Dialog';
import Logo from './Logo';
import MainMenu from './MainMenu';

export default function MobileBar() {
  const location = useLocation();
  const [open, setOpen] = useState(false);

  // The menu closes when the user opens a page
  useEffect(() => setOpen(false), [location.key]);

  return (
    <header className="sticky top-0 z-30 flex items-center gap-3 border-b border-border bg-card px-4 py-2.5 lg:hidden">
      <Dialog open={open} onOpenChange={setOpen}>
        <DialogTrigger className={buttonStyles('outline', 'icon')} aria-label="Open menu">
          <Menu className="size-5" />
        </DialogTrigger>
        <DialogContent title="Menu" hideTitle position="left">
          <MainMenu />
        </DialogContent>
      </Dialog>
      <Logo />
    </header>
  );
}
