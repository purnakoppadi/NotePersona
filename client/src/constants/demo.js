// Sample data for the landing, login and register pages. It never comes from the server.

export const PLATFORM_NAMES = ['LeetCode', 'GeeksforGeeks', 'CodeChef', 'HackerRank', 'Codeforces'];

// markedLines are the lines that decide how fast the code is
const BRUTE_FORCE = {
  id: 'brute_force',
  label: 'Brute force',
  idea: 'Check every pair of numbers.',
  time: 'O(n²)',
  space: 'O(1)',
  markedLines: [3, 4],
  code: `int[] twoSum(int[] nums, int target) {
  int n = nums.length;
  for (int i = 0; i < n; i++) {
    for (int j = i + 1; j < n; j++) {
      if (nums[i] + nums[j] == target) {
        return new int[] {i, j};
      }
    }
  }
  return new int[0];
}`,
};

const OPTIMAL = {
  id: 'optimal',
  label: 'Optimal',
  idea: 'Remember the numbers in a map.',
  time: 'O(n)',
  space: 'O(n)',
  markedLines: [2, 5, 8],
  code: `int[] twoSum(int[] nums, int target) {
  Map<Integer, Integer> seen = new HashMap<>();
  for (int i = 0; i < nums.length; i++) {
    int need = target - nums[i];
    if (seen.containsKey(need)) {
      return new int[] {seen.get(need), i};
    }
    seen.put(nums[i], i);
  }
  return new int[0];
}`,
};

export const DEMO_NOTE = {
  title: 'Two Sum',
  source: 'LeetCode · Easy · solved today',
  category: 'Hashing',
  intuition:
    'Every number needs exactly one partner: the target minus the number. So remember every number you have seen.',
  approaches: [BRUTE_FORCE, OPTIMAL],
  dryRunInput: 'nums = [3, 8, 11, 5], target = 13',
  dryRun: [
    { number: 3, needs: 10, seen: 'nothing', result: 'save 3' },
    { number: 8, needs: 5, seen: '3', result: 'save 8' },
    { number: 11, needs: 2, seen: '3, 8', result: 'save 11' },
    { number: 5, needs: 8, seen: '3, 8, 11', result: '8 is there' },
  ],
  edgeCase: 'Look into the map before you save the number, or you use the same number twice.',
  takeaway: 'A map costs memory, but it saves you the second loop.',
};

export const DEMO_PROBLEMS = [
  { title: 'Two Sum', source: 'LeetCode · Easy', isReady: true },
  { title: 'Number of Islands', source: 'LeetCode · Medium', isReady: true },
  { title: 'Rotate Array', source: 'GeeksforGeeks · Medium', isReady: false },
];

export const DEMO_FOLDERS = [
  { name: 'Array', count: 14 },
  { name: 'Hashing', count: 8 },
  { name: 'Tree', count: 7 },
  { name: 'Graph', count: 6 },
  { name: 'Stack', count: 6 },
  { name: 'Greedy', count: 5 },
];

// The total is the sum of the folders above
export const DEMO_DASHBOARD = [
  { label: 'Solved today', value: 3 },
  { label: 'Day streak', value: 12 },
  { label: 'Total notes', value: 46 },
];
