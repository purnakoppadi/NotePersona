// Filters, sorts and groups the notes of My Notes. Everything happens in the browser.

const DAY = 24 * 60 * 60 * 1000;

// Other words that some platforms use for the three levels
const LEVELS = { school: 'easy', basic: 'easy', advanced: 'hard', expert: 'hard' };

// The day the problem was solved, or the day the note was saved
export function noteDate(note) {
  return note.solved_at || note.created_at;
}

// CodeChef and Codeforces use numbers like 1200. All numbers belong to the group "rating".
function difficultyGroup(note) {
  const difficulty = (note.difficulty || '').toLowerCase();
  if (/^\d+$/.test(difficulty)) return 'rating';
  return LEVELS[difficulty] || difficulty;
}

function searchText(note) {
  return [note.title, note.generated_json?.pattern_or_topic, ...note.tags].join(' ').toLowerCase();
}

// Returns the matching notes, newest first
export function filterNotes(notes, { folder, search, days, platform, difficulty }) {
  const words = search.trim().toLowerCase();
  const since = days ? Date.now() - days * DAY : 0;

  return notes
    .filter(
      (note) =>
        (!folder || note.category === folder) &&
        (!words || searchText(note).includes(words)) &&
        new Date(noteDate(note)).getTime() >= since &&
        (!platform || (note.platform || 'none') === platform) &&
        (!difficulty || difficultyGroup(note) === difficulty)
    )
    .sort((first, second) => new Date(noteDate(second)) - new Date(noteDate(first)));
}

// One entry for each category that has notes, the biggest one first
export function groupByFolder(notes) {
  const folders = {};
  for (const note of notes) {
    const folder = (folders[note.category] ??= { name: note.category, count: 0, notRevised: 0 });
    folder.count += 1;
    if (!note.last_revised_at) folder.notRevised += 1;
  }
  return Object.values(folders).sort((first, second) => second.count - first.count);
}
