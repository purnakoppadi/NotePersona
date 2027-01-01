// Shown when the data of a page could not be loaded. The user can try again.
import Button from './Button';
import ErrorMessage from './ErrorMessage';

export default function LoadError({ message, onRetry }) {
  return (
    <div className="flex flex-col items-start gap-3">
      <ErrorMessage>{message}</ErrorMessage>
      <Button variant="outline" onClick={onRetry}>
        Try again
      </Button>
    </div>
  );
}
