// Turns the text of a flowchart into a picture (SVG). It fails if the text is not a correct flowchart.

let count = 0; // every flowchart needs its own id

// Gemini sometimes adds own colors. Without these lines, every flowchart has our colors.
function removeColors(code) {
  return code.replace(/%%\{.*?\}%%/gs, '').replace(/^\s*(style|classDef|class|linkStyle)\s.*$/gm, '');
}

export async function drawFlowchart(code, width) {
  // mermaid is a big library, so it is loaded only when a note has a flowchart
  const { default: mermaid } = await import('mermaid');
  mermaid.initialize({
    securityLevel: 'strict',
    theme: 'base',
    fontFamily: 'Instrument Sans, sans-serif',
    flowchart: { useMaxWidth: false }, // the text keeps its size, and a wide flowchart scrolls in its box
  });
  count += 1;
  const { svg } = await mermaid.render(`flowchart-${count}`, removeColors(code), { availableWidth: width });
  return svg;
}
