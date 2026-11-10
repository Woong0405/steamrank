import { useEffect, useState } from 'react'
import { Link } from 'react-router'

const PAGE_SIZE = 20
const REFRESH_DELAY_MS = 60000

function ReviewRankingPage({ page, onPageChange }) {
    const [state, setState] = useState({
        data: null,
        error: '',
    })

    useEffect(() => {
        const controller = new AbortController()
        let timerId

        async function loadRankings() {
            try {
                const params = new URLSearchParams({
                    page: String(page),
                    size: String(PAGE_SIZE),
                })

                const response = await fetch(
                    `/api/steam/rankings/paged?${params}`,
                    {
                        signal: controller.signal,
                        cache: 'no-store',
                    },
                )

                if (!response.ok) {
                    throw new Error('평가 순위를 불러오지 못했습니다.')
                }

                const data = await response.json()

                if (!Array.isArray(data.content)) {
                    throw new Error('서버 응답 형식이 올바르지 않습니다.')
                }

                if (!controller.signal.aborted) {
                    setState({ data, error: '' })
                }
            } catch (exception) {
                if (!controller.signal.aborted) {
                    setState(previous => ({
                        ...previous,
                        error: exception.message || '평가 순위를 불러오지 못했습니다.',
                    }))
                }
            } finally {
                if (!controller.signal.aborted) {
                    timerId = window.setTimeout(loadRankings, REFRESH_DELAY_MS)
                }
            }
        }

        loadRankings()

        return () => {
            controller.abort()
            window.clearTimeout(timerId)
        }
    }, [page])

    const { data, error } = state

    if (!data) {
        return error ? (
            <p role="alert">
                {error} 1분 후 자동으로 다시 시도합니다.
            </p>
        ) : (
            <p role="status">평가 순위를 불러오는 중입니다...</p>
        )
    }

    return (
        <section aria-label="평가 순위">
            {error && (
                <p role="alert">
                    최신 조회에 실패해 마지막 결과를 표시합니다.
                    1분 후 다시 시도합니다.
                </p>
            )}

            <div className="ranking-summary">
        <span>
          리뷰 통계가 저장된 {data.totalElements.toLocaleString('ko-KR')}개 기준
        </span>
                <span>긍정 비율순 · 페이지당 {PAGE_SIZE}개</span>
            </div>

            {data.content.length === 0 ? (
                <p>이 페이지에 표시할 게임이 없습니다.</p>
            ) : (
                <div className="table-scroll">
                    <table>
                        <caption className="visually-hidden">
                            긍정 비율순 평가 순위
                        </caption>

                        <thead>
                        <tr>
                            <th scope="col">순위</th>
                            <th scope="col">게임</th>
                            <th scope="col" className="numeric">긍정 비율</th>
                            <th scope="col" className="numeric">전체 리뷰</th>
                            <th scope="col">수집 시각 (한국)</th>
                        </tr>
                        </thead>

                        <tbody>
                        {data.content.map((game, index) => (
                            <tr key={game.appId}>
                                <td>{data.page * data.size + index + 1}</td>
                                <td className="game-name">
                                    <Link to={`/games/${game.appId}`}>
                                        {game.name}
                                    </Link>
                                </td>
                                <td className="numeric highlight">
                                    {game.positiveRate.toFixed(2)}%
                                </td>
                                <td className="numeric">
                                    {game.totalReviews.toLocaleString('ko-KR')}
                                </td>
                                <td>
                                    {game.collectedAt
                                        ? game.collectedAt.replace('T', ' ').slice(0, 19)
                                        : '수집 시각 없음'}
                                </td>
                            </tr>
                        ))}
                        </tbody>
                    </table>
                </div>
            )}

            <nav className="pagination" aria-label="평가 순위 페이지">
                <button
                    type="button"
                    disabled={page === 0}
                    onClick={() => onPageChange(page - 1)}
                >
                    이전
                </button>

                <span aria-live="polite">
          {data.totalPages === 0 ? 0 : data.page + 1}
                    {' / '}
                    {data.totalPages}페이지
        </span>

                <button
                    type="button"
                    disabled={data.last || data.totalPages === 0}
                    onClick={() => onPageChange(page + 1)}
                >
                    다음
                </button>
            </nav>

            <p className="ranking-note">
                1분마다 현재 페이지를 갱신합니다.
                수집이 진행되면서 전체 개수와 순위가 달라질 수 있습니다.
            </p>
        </section>
    )
}

function ReviewRankingTable() {
    const [page, setPage] = useState(0)

    return (
        <ReviewRankingPage
            key={page}
            page={page}
            onPageChange={setPage}
        />
    )
}

export default ReviewRankingTable