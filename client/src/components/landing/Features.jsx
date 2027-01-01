// What the app can do: one big card with a detailed note, and four smaller cards with real parts of the app.
import { cn } from 'cn';
import DetailedNote from './DetailedNote';
import { DashboardPiece, FoldersPiece, InputPiece, RevisePiece } from './FeaturePieces';

export default function Features() {
  return (
    <section id="features" className="scroll-mt-16 border-t border-border bg-card">
      <div className="mx-auto max-w-6xl px-4 py-16 sm:px-6 lg:py-24">
        <h2 className="text-3xl font-bold sm:text-4xl">Everything you need to remember it</h2>
        <p className="mt-2 text-lg text-muted-foreground">Not a copy of your code, but a note you can study from.</p>

        <div className="mt-10 grid gap-4 md:grid-cols-2 lg:grid-cols-12">
          <Feature
            title="A detailed note for every problem"
            text="Intuition, every solution with its code, a dry run, edge cases and the key takeaways."
            className="md:col-span-2 lg:col-span-7 lg:row-span-2"
          >
            <DetailedNote />
          </Feature>
          <Feature
            title="Sorted by topic"
            text="Each note goes into one of 20 topic folders by itself."
            className="lg:col-span-5"
          >
            <FoldersPiece />
          </Feature>
          <Feature
            title="A dashboard with your streak"
            text="One look tells you if you solved something today."
            className="lg:col-span-5"
          >
            <DashboardPiece />
          </Feature>
          <Feature
            title="Quick revise"
            text="See the title, remember the solution, then open the note."
            className="lg:col-span-5"
          >
            <RevisePiece />
          </Feature>
          <Feature
            title="Photo, voice or text"
            text="Solved it on paper? Take a photo, talk about it, or paste your rough notes."
            className="lg:col-span-7"
          >
            <InputPiece />
          </Feature>
        </div>
      </div>
    </section>
  );
}

function Feature({ title, text, className, children }) {
  return (
    <article className={cn('flex min-w-0 flex-col rounded-lg border border-border bg-background p-5 sm:p-6', className)}>
      <h3 className="text-xl font-bold">{title}</h3>
      <p className="mt-1.5 mb-5 text-muted-foreground">{text}</p>
      {children}
    </article>
  );
}
