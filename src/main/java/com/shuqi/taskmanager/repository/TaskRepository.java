package com.shuqi.taskmanager.repository;

import com.shuqi.taskmanager.entity.Task;
import com.shuqi.taskmanager.entity.TaskPriority;
import com.shuqi.taskmanager.entity.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByStatus(TaskStatus status);
    List<Task> findByUser_Id(Long userId);
    List<Task> findByPriority(TaskPriority priority);
    List<Task> findByStatusAndUser_Id(TaskStatus status, Long userId);
    List<Task> findByStatusAndPriority(TaskStatus status, TaskPriority priority);
    List<Task> findByUser_IdAndPriority(Long userId, TaskPriority priority);
    List<Task> findByStatusAndUser_IdAndPriority(TaskStatus status, Long userId, TaskPriority priority);
}
