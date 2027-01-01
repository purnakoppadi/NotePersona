// Shows a key of the keyboard, for example in "Press Space to show the answer".
export default function Kbd({ children }) {
  return (
    <kbd className="rounded border border-border bg-card px-1.5 py-0.5 font-sans text-xs font-semibold text-foreground">
      {children}
    </kbd>
  );
}
