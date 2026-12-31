import { Folder } from 'lucide-react';

// One card for each category that has notes. A click opens the folder.
export default function CategoryFolders({ folders, onOpen }) {
  return (
    <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
      {folders.map((folder) => (
        <button
          key={folder.category}
          type="button"
          onClick={() => onOpen(folder.category)}
          className="flex items-center gap-3 rounded-2xl border border-[#E2E8F0] bg-white p-5 text-left shadow-xs transition hover:border-[#0F766E]/60 dark:border-[#1E293B] dark:bg-[#111827] dark:hover:border-[#14B8A6]/60"
        >
          <span className="rounded-xl bg-teal-50 p-2.5 text-[#0F766E] dark:bg-teal-950/50 dark:text-[#14B8A6]">
            <Folder className="h-5 w-5" />
          </span>
          <span>
            <span className="block text-sm font-bold text-[#0F172A] dark:text-[#F1F5F9]">
              {folder.category}
            </span>
            <span className="text-xs text-[#475569] dark:text-[#94A3B8]">
              {folder.count} {folder.count === 1 ? 'note' : 'notes'}
            </span>
          </span>
        </button>
      ))}
    </div>
  );
}
