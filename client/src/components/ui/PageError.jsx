// Shown when a page cannot be opened, for example without internet or after an update of the app.
import { CircleAlert } from 'lucide-react';
import Button from './Button';
import EmptyState from './EmptyState';

export default function PageError() {
  return (
    <EmptyState
      icon={CircleAlert}
      title="This page could not be opened"
      text="Please check your internet connection. Maybe there is also a new version of NotePersona."
    >
      <Button onClick={() => window.location.reload()}>Load again</Button>
    </EmptyState>
  );
}
