// One line with the names of the coding platforms that can be connected.
import { PLATFORM_NAMES } from '@/constants/demo';

export default function Platforms() {
  return (
    <section aria-label="Coding platforms" className="border-y border-border bg-card">
      <div className="mx-auto flex max-w-6xl flex-col gap-x-10 gap-y-3 px-4 py-6 sm:px-6 lg:flex-row lg:items-center lg:justify-between">
        <h2 className="font-sans text-sm text-muted-foreground">Works with your public profile on</h2>
        <ul className="flex flex-wrap gap-x-5 gap-y-1 font-heading font-bold sm:gap-x-8 sm:text-lg">
          {PLATFORM_NAMES.map((name) => (
            <li key={name}>{name}</li>
          ))}
        </ul>
      </div>
    </section>
  );
}
