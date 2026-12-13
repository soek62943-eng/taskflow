package com.example.taskflow;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Controller
public class TaskController {

    private final List<Task> tasks = new ArrayList<>();
    private final AtomicLong counter = new AtomicLong();

    @GetMapping("/")
    public String index(@RequestParam(defaultValue = "all") String filter, Model model) {
        long totalCount = tasks.size();
        long completedCount = tasks.stream().filter(Task::isCompleted).count();
        long pendingCount = totalCount - completedCount;

        List<Task> filteredTasks;
        if ("completed".equalsIgnoreCase(filter)) {
            filteredTasks = tasks.stream().filter(Task::isCompleted).collect(Collectors.toList());
        } else if ("pending".equalsIgnoreCase(filter)) {
            filteredTasks = tasks.stream().filter(t -> !t.isCompleted()).collect(Collectors.toList());
        } else {
            filteredTasks = tasks;
        }

        model.addAttribute("tasks", filteredTasks);
        model.addAttribute("currentFilter", filter);
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("completedCount", completedCount);
        model.addAttribute("pendingCount", pendingCount);
        return "index";
    }

    @PostMapping("/add")
    public String addTask(
            @RequestParam String title,
            @RequestParam(defaultValue = "") String description,
            @RequestParam(defaultValue = "General") String category,
            @RequestParam(defaultValue = "Medium") String priority,
            @RequestParam(defaultValue = "") String dueDate) {
        if (!title.trim().isEmpty()) {
            tasks.add(new Task(
                    counter.incrementAndGet(),
                    title.trim(),
                    description.trim(),
                    category,
                    priority,
                    dueDate,
                    false
            ));
        }
        return "redirect:/";
    }

    @PostMapping("/toggle/{id}")
    public String toggleTask(@PathVariable Long id) {
        for (Task task : tasks) {
            if (task.getId().equals(id)) {
                task.setCompleted(!task.isCompleted());
                break;
            }
        }
        return "redirect:/";
    }

    @PostMapping("/delete/{id}")
    public String deleteTask(@PathVariable Long id) {
        tasks.removeIf(task -> task.getId().equals(id));
        return "redirect:/";
    }
}