import { useEffect, useState } from 'react'
import { Link, useLocation, useSearchParams } from 'react-router'
import GameSearch from '../components/GameSearch.jsx'
import ReviewRankingTable from '../components/ReviewRankingTable.jsx'

const REFRESH_DELAY_MS = 60000

const numberFormat = new Intl.NumberFormat('ko-KR')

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

function formatUpdatedAt(value) {
    if (!value) return '갱신 시각 없음'

    const date = new Date(value)

    return Number.isNaN(date.getTime())
        ? '갱신 시각 없음'
        : `${dateFormat.format(date)} KST`
}

function RankingResults({ mode }) {
    const location = useLocation()
    const [state, setState] = useState({
        result: null,
        error: '',
    })

    const isPlayers = mode === 'players'

    useEffect(() => {
        const controller = new AbortController()
        let timerId

        async function loadRankings() {
            try {
                const url = mode === 'players'
                    ? '/api/steam/player-rankings'
                    : '/api/steam/rankings'

                const response = await fetch(url, {
                    signal: controller.signal,
                    cache: 'no-store',
                })

                if (!response.ok) {
                    throw new Error('순위를 불러오지 못했습니다.')
                }

                const data = await response.json()
                const games = mode === 'players' ? data?.ranks : data

                if (!Array.isArray(games)) {
                    throw new Error('서버 응답 형식이 올바르지 않습니다.')
                }

                if (!controller.signal.aborted) {
                    setState({
                        result: {
                            games,
                            updatedAt: mode === 'players' ? data.updatedAt : null,
                        },
                        error: '',
                    })
                }
            } catch (exception) {
                if (!controller.signal.aborted) {
                    setState(previous => ({
                        ...previous,
                        error: exception.message || '순위를 불러오지 못했습니다.',
                    }))
                }
            } finally {
                if (!controller.signal.aborted) {
                    timerId = window.setTimeout(
                        loadRankings,
                        REFRESH_DELAY_MS,
                    )
                }
            }
        }

        loadRankings()

        return () => {
            controller.abort()
            window.clearTimeout(timerId)
        }
    }, [mode])

    const { result, error } = state

    if (!result) {
        return error ? (
            <p role="alert">
                {error} 1분 후 자동으로 다시 시도합니다.
            </p>
        ) : (
            <p role="status">순위를 불러오는 중입니다...</p>
        )
    }

    return (
        <section aria-label={isPlayers ? '동시 접속자 순위' : '평가 순위'}>
            {error && (
                <p role="alert">
                    최신 순위를 받아오지 못해 마지막 조회 결과를 표시합니다.
                    1분 후 자동으로 다시 시도합니다.
                </p>
            )}

            <div className="ranking-summary">
        <span>
          {isPlayers
              ? `전 세계 Steam 기준 · 상위 ${result.games.length}개`
              : `리뷰 통계가 저장된 ${result.games.length}개 게임 기준`}
        </span>

                {isPlayers && (
                    <span>
            데이터 기준: {formatUpdatedAt(result.updatedAt)}
          </span>
                )}
            </div>

            {result.games.length === 0 ? (
                <p>표시할 순위가 없습니다.</p>
            ) : (
                <div className="table-scroll">
                    <table>
                        <caption className="visually-hidden">
                            {isPlayers
                                ? '현재 동시 접속자 수 내림차순'
                                : '저장된 게임의 긍정 비율 내림차순'}
                        </caption>

                        <thead>
                        <tr>
                            <th scope="col">순위</th>
                            <th scope="col">게임</th>

                            {isPlayers ? (
                                <th scope="col" className="numeric">
                                    현재 접속자
                                </th>
                            ) : (
                                <>
                                    <th scope="col" className="numeric">긍정 비율</th>
                                    <th scope="col" className="numeric">전체 리뷰</th>
                                    <th scope="col">수집 시각 (한국)</th>
                                </>
                            )}
                        </tr>
                        </thead>

                        <tbody>
                        {result.games.map((game, index) => (
                            <tr key={game.appId}>
                                <td>{isPlayers ? game.rank : index + 1}</td>
                                <td className="game-name">
                                    <Link
                                        to={`/games/${game.appId}`}
                                        state={{ from: location.pathname + location.search }}
                                    >
                                        {game.name}
                                    </Link>
                                </td>

                                {isPlayers ? (
                                    <td className="numeric highlight">
                                        {numberFormat.format(game.currentPlayers)}명
                                    </td>
                                ) : (
                                    <>
                                        <td className="numeric highlight">
                                            {game.positiveRate.toFixed(2)}%
                                        </td>
                                        <td className="numeric">
                                            {numberFormat.format(game.totalReviews)}
                                        </td>
                                        <td>
                                            {game.collectedAt
                                                ? game.collectedAt.replace('T', ' ').slice(0, 19)
                                                : '수집 시각 없음'}
                                        </td>
                                    </>
                                )}
                            </tr>
                        ))}
                        </tbody>
                    </table>
                </div>
            )}

            <p className="ranking-note">
                화면을 열어두면 1분마다 최신 결과를 확인합니다.
                {isPlayers && (
                    <>
                        {' '}접속자 데이터는 서버에서 수집 완료 후 5분 간격으로 갱신합니다.
                        소프트웨어도 포함되며, 게임명을 누르면 상세 정보를 볼 수 있습니다.
                    </>
                )}
            </p>
        </section>
    )
}

function RankingPage() {
    const [searchParams, setSearchParams] = useSearchParams()

    const mode = searchParams.get('tab') === 'reviews'
        ? 'reviews'
        : 'players'

    function changeMode(nextMode) {
        setSearchParams(previous => {
            const next = new URLSearchParams(previous)
            next.set('tab', nextMode)
            return next
        })
    }

    return (
        <main>
            <h1>SteamRank</h1>
            <p>지금 많이 플레이하는 게임과 평가 좋은 게임을 찾아보세요.</p>

            <GameSearch />

            <nav className="ranking-tabs" aria-label="순위 기준">
                <button
                    type="button"
                    aria-pressed={mode === 'players'}
                    onClick={() => changeMode('players')}
                >
                    동시 접속자
                </button>

                <button
                    type="button"
                    aria-pressed={mode === 'reviews'}
                    onClick={() => changeMode('reviews')}
                >
                    평가
                </button>
            </nav>

            {mode === 'players' ? (
                <RankingResults key="players" mode="players" />
            ) : (
                <ReviewRankingTable />
            )}
        </main>
    )
}

export default RankingPage