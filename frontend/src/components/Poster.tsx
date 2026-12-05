import { posterStyle, accentColor } from '../theme'

export default function Poster({ title, theme, subtitle, tall }: {
  title: string; theme: string; subtitle?: string; tall?: boolean
}) {
  return (
    <div
      className={`relative overflow-hidden rounded-xl ${tall ? 'aspect-[2/3]' : 'aspect-[2/3]'} w-full flex flex-col justify-end p-3`}
      style={posterStyle(theme)}
    >
      <div className="absolute inset-0 opacity-20" style={{
        backgroundImage: 'radial-gradient(circle at 80% 15%, white 0%, transparent 45%)',
      }} />
      <div className="absolute top-3 left-3 w-8 h-1 rounded-full" style={{ background: accentColor(theme) }} />
      <div className="relative">
        <p className="font-bold leading-tight text-sm sm:text-base drop-shadow">{title}</p>
        {subtitle && <p className="text-[11px] text-slate-300 mt-0.5">{subtitle}</p>}
      </div>
    </div>
  )
}
