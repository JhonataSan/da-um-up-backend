package br.com.daumup.backend.controller;

import br.com.daumup.backend.domain.dto.task.CreateTaskRequest;
import br.com.daumup.backend.domain.dto.task.TaskResponse;
import br.com.daumup.backend.security.AuthenticatedUser;
import br.com.daumup.backend.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    public ResponseEntity<TaskResponse> create(
        @Valid @RequestBody CreateTaskRequest request,
        Authentication authentication
    ) {
        UUID authUserId = AuthenticatedUser.assertOwner(authentication, request.userId());
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(taskService.create(new CreateTaskRequest(
                authUserId, request.title(), request.description(), request.scheduledDate(), request.scheduledTime()
            )));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TaskResponse>> listByUser(
        @PathVariable UUID userId,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
        Authentication authentication
    ) {
        UUID authUserId = AuthenticatedUser.assertOwner(authentication, userId);
        return ResponseEntity.ok(taskService.listByUserAndDate(authUserId, date));
    }

    @PatchMapping("/{taskId}/toggle")
    public ResponseEntity<TaskResponse> toggleComplete(@PathVariable UUID taskId) {
        return ResponseEntity.ok(taskService.toggleComplete(taskId));
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> delete(@PathVariable UUID taskId) {
        taskService.delete(taskId);
        return ResponseEntity.noContent().build();
    }
}
