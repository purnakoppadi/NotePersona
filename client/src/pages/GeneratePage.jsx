// The Generate page: the form, and the new note next to it or below it.
import { useEffect, useRef } from 'react';
import NoteForm from '@/components/generate/NoteForm';
import NoteResult from '@/components/generate/NoteResult';
import PageHeader from '@/components/ui/PageHeader';
import { useAppData } from '@/context/AppDataContext';

export default function GeneratePage() {
  const { generator } = useAppData();
  const resultRef = useRef(null);

  // On small screens the note is below the form, so we scroll down to it
  useEffect(() => {
    const isBelow = resultRef.current.getBoundingClientRect().top > window.innerHeight / 2;
    if (generator.loading && isBelow) resultRef.current.scrollIntoView();
  }, [generator.loading]);

  return (
    <>
      <PageHeader title="Generate" description="Turn rough notes, your voice or a photo into a study note." />
      <div className="grid items-start gap-6 xl:grid-cols-[minmax(0,5fr)_minmax(0,7fr)]">
        <NoteForm generator={generator} />
        <section ref={resultRef} aria-label="Your new note" className="min-w-0 scroll-mt-20 lg:scroll-mt-6">
          <NoteResult generator={generator} />
        </section>
      </div>
    </>
  );
}
