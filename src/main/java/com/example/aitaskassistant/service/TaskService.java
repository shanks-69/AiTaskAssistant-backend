package com.example.aitaskassistant.service;

import com.example.aitaskassistant.model.Task;
import com.example.aitaskassistant.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class TaskService {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private AiService aiService;

    // Create with AI auto-categorization
    public Task createTask(Task task) {
        // Use AI to categorize if category is not provided
        if (task.getCategory() == null || task.getCategory().isEmpty()) {
            try {
                String category = aiService.categorizeTask(task.getTitle(), task.getDescription());
                task.setCategory(category);
            } catch (Exception e) {
                System.err.println("AI categorization failed: " + e.getMessage());
                task.setCategory("Other");
            }
        }
        return taskRepository.save(task);
    }

    // Read all
    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    // Read by ID
    public Optional<Task> getTaskById(Long id) {
        return taskRepository.findById(id);
    }

    // Update
    public Task updateTask(Long id, Task taskDetails) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found with id: " + id));

        task.setTitle(taskDetails.getTitle());
        task.setDescription(taskDetails.getDescription());
        task.setDueDate(taskDetails.getDueDate());
        task.setPriority(taskDetails.getPriority());
        task.setCategory(taskDetails.getCategory());
        task.setStatus(taskDetails.getStatus());

        return taskRepository.save(task);
    }

    // Delete
    public void deleteTask(Long id) {
        taskRepository.deleteById(id);
    }

    // Mark as completed
    public Task markAsCompleted(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found with id: " + id));
        task.setStatus(Task.Status.COMPLETED);
        return taskRepository.save(task);
    }

    // THIS METHOD - Make sure it exists!
    public List<Task> getTasksByStatus(Task.Status status) {
        return taskRepository.findByStatus(status);
    }
}