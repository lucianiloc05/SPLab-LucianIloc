package org.sp.redapple.controller;

import lombok.RequiredArgsConstructor;
import org.sp.redapple.command.AddElementCommand;
import org.sp.redapple.command.AsyncCommandExecutor;
import org.sp.redapple.command.AsyncJobStatus;
import org.sp.redapple.command.CommandContext;
import org.sp.redapple.command.DeleteElementCommand;
import org.sp.redapple.command.GetSummaryCommand;
import org.sp.redapple.command.SyncCommandExecutor;
import org.sp.redapple.command.UpdateElementCommand;
import org.sp.redapple.command.ViewElementCommand;
import org.sp.redapple.model.BaseFarmElement;
import org.sp.redapple.strategy.FormattedSummary;
import org.sp.redapple.visitor.FarmTreeNode;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for polymorphic composite tree operations ({@code <add>},
 * {@code <view>}, {@code <summary>}, async export jobs, and deletion).
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ElementController {

    private final CommandContext commandContext;
    private final SyncCommandExecutor syncExecutor;
    private final AsyncCommandExecutor asyncExecutor;

    @PostMapping("/elements/{parentId}/children")
    public ResponseEntity<BaseFarmElement> addChild(
        @PathVariable Long parentId,
        @RequestBody BaseFarmElement child
    ) {
        BaseFarmElement created = syncExecutor.execute(new AddElementCommand(commandContext, parentId, child));
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/elements/{id}")
    public ResponseEntity<FarmTreeNode> viewElement(@PathVariable Long id) {
        FarmTreeNode view = syncExecutor.execute(new ViewElementCommand(commandContext, id));
        return ResponseEntity.ok(view);
    }

    @PutMapping("/elements/{id}")
    public ResponseEntity<FarmTreeNode> updateElement(
        @PathVariable Long id,
        @RequestBody BaseFarmElement updates
    ) {
        FarmTreeNode updated = syncExecutor.execute(new UpdateElementCommand(commandContext, id, updates));
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/elements/{id}/summary")
    public ResponseEntity<String> getSummary(
        @PathVariable Long id,
        @RequestParam(defaultValue = "json") String format
    ) {
        FormattedSummary summary = syncExecutor.execute(new GetSummaryCommand(commandContext, id, format));
        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(summary.mediaType()))
            .body(summary.body());
    }

    @PostMapping("/elements/{id}/summary/async")
    public ResponseEntity<AsyncJobStatus> exportSummaryAsync(
        @PathVariable Long id,
        @RequestParam(defaultValue = "csv") String format
    ) {
        AsyncJobStatus job = asyncExecutor.submit(new GetSummaryCommand(commandContext, id, format));
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(job);
    }

    @GetMapping("/jobs/{jobId}")
    public ResponseEntity<AsyncJobStatus> getJobStatus(@PathVariable String jobId) {
        return ResponseEntity.ok(asyncExecutor.getStatus(jobId));
    }

    @DeleteMapping("/elements/{id}")
    public ResponseEntity<Void> deleteElement(@PathVariable Long id) {
        syncExecutor.execute(new DeleteElementCommand(commandContext, id));
        return ResponseEntity.noContent().build();
    }
}
