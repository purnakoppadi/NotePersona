export const STYLES = [
  {
    id: 'cheat_sheet',
    label: 'Cheat Sheet',
    description: 'High-density formulas, patterns & bullet points',
  },
  {
    id: 'visual',
    label: 'Visual Trace',
    description: 'ASCII diagrams, pointer states & dry runs',
  },
  {
    id: 'beginner',
    label: 'Beginner',
    description: 'Intuition-first analogies & step-by-step clarity',
  },
  {
    id: 'exam_trap',
    label: 'Exam Traps',
    description: 'Edge cases, off-by-one bugs & interview gotchas',
  },
];

export const CODING_LANGUAGES = ['Java', 'C++', 'Python'];

// Keep this list the same as CATEGORIES in NoteConstants.java
export const CATEGORIES = [
  'Array',
  'String',
  'Hashing',
  'Two Pointers',
  'Sliding Window',
  'Binary Search',
  'Sorting',
  'Stack',
  'Queue',
  'Linked List',
  'Tree',
  'Heap',
  'Graph',
  'Recursion & Backtracking',
  'Greedy',
  'Dynamic Programming',
  'Trie',
  'Bit Manipulation',
  'Math',
  'Others',
];

// The tabs of a note. The id is the name of the field in the note.
export const APPROACHES = [
  { id: 'brute_force', label: 'Brute Force', reason: 'Why it is slow' },
  { id: 'better_approach', label: 'Better', reason: 'Why it is better' },
  { id: 'optimal', label: 'Optimal', reason: 'Why it works' },
];

// The labels approach, complexity and example are only used by old notes.
export const CARD_LABELS = {
  summary: 'Problem Summary',
  intuition: 'Core Intuition',
  dryRun: 'Dry Run (Optimal)',
  traps: 'Edge Cases & Traps',
  takeaways: 'Key Takeaways',
  approach: 'Approach / Pattern',
  complexity: 'Complexity',
  example: 'Code Solution',
};

export const TIME_WINDOWS = [
  { id: null, label: 'All Time', summary: 'across all time' },
  { id: 7, label: 'Last 7 Days', summary: 'in the last 7 days' },
  { id: 30, label: 'Last 30 Days', summary: 'in the last 30 days' },
  { id: 60, label: 'Last 60 Days', summary: 'in the last 60 days' },
];

// Filters for the list of solved problems. The server sends 7 days, and tells us the day of each problem.
export const SOLVED_DAYS = [
  { label: 'Today', days: ['TODAY'], empty: 'No problems solved today yet.' },
  { label: 'Yesterday', days: ['YESTERDAY'], empty: 'No problems solved yesterday.' },
  {
    label: 'Last 7 Days',
    days: ['TODAY', 'YESTERDAY', 'EARLIER'],
    empty: 'No problems solved in the last 7 days.',
  },
];

export const SAMPLE_INPUT = `Sliding window max subarray of size k or longest substring without repeating chars.
rough code:
int l=0, ans=0; set s;
for(int r=0; r<n; r++){ while(s.contains(a[r])) s.remove(a[l++]); s.add(a[r]); ans=max(ans, r-l+1); }
confused when to shrink window with if vs while and what if k is given.`;
