import { useEffect, useRef, useState } from 'react'

function GameSearch() {
    const [keyword, setKeyword] = useState('')
    const [state, setState] = useState({
        loading: false,
        searchedKeyword: '',
        games: null,
        error: '',
    })

    const requestRef = useRef(null)

    useEffect(() => {
        return () => requestRef.current?.abort()
    }, [])

    async function handleSubmit(event) {
        event.preventDefault()

        requestRef.current?.abort()

        const query = keyword.trim()

        if (query.length < 2 || query.length > 100) {
            setState({
                loading: false,
                searchedKeyword: '',
                games: null,
                error: '검색어는 2자 이상 100자 이하로 입력해주세요.',
            })
            return
        }

        const controller = new AbortController()
        requestRef.current = controller

        setState({
            loading: true,
            searchedKeyword: query,
            games: null,
            error: '',
        })

        try {
            const params = new URLSearchParams({ keyword: query })

            const response = await fetch(`/api/steam/apps/search?${params}`, {
                signal: controller.signal,
            })

            if (!response.ok) {
                throw new Error('게임 검색에 실패했습니다. 잠시 후 다시 시도해주세요.')
            }

            const games = await response.json()

            if (!Array.isArray(games)) {
                throw new Error('검색 응답 형식이 올바르지 않습니다.')
            }

            if (!controller.signal.aborted) {
                setState({
                    loading: false,
                    searchedKeyword: query,
                    games,
                    error: '',
                })
            }
        } catch (exception) {
            if (!controller.signal.aborted) {
                setState({
                    loading: false,
                    searchedKeyword: query,
                    games: null,
                    error: exception.message || '게임 검색에 실패했습니다.',
                })
            }
        }
    }

    return (
        <section className="game-search" aria-label="게임 검색">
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
            </form>

            {state.loading && (
                <p role="status">검색 중입니다...</p>
            )}

            {state.error && (
                <p role="alert">{state.error}</p>
            )}

            {state.games !== null && (
                <div className="game-search-results">
                    <p role="status">
                        ‘{state.searchedKeyword}’ 검색 결과 {state.games.length}개
                        {state.games.length === 20 && ' · 최대 20개 표시'}
                    </p>

                    {state.games.length === 0 ? (
                        <p>일치하는 게임이 없습니다. 다른 이름으로 검색해보세요.</p>
                    ) : (
                        <>
                            <ul>
                                {state.games.map(game => (
                                    <li key={game.appId}>
                                        <a
                                            href={`https://store.steampowered.com/app/${game.appId}/`}
                                            target="_blank"
                                            rel="noopener noreferrer"
                                        >
                                            {game.name}
                                            <span className="visually-hidden">
                        {' '}스팀 상점, 새 탭에서 열기
                      </span>
                                        </a>
                                        <span className="game-search-id">
                      ID: {game.appId}
                    </span>
                                    </li>
                                ))}
                            </ul>

                            <p className="game-search-help">
                                이름순으로 표시합니다. 게임명을 누르면 스팀 상점이 새 탭으로 열립니다.
                            </p>
                        </>
                    )}
                </div>
            )}
        </section>
    )
}

export default GameSearch