import { useState } from 'react'
import { Link } from 'react-router-dom'
import { api, BookingView } from '../api'
import Navbar from '../components/Navbar'
import Poster from '../components/Poster'
import { formatRupees, formatShowDate, formatShowTime } from '../lib/format'

const STATUS_STYLE: Record<string, string> = {
  CONFIRMED: 'bg-emerald-400/10 text-emerald-300 border-emerald-400/30',
  PENDING: 'bg-amber-400/10 text-amber-300 border-amber-400/30',
  EXPIRED: 'bg-slate-400/10 text-slate-400 border-slate-400/30',
  CANCELLED: 'bg-red-400/10 text-red-300 border-red-400/30',
}

export default function BookingsPage() {
  const [email, setEmail] = useState('')
  const [bookings, setBookings] = useState<BookingView[] | null>(null)
  const [error, setError] = useState('')

  const lookup = async () => {
    setError('')
    try { setBookings(await api.bookingsByEmail(email)) }
    catch (e) { setError((e as Error).message) }
  }

  return (
    <div className="min-h-screen">
      <Navbar cityName={localStorage.getItem('showly-city') || undefined} />
      <div className="max-w-2xl mx-auto px-4 mt-8 mb-16">
        <h1 className="text-xl font-extrabold">My bookings</h1>
        <div className="flex gap-2 mt-4">
          <input value={email} onChange={(e) => setEmail(e.target.value)} placeholder="Email used while booking" type="email"
            onKeyDown={(e) => e.key === 'Enter' && lookup()}
            className="flex-1 rounded-xl bg-panel border border-line px-4 py-2.5 text-sm outline-none focus:border-fuchsia-400" />
          <button onClick={lookup} className="px-5 py-2.5 rounded-full bg-fuchsia-500 hover:bg-fuchsia-400 font-semibold text-sm transition">Find</button>
        </div>
        <p className="mt-2 text-[11px] text-slate-500">
          Demo lookup: bookings are found by email alone — there is no login or authorization in this
          demo, so anyone who knows the email can see its bookings. Use a throwaway email here.
        </p>
        {error && <p className="mt-3 text-sm text-red-400">{error}</p>}
        {bookings && bookings.length === 0 && <p className="mt-6 text-sm text-slate-500">No bookings for that email yet.</p>}
        <div className="mt-6 space-y-3">
          {bookings?.map((b) => (
            <Link key={b.code} to={`/b/${b.code}`} className="flex gap-3 rounded-2xl border border-line bg-panel p-3 hover:border-fuchsia-400 transition">
              <div className="w-14 shrink-0"><Poster title={b.title} theme={b.posterTheme} /></div>
              <div className="flex-1 min-w-0">
                <div className="flex items-center justify-between gap-2">
                  <p className="font-semibold text-sm truncate">{b.title}</p>
                  <span className={`text-[10px] px-2 py-0.5 rounded-full border ${STATUS_STYLE[b.status] || ''}`}>{b.status}</span>
                </div>
                <p className="text-xs text-slate-400 mt-0.5">{formatShowDate(b.startsAt)} · {formatShowTime(b.startsAt)} · {b.venueName}</p>
                <p className="text-xs text-slate-500 mt-0.5 font-mono">{b.code} · {formatRupees(b.amountPaise)}</p>
              </div>
            </Link>
          ))}
        </div>
      </div>
    </div>
  )
}
