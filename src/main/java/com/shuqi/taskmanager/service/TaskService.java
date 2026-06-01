package com.shuqi.taskmanager.service;

import com.shuqi.taskmanager.dto.CreateTaskRequest;
import com.shuqi.taskmanager.dto.TaskResponse;
import com.shuqi.taskmanager.dto.UpdateTaskRequest;
import com.shuqi.taskmanager.dto.UpdateTaskStatusRequest;
import com.shuqi.taskmanager.entity.Task;
import com.shuqi.taskmanager.entity.TaskPriority;
import com.shuqi.taskmanager.entity.TaskStatus;
import com.shuqi.taskmanager.entity.User;
import com.shuqi.taskmanager.exception.ResourceNotFoundException;
import com.shuqi.taskmanager.repository.TaskRepository;
import com.shuqi.taskmanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskResponse createTask(CreateTaskRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.getUserId()));
        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .status(request.getStatus() != null ? request.getStatus() : TaskStatus.PENDING)
                .priority(request.getPriority())
                .user(user)
                .build();
        return toResponse(taskRepository.save(task));
    }

    public List<TaskResponse> getAllTasks(TaskStatus status, Long userId, TaskPriority priority) {
        List<Task> tasks;
        if (status != null && userId != null && priority != null) {
            tasks = taskRepository.findByStatusAndUser_IdAndPriority(status, userId, priority);
        } else if (status != null && userId != null) {
            tasks = taskRepository.findByStatusAndUser_Id(status, userId);
        } else if (status != null && priority != null) {
            tasks = taskRepository.findByStatusAndPriority(status, priority);
        } else if (userId != null && priority != null) {
            tasks = taskRepository.findByUser_IdAndPriority(userId, priority);
        } else if (status != null) {
            tasks = taskRepository.findByStatus(status);
        } else if (userId != null) {
            tasks = taskRepository.findByUser_Id(userId);
        } else if (priority != null) {
            tasks = taskRepository.findByPriority(priority);
        } else {
            tasks = taskRepository.findAll();
        }
        return tasks.stream().map(this::toResponse).toList();
    }

    public TaskResponse getTaskById(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        return toResponse(task);
    }

    public TaskResponse updateTaskStatus(Long id, UpdateTaskStatusRequest request) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        task.setStatus(request.getStatus());
        return toResponse(taskRepository.save(task));
    }

    public TaskResponse updateTask(Long id, UpdateTaskRequest request) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus());
        task.setPriority(request.getPriority());
        return toResponse(taskRepository.save(task));
    }

    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new ResourceNotFoundException("Task not found with id: " + id);
        }
        taskRepository.deleteById(id);
    }

    private TaskResponse toResponse(Task task) {
        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .priority(task.getPriority())
                .userId(task.getUser().getId())
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .build();
    }
}
