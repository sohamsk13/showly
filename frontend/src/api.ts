export interface City { id: number; name: string }
export interface Movie {
  id: number; title: string; synopsis: string; language: string; genre: string
  durationMin: number; certificate: string; rating: number | null; posterTheme: string
}
export interface Event {
  id: number; title: string; category: string; artist: string; synopsis: string
  language: string; durationMin: number; posterTheme: string
}
export interface ShowInfo {
  showtimeId: number; startsAt: string; screenName: string | null
  availableSeats?: number; minPricePaise: number; venueName?: string; area?: string
  seatingType?: string; tiers?: TierInfo[]
}
export interface TierInfo { tierId: number; name: string; pricePaise: number; remaining: number }
export interface VenueShows { venueId: number; venueName: string; area: string; minPricePaise: number; shows: ShowInfo[] }
export interface DateShows { date: string; venues: VenueShows[] }
export interface MovieDetail { movie: Movie; dates: DateShows[] }
export interface EventDetail { event: Event; shows: ShowInfo[] }
export interface SeatMap {
  showtimeId: number; startsAt: string; title: string; venueName: string
  screenName: string | null; rows: import('./lib/seats').SeatRow[]
}
export interface HoldResponse { bookingId: number; code: string; amountPaise: number; expiresAt: string }
export interface BookingView {
  code: string; status: string; amountPaise: number; customerName: string; email: string
  createdAt: string; expiresAt: string; confirmedAt: string | null
  title: string; kind: 'MOVIE' | 'EVENT'; posterTheme: string; startsAt: string
  venueName: string; area: string; screenName: string | null
  seats: string[]; tiers: { name: string; qty: number; unitPricePaise: number }[]
  paymentProvider?: string; cardLast4?: string
}

async function req<T>(path: string, init?: RequestInit): Promise<T> {
  const res = await fetch(path, {
    headers: { 'Content-Type': 'application/json' },
    ...init,
  })
  if (!res.ok) {
    let message = `Request failed (${res.status})`
    try {
      const body = await res.json()
      if (body.error) message = body.error
    } catch { /* keep default */ }
    const err = new Error(message) as Error & { status?: number }
    err.status = res.status
    throw err
  }
  return res.json()
}

export const api = {
  cities: () => req<City[]>('/api/cities'),
  movies: (cityId: number) => req<Movie[]>(`/api/movies?cityId=${cityId}`),
  events: (cityId: number) => req<Event[]>(`/api/events?cityId=${cityId}`),
  movieDetail: (id: number, cityId?: number) =>
    req<MovieDetail>(`/api/movies/${id}${cityId ? `?cityId=${cityId}` : ''}`),
  eventDetail: (id: number) => req<EventDetail>(`/api/events/${id}`),
  seatMap: (showtimeId: number) => req<SeatMap>(`/api/shows/${showtimeId}/seats`),
  hold: (body: {
    showtimeId: number
    showSeatIds?: number[]
    tiers?: { tierId: number; qty: number }[]
    name: string
    email: string
    phone?: string
  }) => req<HoldResponse>('/api/holds', { method: 'POST', body: JSON.stringify(body) }),
  pay: (body: { bookingId: number; cardName: string; cardNumber: string; expiry: string; cvv: string }) =>
    req<{ status: string; bookingCode: string; cardLast4: string }>('/api/payments', {
      method: 'POST',
      body: JSON.stringify(body),
    }),
  booking: (code: string) => req<BookingView>(`/api/bookings/${code}`),
  bookingsByEmail: (email: string) => req<BookingView[]>(`/api/bookings?email=${encodeURIComponent(email)}`),
}
