// A small chart: how the time grows with a bigger input. The selected solution is drawn in its color.
import { cn } from 'cn';

const SLOW_CURVE = 'M8 76 Q 68 76 128 8';
const FAST_CURVE = 'M8 76 L 148 52';

export default function GrowthCurve({ isSlow }) {
  const activeCurve = isSlow ? SLOW_CURVE : FAST_CURVE;
  const otherCurve = isSlow ? FAST_CURVE : SLOW_CURVE;

  return (
    <svg
      viewBox="0 0 176 92"
      role="img"
      aria-label={isSlow ? 'The time grows very fast with n squared' : 'The time grows slowly with n'}
      className="h-20 w-40 shrink-0 fill-none sm:h-24 sm:w-46"
    >
      <path d="M8 4 V 76 H 160" className="stroke-border" strokeWidth="2" />
      <path d={otherCurve} className="stroke-muted-foreground/50" strokeWidth="2" strokeDasharray="4 4" />
      <path
        d={activeCurve}
        pathLength="1"
        strokeDasharray="1"
        strokeWidth="4"
        className={cn('animate-draw', isSlow ? 'stroke-slow' : 'stroke-primary')}
      />
      <g className="fill-muted-foreground font-mono text-[11px]">
        <text x="134" y="14">n²</text>
        <text x="154" y="54">n</text>
        <text x="8" y="90">input size</text>
      </g>
    </svg>
  );
}
