import { useEffect, useState } from 'react'
import { Link, useLocation, useSearchParams } from 'react-router'

function SearchForm({ initialKeyword, onSearch }) {
    const [keyword, setKeyword] = useState(initialKeyword)
    const [error, setError] = useState('')

    function handleSubmit(event) {
        event.preventDefault()

        const query = keyword.trim()

        if (query.length < 2 || query.length > 100) {
            setError('검색어는 2자 이상 100자 이하로 입력해주세요.')
            return
        }

        setError('')
        onSearch(query)
    }

    return (
        <form onSubmit={handleSubmit} role="search">
            <label htmlFor="game-search-input">게임 이름 검색</label>

            <div className="game-search-controls">
                <input
                    id="game-search-input"
                    type="search"
                    value={keyword}
                    onChange={event => setKeyword(event.target.value)}
                    placeholder="예: Portal, Stardew"
                    maxLength={100}
                    aria-describedby="game-search-help"
                />

                <button type="submit">검색</button>
            </div>

            <p id="game-search-help" className="game-search-help">
                저장된 게임·소프트웨어 이름을 검색합니다. 2자 이상 입력해주세요.
            </p>

            {error && <p role="alert">{error}</p>}
        </form>
    )
}

function SearchResults({ keyword }) {
    const location = useLocation()
    const [state, setState] = useState({
        games: null,
        error: '',
    })

    const validKeyword = keyword.length >= 2 && keyword.length <= 100

    useEffect(() => {
        if (!validKeyword) return

        const controller = new AbortController()

        async function searchGames() {
            try {
                const params = new URLSearchParams({ keyword })

                const response = await fetch(
                    `/api/steam/apps/search?${params}`,
                    { signal: controller.signal },
                )

                if (!response.ok) {
                    throw new Error('게임 검색에 실패했습니다. 잠시 후 다시 시도해주세요.')
                }

                const games = await response.json()

                if (!Array.isArray(games)) {
                    throw new Error('검색 응답 형식이 올바르지 않습니다.')
                }

                if (!controller.signal.aborted) {
                    setState({ games, error: '' })
                }
            } catch (exception) {
                if (!controller.signal.aborted) {
                    setState({
                        games: null,
                        error: exception.message || '게임 검색에 실패했습니다.',
                    })
                }
            }
        }

        searchGames()

        return () => controller.abort()
    }, [keyword, validKeyword])

    if (!validKeyword) {
        return (
            <p role="alert">
                검색어는 2자 이상 100자 이하로 입력해주세요.
            </p>
        )
    }

    if (state.error) {
        return <p role="alert">{state.error}</p>
    }

    if (state.games === null) {
        return <p role="status">검색 중입니다...</p>
    }

    return (
        <div className="game-search-results">
            <p role="status">
                ‘{keyword}’ 검색 결과 {state.games.length}개
                {state.games.length === 20 && ' · 최대 20개 표시'}
            </p>

            {state.games.length === 0 ? (
                <p>일치하는 게임이 없습니다. 다른 이름으로 검색해보세요.</p>
            ) : (
                <>
                    <ul>
                        {state.games.map(game => (
                            <li key={game.appId}>
                                <Link
                                    to={`/games/${game.appId}`}
                                    state={{ from: location.pathname + location.search }}
                                >
                                    {game.name}
                                </Link>

                                <span className="game-search-id">
                  ID: {game.appId}
                </span>
                            </li>
                        ))}
                    </ul>

                    <p className="game-search-help">
                        이름순으로 표시합니다. 게임명을 누르면 상세 정보를 볼 수 있습니다.
                    </p>
                </>
            )}
        </div>
    )
}

function GameSearch() {
    const [searchParams, setSearchParams] = useSearchParams()
    const keyword = (searchParams.get('q') ?? '').trim()

    function handleSearch(query) {
        setSearchParams(previous => {
            const next = new URLSearchParams(previous)
            next.set('q', query)
            return next
        })
    }

    return (
        <section className="game-search" aria-label="게임 검색">
            <SearchForm
                key={`form-${keyword}`}
                initialKeyword={keyword}
                onSearch={handleSearch}
            />

            {keyword && (
                <SearchResults
                    key={`results-${keyword}`}
                    keyword={keyword}
                />
            )}
        </section>
    )
}

export default GameSearch