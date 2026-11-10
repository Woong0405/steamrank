import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'

function GameDetailPage() {
    const { appId } = useParams()
    const [result, setResult] = useState(null)

    useEffect(() => {
        const controller = new AbortController()

        async function loadGame() {
            try {
                const response = await fetch(
                    `/api/steam/apps/${encodeURIComponent(appId)}`,
                    { signal: controller.signal },
                )

                if (response.status === 404) {
                    throw new Error('게임을 찾을 수 없습니다.')
                }

                if (response.status === 400) {
                    throw new Error('게임 ID가 올바르지 않습니다.')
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
                    setResult({
                        appId,
                        game: null,
                        error: exception.message || '게임 정보를 불러오지 못했습니다.',
                    })
                }
            }
        }

        loadGame()

        return () => controller.abort()
    }, [appId])

    const current = result?.appId === appId ? result : null
    const game = current?.game
    const reviews = game?.reviews

    return (
        <main>
            <Link to="/">← 순위로 돌아가기</Link>

            {!current && (
                <p role="status">게임 정보를 불러오는 중입니다...</p>
            )}

            {current?.error && (
                <p role="alert">{current.error}</p>
            )}

            {game && (
                <>
                    <h1>{game.name}</h1>

                    <p>
                        <a
                            href={game.storeUrl}
                            target="_blank"
                            rel="noopener noreferrer"
                        >
                            스팀 상점에서 보기 (새 탭)
                        </a>
                    </p>

                    <dl>
                        <dt>게임 ID</dt>
                        <dd>{game.appId}</dd>
                    </dl>

                    {reviews ? (
                        <dl>
                            <dt>긍정 비율</dt>
                            <dd>{reviews.positiveRate.toFixed(2)}%</dd>

                            <dt>긍정 리뷰</dt>
                            <dd>
                                {reviews.positiveReviews.toLocaleString('ko-KR')}
                            </dd>

                            <dt>부정 리뷰</dt>
                            <dd>
                                {reviews.negativeReviews.toLocaleString('ko-KR')}
                            </dd>

                            <dt>전체 리뷰</dt>
                            <dd>
                                {reviews.totalReviews.toLocaleString('ko-KR')}
                            </dd>

                            <dt>수집 시각 (한국)</dt>
                            <dd>
                                {reviews.collectedAt
                                    ? reviews.collectedAt.replace('T', ' ').slice(0, 19)
                                    : '수집 시각 없음'}
                            </dd>
                        </dl>
                    ) : (
                        <p className="ranking-note">
                            아직 리뷰 통계를 수집하지 않은 게임입니다.
                            스팀 상점에서 자세한 정보를 확인할 수 있습니다.
                        </p>
                    )}
                </>
            )}
        </main>
    )
}

export default GameDetailPage