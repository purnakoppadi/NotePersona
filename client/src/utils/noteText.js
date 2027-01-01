// Text helpers for notes: clean bullets, line breaks and the text for "Copy Markdown".
import { APPROACHES, CARD_LABELS } from '../constants/options';

// Removes a bullet or number at the start, because the list already shows one.
export function cleanBulletText(text) {
  if (typeof text !== 'string') return '';
  return text.replace(/^\s*(?:[-*•]+|\d+[.)])\s+/, '').trim();
}

// Only for old notes: puts every "- point" on its own line.
export function formatMultilineText(text) {
  if (typeof text !== 'string') return '';
  return text
    .replace(/\r\n/g, '\n')
    .replace(/\s+-\s+(?=[A-Z0-9`(*\[])/g, '\n• ')
    .replace(/^\s*[-*]\s+/gm, '• ')
    .trim();
}

// Splits a text into blocks: a normal line is a text, and points ("- point") that follow each other are a list.
export function textBlocks(text) {
  const blocks = [];
  for (const line of (text || '').split('\n').filter((part) => part.trim())) {
    const isPoint = /^\s*[-*•]\s/.test(line);
    if (isPoint && Array.isArray(blocks.at(-1))) blocks.at(-1).push(line);
    else blocks.push(isPoint ? [line] : line);
  }
  return blocks;
}

// The parts of a note in reading order. A part without content is left out.
// Old notes have no solutions, so they use the parts "approach", "complexity" and "example".
export function noteSections(note) {
  const parts = [
    ['summary', note.problem_summary],
    ['intuition', note.core_intuition],
    ['approach', note.key_formula_or_approach],
    ['complexity', note.time_space_complexity],
    ['example', note.code_or_example],
    ['solutions', note.optimal],
    ['dryRun', note.dry_run],
    ['traps', note.edge_cases_or_traps?.length],
    ['takeaways', note.key_takeaways?.length],
    ['diagram', note.mermaid_diagram],
  ];
  return parts.filter(([, content]) => content).map(([id]) => ({ id, title: CARD_LABELS[id] }));
}

export function noteToMarkdown(note, meta) {
  const lines = headerLines(note, meta);
  if (note.optimal) {
    lines.push(...newNoteLines(note, meta.coding_language));
  } else {
    lines.push(...oldNoteLines(note));
  }
  if (note.mermaid_diagram) {
    lines.push('## Visual Flow (Mermaid)', '```mermaid', note.mermaid_diagram, '```');
  }
  return lines.join('\n');
}

function headerLines(note, meta) {
  const lines = [
    `# ${note.title}`,
    '',
    `**Category:** ${meta.category || note.category}`,
    `**Pattern / Topic:** ${note.pattern_or_topic}`,
    `**Style:** ${meta.style} | **Language:** ${meta.coding_language}`,
  ];
  if (note.tags?.length) {
    lines.push(`**Tags:** ${note.tags.map((tag) => `#${tag}`).join(', ')}`);
  }
  lines.push('');
  return lines;
}

function newNoteLines(note, language) {
  const lines = [
    ...textSection(CARD_LABELS.summary, note.problem_summary),
    ...textSection(CARD_LABELS.intuition, note.core_intuition),
  ];
  for (const { id, label, reason } of APPROACHES) {
    if (note[id]) {
      lines.push(...approachLines(note[id], label, reason, language));
    }
  }
  lines.push(
    ...codeSection(CARD_LABELS.dryRun, note.dry_run, 'text'),
    ...listSection(CARD_LABELS.traps, note.edge_cases_or_traps),
    ...listSection(CARD_LABELS.takeaways, note.key_takeaways)
  );
  return lines;
}

function approachLines(approach, label, reason, language = '') {
  const steps = (approach.steps || []).map((step, index) => `${index + 1}. ${cleanBulletText(step)}`);
  return [
    `## ${label}: ${approach.name}`,
    approach.idea,
    '',
    ...steps,
    '',
    `\`\`\`${language.toLowerCase()}`,
    approach.code,
    '```',
    '',
    `**Time:** ${approach.time_complexity} | **Space:** ${approach.space_complexity}`,
    '',
    `**${reason}:** ${approach.explanation}`,
    '',
  ];
}

// Old notes have no approaches, so they keep their own layout.
function oldNoteLines(note) {
  return [
    ...textSection(CARD_LABELS.intuition, note.core_intuition),
    ...textSection(CARD_LABELS.approach, note.key_formula_or_approach),
    ...textSection(CARD_LABELS.complexity, note.time_space_complexity),
    ...listSection(CARD_LABELS.traps, note.edge_cases_or_traps),
    ...codeSection(CARD_LABELS.example, note.code_or_example, ''),
  ];
}

function textSection(title, text) {
  return text ? [`## ${title}`, text, ''] : [];
}

function codeSection(title, code, language) {
  return code ? [`## ${title}`, `\`\`\`${language}`, code, '```', ''] : [];
}

function listSection(title, items) {
  return items?.length ? [`## ${title}`, ...items.map((item) => `- ${cleanBulletText(item)}`), ''] : [];
}
