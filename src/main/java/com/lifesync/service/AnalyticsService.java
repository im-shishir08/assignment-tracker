
package com.lifesync.service;

import java.sql.SQLException;

import com.lifesync.model.AnalyticsData;
import com.lifesync.repository.AnalyticsRepository;

public class AnalyticsService {

    private final AnalyticsRepository repository;

    public AnalyticsService() {
        repository = new AnalyticsRepository();
    }

    public AnalyticsData getAnalytics(String range)
            throws SQLException {

        if (range == null ||
                (!range.equals("Last 7 Days")
                && !range.equals("Last 30 Days")
                && !range.equals("All Time"))) {

            range = "Last 7 Days";
        }

        return repository.getAnalytics(range);
    }
}
