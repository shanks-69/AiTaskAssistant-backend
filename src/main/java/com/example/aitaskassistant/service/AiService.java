package com.example.aitaskassistant.service;

import com.theokanning.openai.completion.chat.ChatCompletionRequest;
import com.theokanning.openai.completion.chat.ChatCompletionResult;
import com.theokanning.openai.completion.chat.ChatMessage;
import com.theokanning.openai.service.OpenAiService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Service
public class AiService {

    private final OpenAiService openAiService;

    public AiService(@Value("${openai.api.key}") String apiKey) {
        this.openAiService = new OpenAiService(apiKey, Duration.ofSeconds(60));
    }

    /**
     * Categorize a task based on its title and description
     */
    public String categorizeTask(String title, String description) {
        String prompt = String.format(
                "Categorize this task into ONE of these categories: Work, Personal, Study, Health, Shopping, Finance, Other.\n\n" +
                        "Task: %s\n" +
                        "Description: %s\n\n" +
                        "Respond with ONLY the category name, nothing else.",
                title,
                description != null ? description : "No description"
        );

        return callOpenAI(prompt).trim();
    }

    /**
     * Generate smart task suggestions based on existing tasks
     */
    public List<String> generateTaskSuggestions(List<String> existingTasks) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Based on these tasks:\n");

        for (String task : existingTasks) {
            prompt.append("- ").append(task).append("\n");
        }

        prompt.append("\nSuggest 3 important tasks I should do today. ");
        prompt.append("Format: One task per line, numbered 1-3. Be specific and actionable.");

        String response = callOpenAI(prompt.toString());

        // Parse response into list
        List<String> suggestions = new ArrayList<>();
        String[] lines = response.split("\n");
        for (String line : lines) {
            line = line.trim();
            if (!line.isEmpty()) {
                // Remove numbering like "1.", "2.", etc.
                line = line.replaceFirst("^\\d+\\.\\s*", "");
                suggestions.add(line);
            }
        }

        return suggestions;
    }

    /**
     * Break down a complex task into smaller steps
     */
    public List<String> breakDownTask(String taskTitle, String description) {
        String prompt = String.format(
                "Break down this task into 3-5 smaller, actionable steps:\n\n" +
                        "Task: %s\n" +
                        "Description: %s\n\n" +
                        "Format: One step per line, numbered. Be specific and practical.",
                taskTitle,
                description != null ? description : "No description"
        );

        String response = callOpenAI(prompt.toString());

        // Parse response into list
        List<String> steps = new ArrayList<>();
        String[] lines = response.split("\n");
        for (String line : lines) {
            line = line.trim();
            if (!line.isEmpty()) {
                line = line.replaceFirst("^\\d+\\.\\s*", "");
                steps.add(line);
            }
        }

        return steps;
    }

    /**
     * Helper method to call OpenAI API
     */
    private String callOpenAI(String prompt) {
        try {
            List<ChatMessage> messages = new ArrayList<>();
            messages.add(new ChatMessage("system", "You are a helpful task management assistant."));
            messages.add(new ChatMessage("user", prompt));

            ChatCompletionRequest request = ChatCompletionRequest.builder()
                    .model("gpt-3.5-turbo")
                    .messages(messages)
                    .maxTokens(200)
                    .temperature(0.7)
                    .build();

            ChatCompletionResult result = openAiService.createChatCompletion(request);

            return result.getChoices().get(0).getMessage().getContent();

        } catch (Exception e) {
            System.err.println("Error calling OpenAI: " + e.getMessage());
            return "Error: Unable to get AI response";
        }
    }
}