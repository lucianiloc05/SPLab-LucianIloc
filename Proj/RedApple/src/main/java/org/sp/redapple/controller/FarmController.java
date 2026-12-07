package org.sp.redapple.controller;

import lombok.RequiredArgsConstructor;
import org.sp.redapple.command.CommandContext;
import org.sp.redapple.command.CreateFarmCommand;
import org.sp.redapple.command.GetAllFarmsCommand;
import org.sp.redapple.command.SyncCommandExecutor;
import org.sp.redapple.model.AppleFarm;
import org.sp.redapple.visitor.FarmTreeNode;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller managing root {@link AppleFarm} resources.
 */
@RestController
@RequestMapping("/api/farms")
@RequiredArgsConstructor
public class FarmController {

    private final CommandContext commandContext;
    private final SyncCommandExecutor syncExecutor;

    @PostMapping
    public ResponseEntity<AppleFarm> createFarm(@RequestBody AppleFarm farm) {
        AppleFarm created = syncExecutor.execute(new CreateFarmCommand(commandContext, farm));
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<FarmTreeNode>> listFarms() {
        List<FarmTreeNode> farms = syncExecutor.execute(new GetAllFarmsCommand(commandContext));
        return ResponseEntity.ok(farms);
    }
}
