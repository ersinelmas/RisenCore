package com.risencore.risencore_api.service;

import com.risencore.risencore_api.dto.WeeklyInsightsDTO;

public interface AnalyticsService {
    /**
     * Generates deterministic weekly productivity, habit, budget, and wellness insights for the
     * current user over the rolling 7-day window.
     */
    WeeklyInsightsDTO generateWeeklyReview();
}
