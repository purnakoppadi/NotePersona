// The menu of an opened note: copy, change the category, regenerate and delete.
import { useState } from 'react';
import { ClipboardCopy, FolderInput, MoreHorizontal, RefreshCw, Trash2 } from 'lucide-react';
import { buttonStyles } from '@/components/ui/Button';
import { Menu, MenuContent, MenuItem, MenuTrigger } from '@/components/ui/Menu';
import Select from '@/components/ui/Select';
import { toast } from '@/components/ui/Toast';
import { CATEGORIES, STYLES } from '@/constants/options';
import { noteToMarkdown } from '@/utils/noteText';
import ActionDialog from './ActionDialog';

export default function NoteMenu({ note, onChangeCategory, onRegenerate, onDelete }) {
  const [openDialog, setOpenDialog] = useState(''); // '' or 'category' or 'regenerate' or 'delete'
  const [choice, setChoice] = useState(''); // the selected category or style

  const open = (dialog, firstChoice = '') => {
    setChoice(firstChoice);
    setOpenDialog(dialog);
  };

  const copyMarkdown = async () => {
    try {
      await navigator.clipboard.writeText(noteToMarkdown(note.generated_json, note));
      toast.success('Copied as Markdown');
    } catch {
      toast.error('Your browser blocked the clipboard.');
    }
  };

  const dialogProps = { openDialog, onClose: () => setOpenDialog('') };
  const otherStyle = STYLES.find((style) => style.id !== note.style).id;

  return (
    <>
      <Menu>
        <MenuTrigger className={buttonStyles('outline')}>
          <MoreHorizontal className="size-4" aria-hidden="true" />
          Options
        </MenuTrigger>
        <MenuContent>
          <MenuItem icon={ClipboardCopy} onSelect={copyMarkdown}>Copy as Markdown</MenuItem>
          <MenuItem icon={FolderInput} onSelect={() => open('category', note.category)}>Change category</MenuItem>
          <MenuItem icon={RefreshCw} onSelect={() => open('regenerate', otherStyle)}>Regenerate</MenuItem>
          <MenuItem icon={Trash2} onSelect={() => open('delete')}>Delete</MenuItem>
        </MenuContent>
      </Menu>

      <ActionDialog
        {...dialogProps}
        name="category"
        title="Change category"
        text="The note moves to another folder."
        buttonText="Move note"
        onConfirm={() => onChangeCategory(choice)}
        successText={`Moved to ${choice}`}
      >
        <Select aria-label="Category" value={choice} onChange={(event) => setChoice(event.target.value)}>
          {CATEGORIES.map((category) => (
            <option key={category}>{category}</option>
          ))}
        </Select>
      </ActionDialog>

      <ActionDialog
        {...dialogProps}
        name="regenerate"
        title="Regenerate this note"
        text="Gemini writes the note again in another style. The old text is replaced. This can take 30 seconds."
        buttonText="Regenerate"
        onConfirm={() => onRegenerate(choice)}
        successText="The note is new now"
      >
        <Select aria-label="Learning style" value={choice} onChange={(event) => setChoice(event.target.value)}>
          {STYLES.map((style) => (
            <option key={style.id} value={style.id}>
              {style.label}
            </option>
          ))}
        </Select>
      </ActionDialog>

      <ActionDialog
        {...dialogProps}
        name="delete"
        title="Delete this note?"
        text={`"${note.title}" will be deleted. You cannot get it back.`}
        buttonText="Delete note"
        onConfirm={onDelete}
        successText="Note deleted"
      />
    </>
  );
}
