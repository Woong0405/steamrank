import { useEffect, useState } from 'react'
import { Link } from 'react-router'

function RankingPage() {
    const [games, setGames] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')

    useEffect(() => {
        const controller = new AbortController()

        async function loadRankings() {
            try {
                const response = await fetch('/api/steam/rankings', {
                    signal: controller.signal,
                })

                if (!response.ok) {
                    throw new Error('게임 순위를 불러오지 못했습니다.')
                }

                const data = await response.json()

                if (!Array.isArray(data)) {
                    throw new Error('서버 응답 형식이 올바르지 않습니다.')
                }

                if (!controller.signal.aborted) {
                    setGames(data)
                }
            } catch (exception) {
                if (!controller.signal.aborted) {
                    setError(exception.message)
                }
            } finally {
                if (!controller.signal.aborted) {
                    setLoading(false)
                }
            }
        }

        loadRankings()

        return () => controller.abort()
    }, [])

    return (
        <main>
            <h1>SteamRank</h1>
            <p>수집된 스팀 게임을 긍정 비율순으로 보여줍니다.</p>

            {loading && <p role="status">게임 순위를 불러오는 중입니다...</p>}

            {error && <p role="alert">{error}</p>}

            {!loading && !error && games.length === 0 && (
                <p>아직 수집된 게임이 없습니다.</p>
            )}

            {!loading && !error && games.length > 0 && (
                <table>
                    <thead>
                    <tr>
                        <th scope="col">순위</th>
                        <th scope="col">게임</th>
                        <th scope="col">긍정 비율</th>
                        <th scope="col">전체 리뷰</th>
                        <th scope="col">수집 시각 (한국)</th>
                    </tr>
                    </thead>
                    <tbody>
                    {games.map((game, index) => (
                        <tr key={game.appId}>
                            <td>{index + 1}</td>
                            <td>
                                <Link to={`/games/${game.appId}`}>
                                    {game.name}
                                </Link>
                            </td>
                            <td>{game.positiveRate.toFixed(2)}%</td>
                            <td>{game.totalReviews.toLocaleString('ko-KR')}</td>
                            <td>
                                {game.collectedAt
                                    ? game.collectedAt.replace('T', ' ').slice(0, 19)
                                    : '수집 시각 없음'}
                            </td>
                        </tr>
                    ))}
                    </tbody>
                </table>
            )}
        </main>
    )
}

export default RankingPage