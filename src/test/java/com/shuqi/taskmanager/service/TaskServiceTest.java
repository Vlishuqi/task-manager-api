package com.shuqi.taskmanager.service;

import com.shuqi.taskmanager.dto.CreateTaskRequest;
import com.shuqi.taskmanager.dto.TaskResponse;
import com.shuqi.taskmanager.dto.UpdateTaskRequest;
import com.shuqi.taskmanager.dto.UpdateTaskStatusRequest;
import com.shuqi.taskmanager.entity.*;
import com.shuqi.taskmanager.exception.ResourceNotFoundException;
import com.shuqi.taskmanager.repository.TaskRepository;
import com.shuqi.taskmanager.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TaskService taskService;

    private User testUser;
    private Task testTask;

    @BeforeEach
    void setUp() {
        testUser = User.builder().id(1L).username("testuser").email("test@example.com")
                .createdAt(LocalDateTime.now()).build();

        testTask = Task.builder().id(1L).title("Test Task").description("Description")
                .status(TaskStatus.PENDING).priority(TaskPriority.MEDIUM).user(testUser)
                .createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now()).build();
    }

    @Test
    void createTask_success() {
        CreateTaskRequest request = new CreateTaskRequest();
        request.setTitle("Test Task");
        request.setDescription("Description");
        request.setPriority(TaskPriority.MEDIUM);
        request.setUserId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(taskRepository.save(any(Task.class))).thenReturn(testTask);

        TaskResponse response = taskService.createTask(request);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getTitle()).isEqualTo("Test Task");
        assertThat(response.getStatus()).isEqualTo(TaskStatus.PENDING);
        assertThat(response.getUserId()).isEqualTo(1L);
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void createTask_defaultsStatusToPending() {
        CreateTaskRequest request = new CreateTaskRequest();
        request.setTitle("No Status Task");
        request.setPriority(TaskPriority.LOW);
        request.setUserId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(taskRepository.save(any(Task.class))).thenReturn(testTask);

        taskService.createTask(request);

        verify(taskRepository).save(argThat(t -> t.getStatus() == TaskStatus.PENDING));
    }

    @Test
    void createTask_userNotFound_throwsException() {
        CreateTaskRequest request = new CreateTaskRequest();
        request.setTitle("Test Task");
        request.setPriority(TaskPriority.LOW);
        request.setUserId(99L);

        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.createTask(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User not found with id: 99");
        verify(taskRepository, never()).save(any());
    }

    @Test
    void getAllTasks_noFilter() {
        when(taskRepository.findAll()).thenReturn(List.of(testTask));

        List<TaskResponse> responses = taskService.getAllTasks(null, null);

        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getTitle()).isEqualTo("Test Task");
    }

    @Test
    void getAllTasks_withStatusFilter() {
        when(taskRepository.findByStatus(TaskStatus.PENDING)).thenReturn(List.of(testTask));

        List<TaskResponse> responses = taskService.getAllTasks(TaskStatus.PENDING, null);

        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getStatus()).isEqualTo(TaskStatus.PENDING);
    }

    @Test
    void getAllTasks_withUserIdFilter() {
        when(taskRepository.findByUser_Id(1L)).thenReturn(List.of(testTask));

        List<TaskResponse> responses = taskService.getAllTasks(null, 1L);

        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getUserId()).isEqualTo(1L);
    }

    @Test
    void getAllTasks_withStatusAndUserIdFilter() {
        when(taskRepository.findByStatusAndUser_Id(TaskStatus.PENDING, 1L)).thenReturn(List.of(testTask));

        List<TaskResponse> responses = taskService.getAllTasks(TaskStatus.PENDING, 1L);

        assertThat(responses).hasSize(1);
    }

    @Test
    void getTaskById_found() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(testTask));

        TaskResponse response = taskService.getTaskById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getTitle()).isEqualTo("Test Task");
    }

    @Test
    void getTaskById_notFound_throwsException() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.getTaskById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Task not found with id: 99");
    }

    @Test
    void updateTaskStatus_success() {
        UpdateTaskStatusRequest request = new UpdateTaskStatusRequest();
        request.setStatus(TaskStatus.IN_PROGRESS);

        Task updated = Task.builder().id(1L).title("Test Task").description("Description")
                .status(TaskStatus.IN_PROGRESS).priority(TaskPriority.MEDIUM).user(testUser)
                .createdAt(testTask.getCreatedAt()).updatedAt(LocalDateTime.now()).build();

        when(taskRepository.findById(1L)).thenReturn(Optional.of(testTask));
        when(taskRepository.save(any(Task.class))).thenReturn(updated);

        TaskResponse response = taskService.updateTaskStatus(1L, request);

        assertThat(response.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void updateTaskStatus_notFound_throwsException() {
        UpdateTaskStatusRequest request = new UpdateTaskStatusRequest();
        request.setStatus(TaskStatus.COMPLETED);

        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.updateTaskStatus(99L, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Task not found with id: 99");
    }

    @Test
    void updateTask_success() {
        UpdateTaskRequest request = new UpdateTaskRequest();
        request.setTitle("Updated Title");
        request.setDescription("Updated Description");
        request.setStatus(TaskStatus.IN_PROGRESS);
        request.setPriority(TaskPriority.HIGH);

        Task updated = Task.builder().id(1L).title("Updated Title").description("Updated Description")
                .status(TaskStatus.IN_PROGRESS).priority(TaskPriority.HIGH).user(testUser)
                .createdAt(testTask.getCreatedAt()).updatedAt(LocalDateTime.now()).build();

        when(taskRepository.findById(1L)).thenReturn(Optional.of(testTask));
        when(taskRepository.save(any(Task.class))).thenReturn(updated);

        TaskResponse response = taskService.updateTask(1L, request);

        assertThat(response.getTitle()).isEqualTo("Updated Title");
        assertThat(response.getDescription()).isEqualTo("Updated Description");
        assertThat(response.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
        assertThat(response.getPriority()).isEqualTo(TaskPriority.HIGH);
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void updateTask_notFound_throwsException() {
        UpdateTaskRequest request = new UpdateTaskRequest();
        request.setTitle("Title");
        request.setStatus(TaskStatus.PENDING);
        request.setPriority(TaskPriority.LOW);

        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.updateTask(99L, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Task not found with id: 99");
        verify(taskRepository, never()).save(any());
    }

    @Test
    void deleteTask_success() {
        when(taskRepository.existsById(1L)).thenReturn(true);

        taskService.deleteTask(1L);

        verify(taskRepository).deleteById(1L);
    }

    @Test
    void deleteTask_notFound_throwsException() {
        when(taskRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> taskService.deleteTask(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Task not found with id: 99");
        verify(taskRepository, never()).deleteById(any());
    }
}
