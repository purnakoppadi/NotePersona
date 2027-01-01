// The first thing a visitor sees: what NotePersona does, and next to it a sample note to try.
import { Link } from 'react-router-dom';
import { buttonStyles } from '@/components/ui/Button';
import DemoNote from './DemoNote';

export default function Hero() {
  return (
    <section className="mx-auto grid max-w-6xl items-center gap-12 px-4 py-12 duration-500 animate-in fade-in slide-in-from-bottom-3 sm:px-6 lg:grid-cols-[5fr_6fr] lg:py-16">
      <div>
        <h1 className="text-[2.75rem] leading-[1.05] font-bold sm:text-5xl xl:text-6xl">
          <span className="block">Solve it once.</span>
          <span className="block">Never forget it.</span>
        </h1>
        <p className="mt-6 max-w-lg text-lg leading-relaxed text-muted-foreground">
          You solve on LeetCode, CodeChef or GeeksforGeeks. NotePersona writes the brute force, the optimal solution
          and the dry run.
        </p>
        <div className="mt-8 flex flex-wrap gap-3">
          <Link to="/register" className={buttonStyles('primary', 'lg')}>
            Get started
          </Link>
          <a href="#how-it-works" className={buttonStyles('outline', 'lg')}>
            See how it works
          </a>
        </div>
        <p className="mt-4 text-sm text-muted-foreground">Only your public username. Never your password.</p>
      </div>

      <DemoNote />
    </section>
  );
}
