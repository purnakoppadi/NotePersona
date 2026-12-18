export const SUBJECTS = [
  { id: 'DSA', label: 'DSA', hint: 'Algorithms, patterns & complexity' },
  { id: 'Aptitude', label: 'Aptitude', hint: 'Shortcuts, ratios & timed math' },
  { id: 'Core CS', label: 'Core CS', hint: 'OS, DBMS, CN & OOP internals' },
];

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

export const APTITUDE_TOPICS = [
  'Percentages & Profit/Loss',
  'Time, Speed & Distance',
  'Time & Work',
  'Ratios & Mixtures',
  'Permutations & Probability',
  'Number System & Puzzles',
];

export const CORE_CS_AREAS = [
  'Operating Systems (OS)',
  'DBMS & SQL',
  'Computer Networks (CN)',
  'OOPs & System Design',
];

export const SUBJECT_CARD_LABELS = {
  DSA: {
    intuition: 'Core Intuition',
    approach: 'Approach / Pattern',
    traps: 'Edge Cases & Traps',
    complexity: 'Complexity',
    example: 'Code Solution',
  },
  Aptitude: {
    intuition: 'Core Concept',
    approach: 'Key Formula & Shortcut',
    traps: 'Common Exam Traps',
    complexity: 'Time Target / Difficulty',
    example: 'Solved Step-by-Step Example',
  },
  'Core CS': {
    intuition: 'Core Definition',
    approach: 'How It Works / Key Differences',
    traps: 'Interview Traps & Gotchas',
    complexity: 'Complexity',
    example: 'Real-World Example / Query',
  },
};

export function getSubjectCardLabels(subject) {
  return SUBJECT_CARD_LABELS[subject] || SUBJECT_CARD_LABELS.DSA;
}

export function shouldShowComplexity(subject, value) {
  if (subject === 'DSA') return true;
  if (!value) return false;
  return value.trim().toUpperCase() !== 'N/A';
}

export const TIME_WINDOWS = [
  { id: null, label: 'All Time', summary: 'across all time' },
  { id: 7, label: 'Last 7 Days', summary: 'in the last 7 days' },
  { id: 30, label: 'Last 30 Days', summary: 'in the last 30 days' },
  { id: 60, label: 'Last 60 Days', summary: 'in the last 60 days' },
];

export const SAMPLE_INPUTS = {
  DSA: `Sliding window max subarray of size k or longest substring without repeating chars.
rough code:
int l=0, ans=0; set s;
for(int r=0; r<n; r++){ while(s.contains(a[r])) s.remove(a[l++]); s.add(a[r]); ans=max(ans, r-l+1); }
confused when to shrink window with if vs while and what if k is given.`,
  Aptitude: `Two trains 120m and 180m long run in opposite directions at 54 km/h and 36 km/h. How long to cross each other completely? Also what if same direction? Keep forgetting 5/18 vs 18/5 conversion.`,
  'Core CS': `DBMS normalization 1NF vs 2NF vs 3NF vs BCNF. Prime vs non-prime attributes, partial dependency, transitive dependency, and why BCNF is stricter than 3NF (lossless join vs dependency preservation).`,
};
