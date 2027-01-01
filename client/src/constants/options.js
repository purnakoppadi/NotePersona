// Lists and labels that several screens use.
import { GraduationCap, List, TriangleAlert, Workflow } from 'lucide-react';

export const STYLES = [
  { id: 'cheat_sheet', label: 'Cheat Sheet', description: 'Short points and formulas', icon: List },
  { id: 'visual', label: 'Visual Trace', description: 'Flowchart and dry run', icon: Workflow },
  { id: 'beginner', label: 'Beginner', description: 'Simple words, small steps', icon: GraduationCap },
  { id: 'exam_trap', label: 'Exam Traps', description: 'Edge cases and common bugs', icon: TriangleAlert },
];

export const CODING_LANGUAGES = [
  { value: 'Java', label: 'Java' },
  { value: 'C++', label: 'C++' },
  { value: 'Python', label: 'Python' },
];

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
  solutions: 'Solutions',
  diagram: 'Flowchart',
  approach: 'Approach / Pattern',
  complexity: 'Complexity',
  example: 'Code Solution',
};

// The platform and difficulty filters of My Notes. An empty value means "all".
export const PLATFORM_FILTERS = [
  { value: '', label: 'All platforms' },
  { value: 'LEETCODE', label: 'LeetCode' },
  { value: 'GEEKSFORGEEKS', label: 'GeeksforGeeks' },
  { value: 'CODECHEF', label: 'CodeChef' },
  { value: 'HACKERRANK', label: 'HackerRank' },
  { value: 'CODEFORCES', label: 'Codeforces' },
  { value: 'none', label: 'Added by hand' },
];

export const DIFFICULTY_FILTERS = [
  { value: '', label: 'All difficulties' },
  { value: 'easy', label: 'Easy' },
  { value: 'medium', label: 'Medium' },
  { value: 'hard', label: 'Hard' },
  { value: 'rating', label: 'Rating (number)' },
];

export const TIME_WINDOWS = [
  { id: null, label: 'All Time' },
  { id: 7, label: 'Last 7 Days' },
  { id: 30, label: 'Last 30 Days' },
  { id: 60, label: 'Last 60 Days' },
];

// Filters for the list of solved problems. The server sends 7 days, and tells us the day of each problem.
export const SOLVED_DAYS = [
  { id: 'today', label: 'Today', days: ['TODAY'], empty: 'No problems solved today yet' },
  { id: 'yesterday', label: 'Yesterday', days: ['YESTERDAY'], empty: 'No problems solved yesterday' },
  {
    id: 'week',
    label: 'Last 7 Days',
    days: ['TODAY', 'YESTERDAY', 'EARLIER'],
    empty: 'No problems solved in the last 7 days',
  },
];

export const SAMPLE_INPUT = `Sliding window max subarray of size k or longest substring without repeating chars.
rough code:
int l=0, ans=0; set s;
for(int r=0; r<n; r++){ while(s.contains(a[r])) s.remove(a[l++]); s.add(a[r]); ans=max(ans, r-l+1); }
confused when to shrink window with if vs while and what if k is given.`;
