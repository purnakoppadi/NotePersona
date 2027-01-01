// Colors the code of a note. Only our three languages are loaded, so the file stays small.
import hljs from 'highlight.js/lib/core';
import cpp from 'highlight.js/lib/languages/cpp';
import java from 'highlight.js/lib/languages/java';
import python from 'highlight.js/lib/languages/python';

hljs.registerLanguage('java', java);
hljs.registerLanguage('c++', cpp);
hljs.registerLanguage('python', python);

// Returns HTML. highlight.js turns < and & of the code into safe text, so code can never run in the page.
export function highlightCode(code, language = '') {
  const name = language.toLowerCase();
  return hljs.getLanguage(name) ? hljs.highlight(code, { language: name }).value : hljs.highlightAuto(code).value;
}
