-- The first version of "Coding Platforms" only knew LeetCode, GeeksforGeeks and CodeChef.
-- The database remembers this list, so it refuses HackerRank and Codeforces. This file removes the old lists.
--
-- When to run it: once, on a database that was already used with the first version.
-- A new, empty database does not need it. You can run it twice, and it never changes or deletes your data.

ALTER TABLE IF EXISTS platform_accounts DROP CONSTRAINT IF EXISTS platform_accounts_platform_check;
ALTER TABLE IF EXISTS solved_problems DROP CONSTRAINT IF EXISTS solved_problems_platform_check;
ALTER TABLE IF EXISTS notes DROP CONSTRAINT IF EXISTS notes_platform_check;

-- To check the result, run this line. It must show no rows:
-- SELECT conname FROM pg_constraint WHERE conname LIKE '%platform_check%';
