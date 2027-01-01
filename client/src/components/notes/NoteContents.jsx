// The contents list next to an opened note. A click goes to the part of the note.
export default function NoteContents({ sections }) {
  const goTo = (id) => {
    const heading = document.getElementById(`note-${id}`);
    heading.scrollIntoView();
    heading.focus({ preventScroll: true });
  };

  return (
    <nav aria-label="Contents" className="sticky top-8 hidden w-44 shrink-0 self-start xl:block">
      <p className="mb-2 text-sm font-semibold">Contents</p>
      <ul className="flex flex-col gap-1">
        {sections.map((section) => (
          <li key={section.id}>
            <button
              type="button"
              onClick={() => goTo(section.id)}
              className="rounded py-0.5 text-left text-sm text-muted-foreground hover:text-foreground"
            >
              {section.title}
            </button>
          </li>
        ))}
      </ul>
    </nav>
  );
}
