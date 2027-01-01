// The dashboard of a new user: one box with the first step, and not a screen full of zeros.
import { Link } from 'react-router-dom';
import { buttonStyles } from '@/components/ui/Button';
import Card from '@/components/ui/Card';

export default function ConnectFirst() {
  return (
    <Card className="px-6 py-10 sm:px-10 sm:py-14">
      <h2 className="text-2xl font-bold sm:text-3xl">Connect your first platform</h2>
      <p className="mt-2 max-w-xl text-muted-foreground">
        Type your public username for LeetCode, GeeksforGeeks, CodeChef, HackerRank or Codeforces. Every problem you
        solve from today becomes a note, and your streak starts here.
      </p>
      <div className="mt-6 flex flex-wrap gap-3">
        <Link to="/app/profile" className={buttonStyles('primary', 'lg')}>
          Connect a platform
        </Link>
        <Link to="/app/generate" className={buttonStyles('outline', 'lg')}>
          Create a note by hand
        </Link>
      </div>
    </Card>
  );
}
