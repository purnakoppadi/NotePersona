// Turns dates into text. All days are Indian days, like on the server.
const INDIA = { timeZone: 'Asia/Kolkata' };

// For example "29 Dec 2026"
export function shortDate(time) {
  return new Date(time).toLocaleDateString('en-GB', { ...INDIA, day: 'numeric', month: 'short', year: 'numeric' });
}

// For example "Thursday, 31 December 2026"
export function longDate(time) {
  return new Date(time).toLocaleDateString('en-GB', {
    ...INDIA,
    weekday: 'long',
    day: 'numeric',
    month: 'long',
    year: 'numeric',
  });
}

// For example "Thursday"
export function weekday(time) {
  return new Date(time).toLocaleDateString('en-GB', { ...INDIA, weekday: 'long' });
}

// For example "2:35 pm"
export function timeOfDay(time) {
  return new Date(time).toLocaleTimeString('en-GB', { ...INDIA, hour: 'numeric', minute: '2-digit', hour12: true });
}

// The server sends days like "2026-12-29". This makes "29 Dec" from it.
export function dayLabel(day) {
  return new Date(`${day}T12:00:00+05:30`).toLocaleDateString('en-GB', { ...INDIA, day: 'numeric', month: 'short' });
}
