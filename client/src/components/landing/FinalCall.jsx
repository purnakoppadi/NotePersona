// The last section of the landing page: the reason to start today, and the button.
import { Link } from 'react-router-dom';
import { buttonStyles } from '@/components/ui/Button';

export default function FinalCall() {
  return (
    <section className="border-t border-border">
      <div className="mx-auto flex max-w-6xl flex-col items-start gap-8 px-4 py-16 sm:px-6 lg:flex-row lg:items-center lg:justify-between lg:py-24">
        <h2 className="max-w-3xl text-3xl leading-tight font-bold sm:text-5xl">
          Your next interview will ask what you solved last month.
        </h2>
        <Link to="/register" className={buttonStyles('primary', 'lg')}>
          Get started
        </Link>
      </div>
    </section>
  );
}
