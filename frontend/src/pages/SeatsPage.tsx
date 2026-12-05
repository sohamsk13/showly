import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { api, SeatMap } from '../api'
import Navbar from '../components/Navbar'
import ContactModal from '../components/ContactModal'
import { summariseSelection, toggleSeat } from '../lib/seats'
import { formatRupees, formatShowDate, formatShowTime } from '../lib/format'

const CATEGORY_STYLE: Record<string, string> = {
  Classic: 'border-sky-400/60 text-sky-300',
  Prime: 'border-emerald-400/60 text-emerald-300',
  Recliner: 'border-amber-400/60 text-amber-300',
}

export default function SeatsPage() {
  const { showtimeId } = useParams()
  const nav = useNavigate()
  const [map, setMap] = useState<SeatMap | null>(null)
  const [selected, setSelected] = useState<number[]>([])
  const [contactOpen, setContactOpen] = useState(false)
  const [error, setError] = useState('')
  const cityName = localStorage.getItem('showly-city') || undefined

  const load = () => api.seatMap(Number(showtimeId)).then(setMap)
  useEffect(() => { load() }, [showtimeId])

  if (!map) return <div className="min-h-screen"><Navbar cityName={cityName} /><p className="p-8 text-slate-500">Loading seats…</p></div>
  const sel = summariseSelection(map.rows, selected)

  const placeHold = async (name: string, email: string, phone: string) => {
    try {
      const hold = await api.hold({ showtimeId: map.showtimeId, showSeatIds: selected, name, email, phone })
      nav(`/checkout/${hold.bookingId}`, {
        state: { code: hold.code, expiresAt: hold.expiresAt, amountPaise: hold.amountPaise, title: map.title },
      })
    } catch (err) {
      setError((err as Error).message)
      setContactOpen(false)
      setSelected([])
      load()
    }
  }

  const categories = [...new Set(map.rows.map((r) => r.category))]

  return (
    <div className="min-h-screen pb-32">
      <Navbar cityName={cityName} />
      <div className="max-w-4xl mx-auto px-4 mt-4">
        <h1 className="text-lg sm:text-xl font-bold">{map.title}</h1>
        <p className="text-xs text-slate-400 mt-0.5">
          {map.venueName}{map.screenName ? ` · ${map.screenName}` : ''} · {formatShowDate(map.startsAt)}, {formatShowTime(map.startsAt)}
        </p>

        {error && <p className="mt-3 text-sm text-red-400 bg-red-400/10 border border-red-400/30 rounded-xl px-4 py-2">{error}</p>}

        <div className="mt-8 mb-2 mx-auto w-3/4 max-w-md">
          <div className="h-2 rounded-t-[100%] bg-gradient-to-r from-transparent via-fuchsia-400/70 to-transparent" />
          <p className="text-center text-[10px] tracking-[0.3em] text-slate-500 mt-1">SCREEN THIS WAY</p>
        </div>

        <p className="sm:hidden text-center text-[11px] text-slate-500 mt-4">Swipe the seat map sideways to see every column →</p>
        <div className="overflow-x-auto mt-6">
          <div className="min-w-[520px] space-y-1.5">
            {map.rows.map((row) => {
              const prevIdx = map.rows.indexOf(row) - 1
              const newCategory = prevIdx < 0 || map.rows[prevIdx].category !== row.category
              return (
                <div key={row.row}>
                  {newCategory && (
                    <p className="text-[11px] text-slate-500 mt-3 mb-1">
                      {row.category} · {formatRupees(row.pricePaise)}
                    </p>
                  )}
                  <div className="flex items-center gap-1.5">
                    <span className="w-5 text-[11px] text-slate-500">{row.row}</span>
                    <div className="flex gap-1.5 flex-1 justify-center">
                      {row.seats.map((s) => {
                        const isSel = selected.includes(s.showSeatId)
                        const taken = s.status !== 'AVAILABLE'
                        return (
                          <button
                            key={s.showSeatId}
                            disabled={taken}
                            onClick={() => setSelected((cur) => toggleSeat(map.rows, cur, s.showSeatId))}
                            aria-label={`Seat ${row.row}${s.seatNo} ${taken ? s.status.toLowerCase() : 'available'}`}
                            className={`w-7 h-6 rounded-t-md border text-[9px] font-medium transition ${
                              isSel
                                ? 'bg-fuchsia-500 border-fuchsia-500 text-white'
                                : taken
                                  ? 'bg-line/60 border-line text-slate-600 cursor-not-allowed'
                                  : `${CATEGORY_STYLE[s.category] || 'border-line'} hover:bg-fuchsia-500/20`
                            }`}
                          >
                            {s.seatNo}
                          </button>
                        )
                      })}
                    </div>
                    <span className="w-5 text-[11px] text-slate-500 text-right">{row.row}</span>
                  </div>
                </div>
              )
            })}
          </div>
        </div>

        <div className="flex flex-wrap gap-4 mt-6 justify-center text-xs text-slate-400">
          {categories.map((c) => (
            <span key={c} className="flex items-center gap-1.5">
              <span className={`w-3 h-3 rounded-sm border ${CATEGORY_STYLE[c] || 'border-line'}`} /> {c}
            </span>
          ))}
          <span className="flex items-center gap-1.5"><span className="w-3 h-3 rounded-sm bg-fuchsia-500" /> Selected</span>
          <span className="flex items-center gap-1.5"><span className="w-3 h-3 rounded-sm bg-line/60" /> Sold</span>
        </div>
      </div>

      <div className="fixed bottom-0 inset-x-0 bg-panel/95 backdrop-blur border-t border-line">
        <div className="max-w-4xl mx-auto px-4 py-3 flex items-center justify-between gap-3">
          <div className="text-sm min-w-0">
            {sel.ids.length === 0 ? (
              <p className="text-slate-400">Tap seats to select · max 10</p>
            ) : (
              <p className="truncate">
                <span className="font-semibold">{sel.labels.join(', ')}</span>
                <span className="text-slate-400"> · {sel.ids.length} seat{sel.ids.length > 1 ? 's' : ''} · </span>
                <span className="font-bold">{formatRupees(sel.totalPaise)}</span>
              </p>
            )}
          </div>
          <button
            disabled={sel.ids.length === 0}
            onClick={() => setContactOpen(true)}
            className="px-6 py-2.5 rounded-full bg-fuchsia-500 hover:bg-fuchsia-400 disabled:opacity-40 font-semibold text-sm transition shrink-0"
          >
            Continue
          </button>
        </div>
      </div>

      {contactOpen && <ContactModal onClose={() => setContactOpen(false)} onSubmit={placeHold} />}
    </div>
  )
}
