import { qrMatrix } from '../lib/seats'

export default function QRBlock({ code, size = 120 }: { code: string; size?: number }) {
  const m = qrMatrix(code)
  const cell = size / m.length
  return (
    <svg width={size} height={size} viewBox={`0 0 ${size} ${size}`} className="rounded-lg bg-white p-1" role="img" aria-label="Demo booking code">
      {m.flatMap((row, r) =>
        row.map((on, c) =>
          on ? <rect key={`${r}-${c}`} x={c * cell} y={r * cell} width={cell} height={cell} fill="#0b0b12" /> : null
        )
      )}
    </svg>
  )
}
