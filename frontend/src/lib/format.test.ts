import { describe, it, expect } from 'vitest'
import { formatRupees, formatCountdown, durationText } from './format'

describe('formatRupees', () => {
  it('formats paise as Indian rupees', () => {
    expect(formatRupees(18000)).toBe('₹180')
    expect(formatRupees(149900)).toBe('₹1,499')
    expect(formatRupees(26050)).toBe('₹260.5')
  })
})

describe('formatCountdown', () => {
  it('formats remaining milliseconds as m:ss', () => {
    expect(formatCountdown(600000)).toBe('10:00')
    expect(formatCountdown(61000)).toBe('1:01')
    expect(formatCountdown(-5000)).toBe('0:00')
  })
})

describe('durationText', () => {
  it('renders hours and minutes', () => {
    expect(durationText(142)).toBe('2h 22m')
    expect(durationText(90)).toBe('1h 30m')
    expect(durationText(45)).toBe('45m')
    expect(durationText(null)).toBe('')
  })
})
