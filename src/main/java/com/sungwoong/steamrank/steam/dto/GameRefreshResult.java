package com.sungwoong.steamrank.steam.dto;

import java.util.List;

public record GameRefreshResult(
        int totalCount,
        int successCount,
        int failureCount,
        List<Integer> failedAppIds
) {}