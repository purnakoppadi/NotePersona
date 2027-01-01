// Shown when a list is empty. It says what is missing, and a button inside it shows what to do next.
export default function EmptyState({ icon: Icon, title, text, children }) {
  return (
    <div className="flex flex-col items-center gap-2 rounded-lg border border-dashed border-border bg-card px-6 py-12 text-center">
      {Icon && <Icon className="mb-1 size-7 text-muted-foreground" aria-hidden="true" />}
      <h2 className="text-lg font-bold">{title}</h2>
      {text && <p className="max-w-md text-sm text-muted-foreground">{text}</p>}
      {children && <div className="mt-3 flex flex-wrap justify-center gap-2">{children}</div>}
    </div>
  );
}
