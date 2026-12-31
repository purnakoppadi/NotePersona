// Turns a time into a short text: "just now", "25 minutes ago", "2 hours ago" or "3 days ago".
export function timeAgo(time) {
  const minutes = Math.floor((Date.now() - new Date(time).getTime()) / 60000);
  if (minutes < 1) return 'just now';
  if (minutes < 60) return withUnit(minutes, 'minute');

  const hours = Math.floor(minutes / 60);
  if (hours < 24) return withUnit(hours, 'hour');
  return withUnit(Math.floor(hours / 24), 'day');
}

function withUnit(amount, unit) {
  return `${amount} ${unit}${amount === 1 ? '' : 's'} ago`;
}
