import { BrowserRouter, Route, Routes } from 'react-router'
import RankingPage from './pages/RankingPage.jsx'
import GameDetailPage from './pages/GameDetailPage.jsx'
import './App.css'

function App() {
  return (
      <BrowserRouter>
        <Routes>
          <Route path="/" element={<RankingPage />} />
          <Route path="/games/:appId" element={<GameDetailPage />} />
        </Routes>
      </BrowserRouter>
  )
}

export default App