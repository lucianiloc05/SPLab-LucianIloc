package org.sp.redapple.service;

import java.util.List;

/**
 * Service contract for populating and resetting demo RedApple orchard datasets.
 */
public interface FarmSeedService {

    record SeedResult(boolean seeded, String message, int farmsCreated, List<Long> farmIds) {}

    SeedResult seedDemoData(boolean force);

    void clearAllData();
}
