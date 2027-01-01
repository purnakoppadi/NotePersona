// The window for one action of a note. It shows a spinner while it works, and the error if it fails.
import { useEffect, useState } from 'react';
import Button from '@/components/ui/Button';
import { Dialog, DialogContent } from '@/components/ui/Dialog';
import ErrorMessage from '@/components/ui/ErrorMessage';
import { toast } from '@/components/ui/Toast';

export default function ActionDialog({
  name,
  openDialog,
  onClose,
  title,
  text,
  buttonText,
  onConfirm,
  successText,
  children,
}) {
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const isOpen = openDialog === name;

  useEffect(() => setError(''), [isOpen]);

  const confirm = async () => {
    setBusy(true);
    setError('');
    try {
      await onConfirm();
      onClose();
      toast.success(successText);
    } catch (err) {
      setError(err.message || 'Something went wrong. Please try again.');
    } finally {
      setBusy(false);
    }
  };

  return (
    <Dialog open={isOpen} onOpenChange={onClose}>
      <DialogContent title={title}>
        <p className="text-sm text-muted-foreground wrap-anywhere">{text}</p>
        {children && <div className="mt-4">{children}</div>}
        <ErrorMessage className="mt-4">{error}</ErrorMessage>
        <div className="mt-6 flex justify-end gap-2">
          <Button variant="outline" onClick={onClose}>
            Cancel
          </Button>
          <Button loading={busy} onClick={confirm}>
            {buttonText}
          </Button>
        </div>
      </DialogContent>
    </Dialog>
  );
}
