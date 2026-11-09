import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'

function GameDetailPage() {
    const { appId } = useParams()
    const [result, setResult] = useState(null)

    useEffect(() => {
        const controller = new AbortController()

        async function loadGame() {
            try {
                const response = await fetch(`/api/steam/games/${appId}`, {
                    signal: controller.signal,
                })

                if (response.status === 404) {
                    throw new Error('저장된 게임이 없습니다.')
                }

                if (!response.ok) {
                    throw new Error('게임 정보를 불러오지 못했습니다.')
                }

                const game = await response.json()

                if (!controller.signal.aborted) {
                    setResult({ appId, game, error: '' })
                }
            } catch (exception) {
                if (!controller.signal.aborted) {
                    setResult({ appId, game: null, error: exception.message })
                }
            }
        }

        loadGame()

        return () => controller.abort()
    }, [appId])

    const current = result?.appId === appId ? result : null

    return (
        <main>
            <Link to="/">← 순위로 돌아가기</Link>

            {!current && <p role="status">게임 정보를 불러오는 중입니다...</p>}

            {current?.error && <p role="alert">{current.error}</p>}

            {current?.game && (
                <>
                    <h1>{current.game.name}</h1>
                    <dl>
                        <dt>게임 ID</dt>
                        <dd>{current.game.appId}</dd>

                        <dt>긍정 비율</dt>
                        <dd>{current.game.positiveRate.toFixed(2)}%</dd>

                        <dt>긍정 리뷰</dt>
                        <dd>{current.game.positiveReviews.toLocaleString('ko-KR')}</dd>

                        <dt>부정 리뷰</dt>
                        <dd>{current.game.negativeReviews.toLocaleString('ko-KR')}</dd>

                        <dt>전체 리뷰</dt>
                        <dd>{current.game.totalReviews.toLocaleString('ko-KR')}</dd>

                        <dt>수집 시각 (한국)</dt>
                        <dd>
                            {current.game.collectedAt
                                ? current.game.collectedAt.replace('T', ' ').slice(0, 19)
                                : '수집 시각 없음'}
                        </dd>
                    </dl>
                </>
            )}
        </main>
    )
}

export default GameDetailPage