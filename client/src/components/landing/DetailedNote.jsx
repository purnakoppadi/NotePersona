// The biggest feature card: more parts of the sample note, with a dry run as a table.
import Badge from '@/components/ui/Badge';
import { DEMO_NOTE } from '@/constants/demo';

export default function DetailedNote() {
  return (
    <div className="flex flex-1 flex-col gap-5 rounded-lg border border-border bg-card p-4 sm:p-5">
      <div className="flex flex-wrap items-center gap-2">
        <h4 className="mr-auto font-heading text-lg font-bold">{DEMO_NOTE.title}</h4>
        <Badge>{DEMO_NOTE.category}</Badge>
        <Badge>Java</Badge>
      </div>

      <Part title="Core intuition">
        <p className="text-sm leading-relaxed">{DEMO_NOTE.intuition}</p>
      </Part>

      <Part title="Dry run of the optimal solution">
        <p className="mb-2 font-mono text-xs text-muted-foreground">{DEMO_NOTE.dryRunInput}</p>
        <DryRun />
      </Part>

      <div className="mt-auto grid gap-4 border-t border-border pt-4 sm:grid-cols-2">
        <Part title="Edge case">
          <p className="text-sm leading-relaxed">{DEMO_NOTE.edgeCase}</p>
        </Part>
        <Part title="Key takeaway">
          <p className="text-sm leading-relaxed">{DEMO_NOTE.takeaway}</p>
        </Part>
      </div>
    </div>
  );
}

function Part({ title, children }) {
  return (
    <div>
      <h5 className="mb-1 text-sm font-semibold text-muted-foreground">{title}</h5>
      {children}
    </div>
  );
}

function DryRun() {
  const lastRow = DEMO_NOTE.dryRun.length - 1;

  return (
    <table className="w-full text-left font-mono text-xs sm:text-sm">
      <thead className="text-muted-foreground">
        <tr>
          <th className="py-1.5 font-normal">number</th>
          <th className="py-1.5 font-normal">needs</th>
          <th className="py-1.5 font-normal">seen</th>
          <th className="py-1.5 font-normal">result</th>
        </tr>
      </thead>
      <tbody>
        {DEMO_NOTE.dryRun.map((row, index) => (
          <tr key={row.number} className="border-t border-border">
            <td className="py-1.5">{row.number}</td>
            <td className="py-1.5">{row.needs}</td>
            <td className="py-1.5 text-muted-foreground">{row.seen}</td>
            <td className={index === lastRow ? 'py-1.5 font-semibold text-primary' : 'py-1.5'}>{row.result}</td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}
