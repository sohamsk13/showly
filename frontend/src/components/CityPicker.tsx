import { City } from '../api'

export default function CityPicker({ cities, onPick }: { cities: City[]; onPick: (c: City) => void }) {
  return (
    <div className="fixed inset-0 z-30 bg-black/70 flex items-center justify-center p-4">
      <div className="bg-panel rounded-2xl p-6 w-full max-w-sm border border-line">
        <h2 className="text-lg font-bold mb-1">Pick your city</h2>
        <p className="text-sm text-slate-400 mb-4">Movies and events near you</p>
        <div className="grid grid-cols-1 gap-2">
          {cities.map((c) => (
            <button
              key={c.id}
              onClick={() => onPick(c)}
              className="text-left px-4 py-3 rounded-xl bg-ink border border-line hover:border-fuchsia-400 hover:bg-fuchsia-400/5 transition font-medium"
            >
              {c.name}
            </button>
          ))}
        </div>
      </div>
    </div>
  )
}
