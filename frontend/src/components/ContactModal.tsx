import { useState } from 'react'

export default function ContactModal({ onClose, onSubmit }: {
  onClose: () => void
  onSubmit: (name: string, email: string, phone: string) => void
}) {
  const [name, setName] = useState('')
  const [email, setEmail] = useState('')
  const [phone, setPhone] = useState('')
  const valid = name.trim().length > 1 && /.+@.+\..+/.test(email)
  return (
    <div className="fixed inset-0 z-30 bg-black/70 flex items-end sm:items-center justify-center">
      <div className="bg-panel rounded-t-2xl sm:rounded-2xl p-6 w-full max-w-md border border-line">
        <h2 className="text-lg font-bold mb-1">Almost there</h2>
        <p className="text-sm text-slate-400 mb-4">Your tickets are held under these details.</p>
        <div className="space-y-3">
          <input value={name} onChange={(e) => setName(e.target.value)} placeholder="Full name"
            className="w-full rounded-xl bg-ink border border-line px-4 py-2.5 text-sm outline-none focus:border-fuchsia-400" />
          <input value={email} onChange={(e) => setEmail(e.target.value)} placeholder="Email" type="email"
            className="w-full rounded-xl bg-ink border border-line px-4 py-2.5 text-sm outline-none focus:border-fuchsia-400" />
          <input value={phone} onChange={(e) => setPhone(e.target.value)} placeholder="Phone (optional)" type="tel"
            className="w-full rounded-xl bg-ink border border-line px-4 py-2.5 text-sm outline-none focus:border-fuchsia-400" />
        </div>
        <div className="flex gap-2 mt-5">
          <button onClick={onClose} className="flex-1 py-2.5 rounded-full border border-line text-sm">Back</button>
          <button disabled={!valid} onClick={() => onSubmit(name, email, phone)}
            className="flex-1 py-2.5 rounded-full bg-fuchsia-500 hover:bg-fuchsia-400 disabled:opacity-40 font-semibold text-sm transition">
            Continue to pay
          </button>
        </div>
      </div>
    </div>
  )
}
