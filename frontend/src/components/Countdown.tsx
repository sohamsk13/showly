import { useEffect, useState } from 'react'
import { formatCountdown } from '../lib/format'

export default function Countdown({ expiresAt, onExpired }: { expiresAt: string; onExpired?: () => void }) {
  const [left, setLeft] = useState(() => new Date(expiresAt).getTime() - Date.now())
  useEffect(() => {
    const t = setInterval(() => {
      const ms = new Date(expiresAt).getTime() - Date.now()
      setLeft(ms)
      if (ms <= 0) {
        clearInterval(t)
        onExpired?.()
      }
    }, 500)
    return () => clearInterval(t)
  }, [expiresAt, onExpired])
  const danger = left < 60_000
  return (
    <span className={`font-mono font-bold tabular-nums ${danger ? 'text-red-400' : 'text-amber-300'}`}>
      {formatCountdown(left)}
    </span>
  )
}
