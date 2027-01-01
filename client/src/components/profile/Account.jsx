// The account of the user: name, email and log out.
import { LogOut } from 'lucide-react';
import Button from '@/components/ui/Button';
import { useAuth } from '@/context/AuthContext';

export default function Account() {
  const { user, logout } = useAuth();

  return (
    <div className="flex flex-wrap items-center justify-between gap-4">
      <dl className="min-w-0 text-sm wrap-anywhere">
        <dt className="text-muted-foreground">Name</dt>
        <dd className="mb-3 font-semibold">{user.name}</dd>
        <dt className="text-muted-foreground">Email</dt>
        <dd className="font-semibold">{user.email}</dd>
      </dl>
      <Button variant="outline" onClick={() => logout('/login')}>
        <LogOut className="size-4" aria-hidden="true" />
        Log out
      </Button>
    </div>
  );
}
