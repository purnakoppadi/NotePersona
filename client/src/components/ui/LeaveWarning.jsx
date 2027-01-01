// Asks before the user leaves a page with unsaved changes.
import { useEffect } from 'react';
import { useBlocker } from 'react-router-dom';
import Button from './Button';
import { Dialog, DialogContent } from './Dialog';

export default function LeaveWarning({ hasChanges }) {
  // Stops links and the back button, until we call proceed() or reset()
  const blocker = useBlocker(hasChanges);

  // Closing or refreshing the browser tab: here the browser shows its own question
  useEffect(() => {
    if (!hasChanges) return undefined;
    const askFirst = (event) => event.preventDefault();
    window.addEventListener('beforeunload', askFirst);
    return () => window.removeEventListener('beforeunload', askFirst);
  }, [hasChanges]);

  return (
    <Dialog open={blocker.state === 'blocked'} onOpenChange={() => blocker.reset()}>
      <DialogContent title="Leave without saving?">
        <p className="text-sm text-muted-foreground">You changed something on this page, but you did not save it.</p>
        <div className="mt-6 flex flex-wrap justify-end gap-2">
          <Button variant="outline" onClick={() => blocker.proceed()}>
            Leave without saving
          </Button>
          <Button onClick={() => blocker.reset()}>Stay here</Button>
        </div>
      </DialogContent>
    </Dialog>
  );
}
