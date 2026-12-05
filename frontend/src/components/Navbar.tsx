import { Link } from 'react-router-dom'

export default function Navbar({ cityName, onCityClick }: { cityName?: string; onCityClick?: () => void }) {
  return (
    <header className="sticky top-0 z-20 bg-ink/90 backdrop-blur border-b border-line">
      <div className="max-w-6xl mx-auto px-4 h-14 flex items-center justify-between">
        <Link to="/" className="text-xl font-extrabold tracking-tight">
          show<span className="text-fuchsia-400">ly</span>
        </Link>
        <div className="flex items-center gap-3 text-sm">
          {cityName && (
            <button onClick={onCityClick} className="px-3 py-1.5 rounded-full border border-line hover:border-fuchsia-400 transition">
              {cityName}
            </button>
          )}
          <Link to="/bookings" className="px-3 py-1.5 rounded-full border border-line hover:border-fuchsia-400 transition">
            My bookings
          </Link>
        </div>
      </div>
    </header>
  )
}
