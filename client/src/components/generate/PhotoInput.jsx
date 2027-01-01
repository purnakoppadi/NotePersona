// Choose or drop a photo of your notes. After that you see a preview, and you can remove it.
import { useEffect, useState } from 'react';
import { cn } from 'cn';
import { ImagePlus, X } from 'lucide-react';
import Button from '@/components/ui/Button';
import ErrorMessage from '@/components/ui/ErrorMessage';

// The server has the same rules
const PHOTO_TYPES = ['image/png', 'image/jpeg', 'image/webp'];
const MAX_BYTES = 5 * 1024 * 1024;

export default function PhotoInput({ photo, onChange }) {
  const [error, setError] = useState('');
  const [isDragging, setIsDragging] = useState(false);

  const choose = (file) => {
    if (!file) return;
    if (!PHOTO_TYPES.includes(file.type)) return setError('Please choose a PNG, JPEG or WEBP photo.');
    if (file.size > MAX_BYTES) return setError('This photo is bigger than 5 MB. Please choose a smaller one.');
    setError('');
    onChange(file);
  };

  const handleDrop = (event) => {
    event.preventDefault();
    setIsDragging(false);
    choose(event.dataTransfer.files[0]);
  };

  if (photo) return <PhotoPreview photo={photo} onRemove={() => onChange(null)} />;

  return (
    <div className="flex flex-col gap-3">
      <label
        onDragOver={(event) => {
          event.preventDefault(); // without this, the browser opens the photo instead of dropping it here
          setIsDragging(true);
        }}
        onDragLeave={() => setIsDragging(false)}
        onDrop={handleDrop}
        className={cn(
          'relative flex cursor-pointer flex-col items-center gap-2 rounded-md border border-dashed px-4 py-10 text-center text-sm transition-colors',
          'has-focus-visible:outline-2 has-focus-visible:outline-offset-2 has-focus-visible:outline-primary',
          isDragging ? 'border-primary bg-primary/10' : 'border-border hover:border-muted-foreground/60 hover:bg-muted'
        )}
      >
        <input
          type="file"
          accept={PHOTO_TYPES.join()}
          onChange={(event) => choose(event.target.files[0])}
          className="sr-only"
        />
        <ImagePlus className="size-6 text-muted-foreground" aria-hidden="true" />
        <span className="font-semibold">Choose a photo or drop it here</span>
        <span className="text-muted-foreground">Handwriting, a whiteboard or a screenshot. PNG, JPEG or WEBP, up to 5&nbsp;MB.</span>
      </label>
      <ErrorMessage>{error}</ErrorMessage>
    </div>
  );
}

function PhotoPreview({ photo, onRemove }) {
  const [url, setUrl] = useState('');

  // The browser gives the photo a temporary address. We free it again when we do not need it any more.
  useEffect(() => {
    const newUrl = URL.createObjectURL(photo);
    setUrl(newUrl);
    return () => URL.revokeObjectURL(newUrl);
  }, [photo]);

  return (
    <figure className="overflow-hidden rounded-md border border-border">
      {url && <img src={url} alt="The photo you chose" className="max-h-72 w-full bg-muted object-contain" />}
      <figcaption className="flex items-center justify-between gap-3 border-t border-border py-2 pr-2 pl-4 text-sm">
        <span className="truncate" title={photo.name}>
          {photo.name}
        </span>
        <Button variant="ghost" size="sm" onClick={onRemove}>
          <X className="size-4" aria-hidden="true" />
          Remove
        </Button>
      </figcaption>
    </figure>
  );
}
