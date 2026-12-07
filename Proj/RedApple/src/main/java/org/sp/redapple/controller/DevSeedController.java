package org.sp.redapple.controller;

import lombok.RequiredArgsConstructor;
import org.sp.redapple.service.FarmSeedService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Utility REST controller for populating or clearing sample RedApple orchard data.
 */
@RestController
@RequestMapping("/api/dev")
@RequiredArgsConstructor
public class DevSeedController {

    private final FarmSeedService farmSeedService;

    @PostMapping("/seed")
    public ResponseEntity<FarmSeedService.SeedResult> seedDemoData(
        @RequestParam(defaultValue = "false") boolean force
    ) {
        return ResponseEntity.ok(farmSeedService.seedDemoData(force));
    }

    @DeleteMapping("/clear")
    public ResponseEntity<Void> clearAllData() {
        farmSeedService.clearAllData();
        return ResponseEntity.noContent().build();
    }
}
