import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { api, BookingView } from '../api'
import Navbar from '../components/Navbar'
import QRBlock from '../components/QRBlock'
import Poster from '../components/Poster'
import { formatRupees, formatShowDate, formatShowTime } from '../lib/format'

export default function ConfirmationPage() {
  const { code } = useParams()
  const [b, setB] = useState<BookingView | null>(null)
  const [error, setError] = useState('')

  useEffect(() => { api.booking(code!).then(setB).catch((e) => setError(e.message)) }, [code])

  if (error) return <div className="min-h-screen"><Navbar /><p className="p-8 text-center text-slate-500">{error}</p></div>
  if (!b) return <div className="min-h-screen"><Navbar /><p className="p-8 text-center text-slate-500">Loading…</p></div>

  const confirmed = b.status === 'CONFIRMED'
  return (
    <div className="min-h-screen">
      <Navbar />
      <div className="max-w-md mx-auto px-4 mt-8 mb-16">
        <div className="text-center">
          <div className={`mx-auto w-12 h-12 rounded-full flex items-center justify-center text-2xl font-bold ${confirmed ? 'bg-emerald-400/15 text-emerald-300' : 'bg-amber-400/15 text-amber-300'}`}>{confirmed ? '✓' : '!'}</div>
          <h1 className="text-2xl font-extrabold mt-3">{confirmed ? 'Demo booking confirmed' : `Booking ${b.status.toLowerCase()}`}</h1>
          <p className="text-sm font-semibold text-amber-300 mt-1">Not valid for entry — this is a portfolio demo.</p>
          <p className="text-xs text-slate-400 mt-1">{confirmed ? 'The full flow below works exactly like a real booking.' : 'This booking was not completed.'}</p>
        </div>

        <div className="mt-6 rounded-2xl border border-line bg-panel overflow-hidden">
          <div className="flex gap-4 p-4 items-center">
            <div className="w-16 shrink-0"><Poster title={b.title} theme={b.posterTheme} /></div>
            <div>
              <p className="font-bold">{b.title}</p>
              <p className="text-xs text-slate-400 mt-0.5">{formatShowDate(b.startsAt)} · {formatShowTime(b.startsAt)}</p>
              <p className="text-xs text-slate-400">{b.venueName}, {b.area}{b.screenName ? ` · ${b.screenName}` : ''}</p>
            </div>
          </div>
          <div className="border-t border-dashed border-line mx-4" />
          <div className="p-4 flex items-center justify-between gap-4">
            <div className="text-sm space-y-1">
              <p className="text-slate-400 text-xs">Booking code</p>
              <p className="font-mono font-bold text-lg tracking-wider">{b.code}</p>
              {b.seats.length > 0 && <p className="text-xs text-slate-300">Seats: <span className="font-semibold">{b.seats.join(', ')}</span></p>}
              {b.tiers.map((t) => <p key={t.name} className="text-xs text-slate-300">{t.qty} × {t.name}</p>)}
              <p className="text-xs text-slate-400">Paid {formatRupees(b.amountPaise)}{b.cardLast4 ? ` · card •••• ${b.cardLast4}` : ''}</p>
            </div>
            {confirmed && <QRBlock code={b.code} />}
          </div>
        </div>

        <p className="text-center text-[11px] text-slate-600 mt-4">
          Demo ticket from a portfolio project — not valid for entry. No real payment was processed.
        </p>
        <div className="flex gap-2 mt-6">
          <Link to="/" className="flex-1 text-center py-2.5 rounded-full border border-line text-sm">Book more</Link>
          <Link to="/bookings" className="flex-1 text-center py-2.5 rounded-full bg-fuchsia-500 hover:bg-fuchsia-400 font-semibold text-sm transition">My bookings</Link>
        </div>
      </div>
    </div>
  )
}
