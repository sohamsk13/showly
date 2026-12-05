import { BrowserRouter, Routes, Route } from 'react-router-dom'
import HomePage from './pages/HomePage'
import MoviePage from './pages/MoviePage'
import EventPage from './pages/EventPage'
import SeatsPage from './pages/SeatsPage'
import CheckoutPage from './pages/CheckoutPage'
import ConfirmationPage from './pages/ConfirmationPage'
import BookingsPage from './pages/BookingsPage'

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<HomePage />} />
        <Route path="/movie/:id" element={<MoviePage />} />
        <Route path="/event/:id" element={<EventPage />} />
        <Route path="/show/:showtimeId/seats" element={<SeatsPage />} />
        <Route path="/checkout/:bookingId" element={<CheckoutPage />} />
        <Route path="/b/:code" element={<ConfirmationPage />} />
        <Route path="/bookings" element={<BookingsPage />} />
      </Routes>
    </BrowserRouter>
  )
}
