// One section of the Profile: the title and a short text on the left, the content on the right.
import Card from '@/components/ui/Card';

export default function ProfileSection({ title, text, children }) {
  return (
    <section className="mb-10 grid gap-4 lg:grid-cols-[minmax(0,1fr)_minmax(0,2fr)] lg:gap-10">
      <div>
        <h2 className="text-lg font-bold">{title}</h2>
        <p className="mt-1 text-sm text-muted-foreground">{text}</p>
      </div>
      <Card className="min-w-0 sm:p-6">{children}</Card>
    </section>
  );
}
