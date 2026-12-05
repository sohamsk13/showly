export interface SeatCell {
  showSeatId: number
  seatNo: number
  category: string
  pricePaise: number
  status: 'AVAILABLE' | 'HELD' | 'BOOKED'
}

export interface SeatRow {
  row: string
  category: string
  pricePaise: number
  seats: SeatCell[]
}

export interface SeatSelection {
  ids: number[]
  totalPaise: number
  labels: string[]
}

export const MAX_SELECTABLE = 10

export function toggleSeat(rows: SeatRow[], current: number[], id: number): number[] {
  if (current.includes(id)) return current.filter((x) => x !== id)
  if (current.length >= MAX_SELECTABLE) return current
  const seat = rows.flatMap((r) => r.seats).find((s) => s.showSeatId === id)
  if (!seat || seat.status !== 'AVAILABLE') return current
  return [...current, id]
}

export function summariseSelection(rows: SeatRow[], ids: number[]): SeatSelection {
  const all = rows.flatMap((r) => r.seats.map((s) => ({ ...s, row: r.row })))
  const chosen = all.filter((s) => ids.includes(s.showSeatId))
  return {
    ids,
    totalPaise: chosen.reduce((sum, s) => sum + s.pricePaise, 0),
    labels: chosen
      .map((s) => s.row + s.seatNo)
      .sort((a, b) => a.localeCompare(b, undefined, { numeric: true })),
  }
}

/** Deterministic pseudo-QR matrix from a booking code (visual demo, not a real QR). */
export function qrMatrix(code: string, size = 21): boolean[][] {
  let h = 2166136261
  const next = (i: number) => {
    h ^= code.charCodeAt(i % code.length) + i * 31
    h = Math.imul(h, 16777619)
    h ^= h >>> 13
    return h >>> 0
  }
  const m: boolean[][] = []
  for (let r = 0; r < size; r++) {
    m.push([])
    for (let c = 0; c < size; c++) m[r].push(next(r * size + c) % 3 === 0)
  }
  // finder squares
  const finder = (r0: number, c0: number) => {
    for (let r = 0; r < 7; r++)
      for (let c = 0; c < 7; c++) {
        const edge = r === 0 || r === 6 || c === 0 || c === 6
        const core = r >= 2 && r <= 4 && c >= 2 && c <= 4
        m[r0 + r][c0 + c] = edge || core
      }
  }
  finder(0, 0)
  finder(0, size - 7)
  finder(size - 7, 0)
  return m
}
