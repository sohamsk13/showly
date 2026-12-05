import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api, City, Movie, Event } from '../api'
import Navbar from '../components/Navbar'
import CityPicker from '../components/CityPicker'
import Poster from '../components/Poster'

export default function HomePage() {
  const [cities, setCities] = useState<City[]>([])
  const [city, setCity] = useState<City | null>(null)
  const [pickerOpen, setPickerOpen] = useState(false)
  const [movies, setMovies] = useState<Movie[]>([])
  const [events, setEvents] = useState<Event[]>([])

  useEffect(() => {
    api.cities().then((cs) => {
      setCities(cs)
      const saved = localStorage.getItem('showly-city')
      const found = cs.find((c) => c.name === saved)
      if (found) setCity(found)
      else setPickerOpen(true)
    })
  }, [])

  useEffect(() => {
    if (!city) return
    localStorage.setItem('showly-city', city.name)
    api.movies(city.id).then(setMovies)
    api.events(city.id).then(setEvents)
  }, [city])

  return (
    <div className="min-h-screen">
      <Navbar cityName={city?.name} onCityClick={() => setPickerOpen(true)} />
      {pickerOpen && (
        <CityPicker cities={cities} onPick={(c) => { setCity(c); setPickerOpen(false) }} />
      )}

      <div className="max-w-6xl mx-auto px-4">
        <div className="mt-6 mb-8 rounded-2xl border border-line bg-gradient-to-br from-fuchsia-500/15 via-panel to-panel p-6 sm:p-10">
          <p className="text-fuchsia-300 text-xs font-semibold tracking-widest uppercase mb-2">Movies · Comedy · Music · Theatre</p>
          <h1 className="text-2xl sm:text-4xl font-extrabold leading-tight">
            Tonight deserves better than<br className="hidden sm:block" /> the group chat debate.
          </h1>
          <p className="text-slate-400 mt-3 text-sm sm:text-base max-w-xl">
            Book movie tickets with live seat maps, or grab passes to shows happening {city ? `in ${city.name}` : 'near you'}.
          </p>
        </div>

        <section className="mb-10">
          <div className="flex items-baseline justify-between mb-3">
            <h2 className="text-lg font-bold">Now showing</h2>
            <span className="text-xs text-slate-500">{movies.length} movies</span>
          </div>
          <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-6 gap-3">
            {movies.map((m) => (
              <Link key={m.id} to={`/movie/${m.id}`} className="group">
                <Poster title={m.title} theme={m.posterTheme} subtitle={`${m.language} · ${m.genre}`} />
                <div className="mt-1.5 flex items-center justify-between px-0.5">
                  <p className="text-xs font-medium truncate group-hover:text-fuchsia-300 transition">{m.title}</p>
                  {m.rating && <p className="text-[11px] text-amber-300 shrink-0">★ {m.rating}</p>}
                </div>
              </Link>
            ))}
          </div>
        </section>

        <section className="mb-14">
          <div className="flex items-baseline justify-between mb-3">
            <h2 className="text-lg font-bold">Live in {city?.name || 'your city'}</h2>
            <span className="text-xs text-slate-500">{events.length} events</span>
          </div>
          <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-5 gap-3">
            {events.map((e) => (
              <Link key={e.id} to={`/event/${e.id}`} className="group">
                <Poster title={e.title} theme={e.posterTheme} subtitle={e.category} />
                <div className="mt-1.5 px-0.5">
                  <p className="text-xs font-medium truncate group-hover:text-fuchsia-300 transition">{e.title}</p>
                  <p className="text-[11px] text-slate-500 truncate">{e.artist}</p>
                </div>
              </Link>
            ))}
          </div>
        </section>
      </div>
    </div>
  )
}
