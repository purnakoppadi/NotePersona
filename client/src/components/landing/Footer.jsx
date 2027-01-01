// The end of the landing page: the project name and the author.
import Logo from '@/components/layout/Logo';

export default function Footer() {
  return (
    <footer className="border-t border-border">
      <div className="mx-auto flex max-w-6xl flex-col gap-4 px-4 py-8 text-sm text-muted-foreground sm:flex-row sm:items-center sm:justify-between sm:px-6">
        <span className="text-foreground">
          <Logo />
        </span>
        <p>Built by Purna Sai Koppadi</p>
      </div>
    </footer>
  );
}
