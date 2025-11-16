package com.example.aitaskassistant.controller;

import com.example.aitaskassistant.model.Task;
import com.example.aitaskassistant.service.AiService;
import com.example.aitaskassistant.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*")
public class AiController {

    @Autowired
    private AiService aiService;

    @Autowired
    private TaskService taskService;

    /**
     * Get AI-powered task suggestions
     */
    @GetMapping("/suggestions")
    public ResponseEntity<Map<String, Object>> getTaskSuggestions() {
        try {
            // Get all pending tasks
            List<Task> tasks = taskService.getTasksByStatus(Task.Status.PENDING);

            // Extract task titles
            List<String> taskTitles = tasks.stream()
                    .map(Task::getTitle)
                    .collect(Collectors.toList());

            if (taskTitles.isEmpty()) {
                taskTitles.add("No pending tasks");
            }

            // Get AI suggestions
            List<String> suggestions = aiService.generateTaskSuggestions(taskTitles);

            Map<String, Object> response = new HashMap<>();
            response.put("suggestions", suggestions);
            response.put("success", true);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }

    /**
     * Break down a task into steps
     */
    @PostMapping("/breakdown")
    public ResponseEntity<Map<String, Object>> breakDownTask(@RequestBody Map<String, String> request) {
        try {
            String title = request.get("title");
            String description = request.get("description");

            List<String> steps = aiService.breakDownTask(title, description);

            Map<String, Object> response = new HashMap<>();
            response.put("steps", steps);
            response.put("success", true);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }

    /**
     * Re-categorize a specific task
     */
    @PostMapping("/categorize/{id}")
    public ResponseEntity<Task> recategorizeTask(@PathVariable Long id) {
        try {
            Task task = taskService.getTaskById(id)
                    .orElseThrow(() -> new RuntimeException("Task not found"));

            String newCategory = aiService.categorizeTask(task.getTitle(), task.getDescription());
            task.setCategory(newCategory);

            Task updatedTask = taskService.updateTask(id, task);

            return ResponseEntity.ok(updatedTask);

        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }
}