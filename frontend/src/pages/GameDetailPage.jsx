import { useEffect, useState } from 'react'
import { Link, useLocation, useParams } from 'react-router'

const dateFormat = new Intl.DateTimeFormat('ko-KR', {
    timeZone: 'Asia/Seoul',
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
    hourCycle: 'h23',
})

function formatPlayerTime(value) {
    if (!value) return '기준 시각 없음'

    const date = new Date(value)

    return Number.isNaN(date.getTime())
        ? '기준 시각 없음'
        : `${dateFormat.format(date)} KST`
}

function GameDetailPage() {
    const { appId } = useParams()
    const location = useLocation()

    const from = location.state?.from
    const returnTo = typeof from === 'string'
    && (from === '/' || from.startsWith('/?'))
        ? from
        : '/'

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
    const players = game?.players

    return (
        <main>
            <Link to={returnTo}>← 순위로 돌아가기</Link>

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

                    <section className="detail-section" aria-labelledby="players-heading">
                        <h2 id="players-heading">동시 접속자</h2>

                        {players?.status === 'AVAILABLE' ? (
                            <dl>
                                <dt>전 세계 Steam 접속자 순위</dt>
                                <dd>{players.rank.toLocaleString('ko-KR')}위</dd>

                                <dt>현재 접속자</dt>
                                <dd>
                                    {players.currentPlayers.toLocaleString('ko-KR')}명
                                </dd>

                                <dt>데이터 기준 시각 (한국)</dt>
                                <dd>{formatPlayerTime(players.updatedAt)}</dd>
                            </dl>
                        ) : players?.status === 'NOT_IN_TOP_100' ? (
                            <>
                                <p className="ranking-note">
                                    해당 데이터 기준 동시 접속자 상위 100개에 포함되지
                                    않아 접속자 수를 제공하지 않습니다.
                                    접속자가 0명이라는 뜻은 아닙니다.
                                </p>

                                <dl>
                                    <dt>데이터 기준 시각 (한국)</dt>
                                    <dd>{formatPlayerTime(players.updatedAt)}</dd>
                                </dl>
                            </>
                        ) : (
                            <p className="ranking-note">
                                현재 접속자 정보를 준비 중입니다.
                                잠시 후 페이지를 새로고침해주세요.
                            </p>
                        )}
                    </section>

                    <section className="detail-section" aria-labelledby="reviews-heading">
                        <h2 id="reviews-heading">리뷰 평가</h2>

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
                    </section>
                </>
            )}
        </main>
    )
}

export default GameDetailPage