package com.grioteproject.platform.account.application;

import com.grioteproject.platform.shared.stats.TrendPeriod;

import java.time.Instant;
import java.util.Map;

/** The figures the dashboards read about accounts, each computed by one SQL query. */
public interface AccountStatistics {

    long totalAccounts();

    long verifiedAccounts();

    /** Accounts per role name, the biggest first. */
    Map<String, Long> accountsByRole();

    /** New accounts per period label ("2026-03-04", "2026-10", …), oldest first; periods without one are absent. */
    Map<String, Long> registrationsSince(TrendPeriod period, Instant since);
}
