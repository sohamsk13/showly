import { useState } from 'react'
import { Link, useLocation, useNavigate, useParams } from 'react-router-dom'
import { api } from '../api'
import Navbar from '../components/Navbar'
import Countdown from '../components/Countdown'
import { formatRupees } from '../lib/format'

interface CheckoutState { code: string; expiresAt: string; amountPaise: number; title: string }

export default function CheckoutPage() {
  const { bookingId } = useParams()
  const nav = useNavigate()
  const state = (useLocation().state || null) as CheckoutState | null
  const [cardName, setCardName] = useState('')
  const [cardNumber, setCardNumber] = useState('')
  const [expiry, setExpiry] = useState('')
  const [cvv, setCvv] = useState('')
  const [error, setError] = useState('')
  const [paying, setPaying] = useState(false)
  const [expired, setExpired] = useState(false)

  if (!state) {
    return (
      <div className="min-h-screen"><Navbar />
        <div className="max-w-md mx-auto px-4 mt-16 text-center">
          <p className="text-slate-400">This checkout session was lost (page refresh). Your hold, if any, expires on its own.</p>
          <Link to="/" className="inline-block mt-4 px-5 py-2 rounded-full bg-fuchsia-500 text-sm font-semibold">Back to home</Link>
        </div>
      </div>
    )
  }

  const valid = cardName.trim().length > 1 && cardNumber.replace(/\D/g, '').length >= 12 && expiry.trim().length >= 4 && cvv.trim().length >= 3

  const pay = async () => {
    setPaying(true)
    setError('')
    try {
      const res = await api.pay({ bookingId: Number(bookingId), cardName, cardNumber, expiry, cvv })
      nav(`/b/${res.bookingCode}`)
    } catch (err) {
      setError((err as Error).message)
      setPaying(false)
    }
  }

  return (
    <div className="min-h-screen">
      <Navbar />
      <div className="max-w-lg mx-auto px-4 mt-8 mb-16">
        <div className="rounded-2xl border border-line bg-panel p-5">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-xs text-slate-500 uppercase tracking-wider">Paying for</p>
              <h1 className="font-bold">{state.title}</h1>
            </div>
            <div className="text-right">
              <p className="text-xs text-slate-500">Seats held for</p>
              <Countdown expiresAt={state.expiresAt} onExpired={() => setExpired(true)} />
            </div>
          </div>
          <div className="flex items-center justify-between mt-4 pt-4 border-t border-line">
            <p className="text-sm text-slate-400">Booking {state.code}</p>
            <p className="text-lg font-extrabold">{formatRupees(state.amountPaise)}</p>
          </div>
        </div>

        <div className="rounded-2xl border border-line bg-panel p-5 mt-4">
          <div className="flex items-center justify-between mb-4">
            <h2 className="font-bold text-sm">TestPay</h2>
            <span className="text-[10px] px-2 py-0.5 rounded-full bg-amber-400/10 text-amber-300 border border-amber-400/30">TEST MODE · NO REAL CHARGE</span>
          </div>
          <p className="text-xs text-slate-500 mb-3">Use 4242 4242 4242 4242 to succeed, any card ending 0002 to see a decline.</p>
          <div className="space-y-3">
            <input value={cardName} onChange={(e) => setCardName(e.target.value)} placeholder="Name on card"
              className="w-full rounded-xl bg-ink border border-line px-4 py-2.5 text-sm outline-none focus:border-fuchsia-400" />
            <input value={cardNumber} onChange={(e) => setCardNumber(e.target.value)} placeholder="Card number" inputMode="numeric"
              className="w-full rounded-xl bg-ink border border-line px-4 py-2.5 text-sm outline-none focus:border-fuchsia-400" />
            <div className="flex gap-3">
              <input value={expiry} onChange={(e) => setExpiry(e.target.value)} placeholder="MM/YY"
                className="w-1/2 rounded-xl bg-ink border border-line px-4 py-2.5 text-sm outline-none focus:border-fuchsia-400" />
              <input value={cvv} onChange={(e) => setCvv(e.target.value)} placeholder="CVV" inputMode="numeric" type="password"
                className="w-1/2 rounded-xl bg-ink border border-line px-4 py-2.5 text-sm outline-none focus:border-fuchsia-400" />
            </div>
          </div>
          {error && <p className="mt-3 text-sm text-red-400">{error}</p>}
          {expired ? (
            <p className="mt-4 text-sm text-amber-300">Your hold expired. <Link to="/" className="underline">Book again</Link> — no charge was made.</p>
          ) : (
            <button onClick={pay} disabled={!valid || paying}
              className="w-full mt-4 py-3 rounded-full bg-fuchsia-500 hover:bg-fuchsia-400 disabled:opacity-40 font-bold text-sm transition">
              {paying ? 'Processing…' : `Pay ${formatRupees(state.amountPaise)}`}
            </button>
          )}
        </div>
      </div>
    </div>
  )
}
