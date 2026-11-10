package com.sungwoong.steamrank.steam.service;

import com.sungwoong.steamrank.steam.repository.SteamAppRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class SteamAppSearchService {

    private final SteamAppRepository steamAppRepository;

    public SteamAppSearchService(
            SteamAppRepository steamAppRepository
    ) {
        this.steamAppRepository = steamAppRepository;
    }

    public List<SearchResult> search(String keyword) {
        String normalizedKeyword = keyword == null
                ? ""
                : keyword.strip();

        if (normalizedKeyword.length() < 2
                || normalizedKeyword.length() > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "검색어는 2자 이상 100자 이하로 입력해주세요."
            );
        }

        return steamAppRepository
                .findTop20ByNameContainingIgnoreCaseOrderByNameAscAppIdAsc(
                        normalizedKeyword
                )
                .stream()
                .map(app -> new SearchResult(
                        app.getAppId(),
                        app.getName()
                ))
                .toList();
    }

    public record SearchResult(
            int appId,
            String name
    ) {}
}