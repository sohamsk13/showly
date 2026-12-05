import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { api, EventDetail, ShowInfo } from '../api'
import Navbar from '../components/Navbar'
import Poster from '../components/Poster'
import ContactModal from '../components/ContactModal'
import { durationText, formatRupees, formatShowDate, formatShowTime } from '../lib/format'

export default function EventPage() {
  const { id } = useParams()
  const nav = useNavigate()
  const [detail, setDetail] = useState<EventDetail | null>(null)
  const [qty, setQty] = useState<Record<number, number>>({})
  const [contactFor, setContactFor] = useState<ShowInfo | null>(null)
  const [error, setError] = useState('')
  const cityName = localStorage.getItem('showly-city') || undefined

  useEffect(() => { api.eventDetail(Number(id)).then(setDetail) }, [id])

  if (!detail) return <div className="min-h-screen"><Navbar cityName={cityName} /><p className="p-8 text-slate-500">Loading…</p></div>
  const e = detail.event

  const totalFor = (s: ShowInfo) =>
    (s.tiers || []).reduce((sum, t) => sum + (qty[t.tierId] || 0) * t.pricePaise, 0)
  const countFor = (s: ShowInfo) =>
    (s.tiers || []).reduce((sum, t) => sum + (qty[t.tierId] || 0), 0)

  const placeHold = async (name: string, email: string, phone: string) => {
    const s = contactFor!
    try {
      const tiers = (s.tiers || [])
        .filter((t) => (qty[t.tierId] || 0) > 0)
        .map((t) => ({ tierId: t.tierId, qty: qty[t.tierId] }))
      const hold = await api.hold({ showtimeId: s.showtimeId, tiers, name, email, phone })
      nav(`/checkout/${hold.bookingId}`, { state: { code: hold.code, expiresAt: hold.expiresAt, amountPaise: hold.amountPaise, title: e.title } })
    } catch (err) {
      setError((err as Error).message)
      setContactFor(null)
    }
  }

  return (
    <div className="min-h-screen">
      <Navbar cityName={cityName} />
      <div className="max-w-6xl mx-auto px-4 mt-6">
        <div className="flex gap-5 items-start">
          <div className="w-28 sm:w-44 shrink-0"><Poster title={e.title} theme={e.posterTheme} /></div>
          <div className="pt-1">
            <h1 className="text-xl sm:text-3xl font-extrabold">{e.title}</h1>
            <div className="flex flex-wrap gap-2 mt-2 text-xs">
              <span className="px-2 py-1 rounded-full bg-fuchsia-400/10 text-fuchsia-300">{e.category}</span>
              <span className="px-2 py-1 rounded-full bg-panel border border-line">{e.language}</span>
              {e.durationMin && <span className="px-2 py-1 rounded-full bg-panel border border-line">{durationText(e.durationMin)}</span>}
            </div>
            <p className="text-fuchsia-200 text-sm mt-2">{e.artist}</p>
            <p className="text-slate-400 text-sm mt-2 max-w-2xl">{e.synopsis}</p>
          </div>
        </div>

        {error && <p className="mt-4 text-sm text-red-400 bg-red-400/10 border border-red-400/30 rounded-xl px-4 py-2">{error}</p>}

        <h2 className="text-lg font-bold mt-8 mb-3">Pick a date & tickets</h2>
        <div className="space-y-3 mb-14">
          {detail.shows.map((s) => (
            <div key={s.showtimeId} className="rounded-2xl border border-line bg-panel p-4">
              <div className="flex flex-wrap items-baseline justify-between gap-2">
                <div>
                  <p className="font-semibold">{formatShowDate(s.startsAt)} · {formatShowTime(s.startsAt)}</p>
                  <p className="text-xs text-slate-500">{s.venueName}, {s.area}</p>
                </div>
                <p className="text-xs text-slate-400">General admission</p>
              </div>
              <div className="mt-3 space-y-2">
                {(s.tiers || []).map((t) => (
                  <div key={t.tierId} className="flex items-center justify-between rounded-xl bg-ink border border-line px-4 py-2.5">
                    <div>
                      <p className="text-sm font-medium">{t.name}</p>
                      <p className="text-xs text-slate-500">{t.remaining > 0 ? `${t.remaining} left` : 'Sold out'}</p>
                    </div>
                    <div className="flex items-center gap-3">
                      <p className="text-sm font-semibold">{formatRupees(t.pricePaise)}</p>
                      <div className="flex items-center gap-2">
                        <button
                          aria-label={`fewer ${t.name}`}
                          className="w-7 h-7 rounded-full border border-line hover:border-fuchsia-400 disabled:opacity-30"
                          disabled={!qty[t.tierId]}
                          onClick={() => setQty({ ...qty, [t.tierId]: (qty[t.tierId] || 0) - 1 })}
                        >−</button>
                        <span className="w-4 text-center text-sm">{qty[t.tierId] || 0}</span>
                        <button
                          aria-label={`more ${t.name}`}
                          className="w-7 h-7 rounded-full border border-line hover:border-fuchsia-400 disabled:opacity-30"
                          disabled={t.remaining === 0 || (qty[t.tierId] || 0) >= Math.min(10, t.remaining)}
                          onClick={() => setQty({ ...qty, [t.tierId]: (qty[t.tierId] || 0) + 1 })}
                        >+</button>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
              {countFor(s) > 0 && (
                <div className="flex items-center justify-between mt-3">
                  <p className="text-sm text-slate-300">{countFor(s)} ticket{countFor(s) > 1 ? 's' : ''} · <span className="font-bold text-white">{formatRupees(totalFor(s))}</span></p>
                  <button
                    onClick={() => setContactFor(s)}
                    className="px-5 py-2 rounded-full bg-fuchsia-500 hover:bg-fuchsia-400 font-semibold text-sm transition"
                  >
                    Continue
                  </button>
                </div>
              )}
            </div>
          ))}
        </div>
      </div>
      {contactFor && (
        <ContactModal
          onClose={() => setContactFor(null)}
          onSubmit={placeHold}
        />
      )}
    </div>
  )
}
