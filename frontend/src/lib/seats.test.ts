import { describe, it, expect } from 'vitest'
import { toggleSeat, summariseSelection, qrMatrix, MAX_SELECTABLE, SeatRow } from './seats'

const rows: SeatRow[] = [
  {
    row: 'A',
    category: 'Classic',
    pricePaise: 18000,
    seats: [
      { showSeatId: 1, seatNo: 1, category: 'Classic', pricePaise: 18000, status: 'AVAILABLE' },
      { showSeatId: 2, seatNo: 2, category: 'Classic', pricePaise: 18000, status: 'BOOKED' },
    ],
  },
  {
    row: 'H',
    category: 'Recliner',
    pricePaise: 42000,
    seats: [{ showSeatId: 9, seatNo: 1, category: 'Recliner', pricePaise: 42000, status: 'AVAILABLE' }],
  },
]

describe('toggleSeat', () => {
  it('selects and deselects available seats', () => {
    expect(toggleSeat(rows, [], 1)).toEqual([1])
    expect(toggleSeat(rows, [1], 1)).toEqual([])
  })
  it('refuses booked seats', () => {
    expect(toggleSeat(rows, [], 2)).toEqual([])
  })
  it('caps selection at the maximum', () => {
    const full = Array.from({ length: MAX_SELECTABLE }, (_, i) => 100 + i)
    expect(toggleSeat(rows, full, 1)).toEqual(full)
  })
})

describe('summariseSelection', () => {
  it('totals mixed categories and sorts labels', () => {
    const s = summariseSelection(rows, [9, 1])
    expect(s.totalPaise).toBe(42000 + 18000)
    expect(s.labels).toEqual(['A1', 'H1'])
  })
  it('handles empty selection', () => {
    expect(summariseSelection(rows, []).totalPaise).toBe(0)
  })
})

describe('qrMatrix', () => {
  it('is deterministic and square', () => {
    const a = qrMatrix('SHWABC123')
    const b = qrMatrix('SHWABC123')
    expect(a).toEqual(b)
    expect(a.length).toBe(21)
    expect(a[0].length).toBe(21)
  })
})
