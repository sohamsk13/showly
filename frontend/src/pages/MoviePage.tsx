import { useEffect, useMemo, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { api, MovieDetail } from '../api'
import Navbar from '../components/Navbar'
import Poster from '../components/Poster'
import { durationText, formatRupees, formatShowTime } from '../lib/format'

export default function MoviePage() {
  const { id } = useParams()
  const [detail, setDetail] = useState<MovieDetail | null>(null)
  const [dayIdx, setDayIdx] = useState(0)
  const cityName = localStorage.getItem('showly-city') || undefined

  useEffect(() => {
    api.cities().then((cs) => {
      const city = cs.find((c) => c.name === cityName)
      api.movieDetail(Number(id), city?.id).then(setDetail)
    })
  }, [id, cityName])

  const day = detail?.dates[dayIdx]
  const dayLabel = useMemo(() => (d: string) => {
    const date = new Date(d + 'T00:00:00')
    const today = new Date()
    const isToday = date.toDateString() === today.toDateString()
    return isToday ? 'Today' : date.toLocaleDateString('en-IN', { weekday: 'short' })
  }, [])

  if (!detail) return <div className="min-h-screen"><Navbar cityName={cityName} /><p className="p-8 text-slate-500">Loading…</p></div>
  const m = detail.movie

  return (
    <div className="min-h-screen">
      <Navbar cityName={cityName} />
      <div className="max-w-6xl mx-auto px-4 mt-6">
        <div className="flex gap-5 items-start">
          <div className="w-28 sm:w-44 shrink-0"><Poster title={m.title} theme={m.posterTheme} /></div>
          <div className="pt-1">
            <h1 className="text-xl sm:text-3xl font-extrabold">{m.title}</h1>
            <div className="flex flex-wrap gap-2 mt-2 text-xs">
              {m.rating && <span className="px-2 py-1 rounded-full bg-amber-400/10 text-amber-300">★ {m.rating}</span>}
              <span className="px-2 py-1 rounded-full bg-panel border border-line">{m.certificate}</span>
              <span className="px-2 py-1 rounded-full bg-panel border border-line">{m.language}</span>
              <span className="px-2 py-1 rounded-full bg-panel border border-line">{durationText(m.durationMin)}</span>
            </div>
            <p className="text-slate-400 text-sm mt-3 max-w-2xl">{m.synopsis}</p>
          </div>
        </div>

        <div className="flex gap-2 mt-8 overflow-x-auto pb-2">
          {detail.dates.map((d, i) => (
            <button
              key={d.date}
              onClick={() => setDayIdx(i)}
              className={`px-4 py-2 rounded-xl text-sm font-medium shrink-0 border transition ${
                i === dayIdx ? 'bg-fuchsia-500 border-fuchsia-500 text-white' : 'border-line bg-panel hover:border-fuchsia-400'
              }`}
            >
              <span className="block text-[11px] opacity-80">{dayLabel(d.date)}</span>
              {new Date(d.date + 'T00:00:00').toLocaleDateString('en-IN', { day: 'numeric', month: 'short' })}
            </button>
          ))}
        </div>

        <div className="mt-4 space-y-3 mb-14">
          {day?.venues.map((v) => (
            <div key={v.venueId} className="rounded-2xl border border-line bg-panel p-4">
              <div className="flex items-baseline justify-between">
                <div>
                  <p className="font-semibold">{v.venueName}</p>
                  <p className="text-xs text-slate-500">{v.area}</p>
                </div>
                <p className="text-xs text-slate-400">from {formatRupees(v.minPricePaise)}</p>
              </div>
              <div className="flex flex-wrap gap-2 mt-3">
                {v.shows.map((s) => (
                  <Link
                    key={s.showtimeId}
                    to={`/show/${s.showtimeId}/seats`}
                    className={`px-3 py-2 rounded-lg border text-sm transition ${
                      (s.availableSeats ?? 0) === 0
                        ? 'border-line text-slate-600 pointer-events-none line-through'
                        : 'border-emerald-500/40 text-emerald-300 hover:bg-emerald-400/10'
                    }`}
                  >
                    {formatShowTime(s.startsAt)}
                    <span className="block text-[10px] text-slate-500">{s.screenName}</span>
                  </Link>
                ))}
              </div>
            </div>
          ))}
          {day?.venues.length === 0 && <p className="text-slate-500 text-sm">No shows on this date.</p>}
        </div>
      </div>
    </div>
  )
}
