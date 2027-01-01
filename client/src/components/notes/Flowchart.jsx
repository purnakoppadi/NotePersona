// Draws the flowchart of a note. The colors are in index.css, so dark mode works without drawing again.
import { useEffect, useRef, useState } from 'react';
import Skeleton from '@/components/ui/Skeleton';
import { drawFlowchart } from '@/utils/drawFlowchart';
import CodeBlock from './CodeBlock';

export default function Flowchart({ code }) {
  const boxRef = useRef(null);
  const [svg, setSvg] = useState(''); // empty while loading
  const [isWrong, setIsWrong] = useState(false);

  useEffect(() => {
    let active = true; // false if the user opened another note before the drawing was ready
    setSvg('');
    setIsWrong(false);
    drawFlowchart(code, boxRef.current.clientWidth)
      .then((newSvg) => active && setSvg(newSvg))
      .catch(() => active && setIsWrong(true));
    return () => {
      active = false;
    };
  }, [code]);

  return (
    <div ref={boxRef}>
      {isWrong && <CodeBlock code={code} title="Flowchart as text" />}
      {!isWrong && !svg && <Skeleton className="h-64" />}
      {/* mermaid makes safe HTML: with securityLevel "strict" a flowchart cannot run code */}
      {svg && (
        <div
          role="group"
          aria-label="Flowchart"
          tabIndex={0}
          className="flowchart overflow-x-auto rounded-md border border-border bg-card p-4 [&>svg]:mx-auto"
          dangerouslySetInnerHTML={{ __html: svg }}
        />
      )}
    </div>
  );
}
