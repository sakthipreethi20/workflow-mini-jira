
package com.example.workflow_backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.workflow_backend.dto.CommentRequest;
import com.example.workflow_backend.dto.CommentResponse;
import com.example.workflow_backend.entity.Comment;
import com.example.workflow_backend.entity.Task;
import com.example.workflow_backend.entity.User;
import com.example.workflow_backend.exception.ForbiddenException;
import com.example.workflow_backend.exception.ResourceNotFoundException;
import com.example.workflow_backend.repository.CommentRepository;
import com.example.workflow_backend.repository.TaskRepository;
import com.example.workflow_backend.repository.UserRepository;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    private final TaskActivityService taskActivityService;
    
    public CommentService(
            CommentRepository commentRepository,
            TaskRepository taskRepository,
            UserRepository userRepository,
            TaskActivityService taskActivityService) {

        this.commentRepository = commentRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.taskActivityService = taskActivityService;
    }

    // VERIFY TASK ACCESS
    private Task getAuthorizedTask(
            Long projectId,
            Long taskId,
            String currentUserEmail,
            boolean isAdmin) {

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found"));

        if (!task.getProject().getId().equals(projectId)) {
            throw new ResourceNotFoundException(
                    "Task not found in this project");
        }

        boolean isProjectOwner = task.getProject()
                .getOwner()
                .getEmail()
                .equals(currentUserEmail);

        boolean isAssignee = task.getAssignee() != null
                && task.getAssignee().getEmail()
                        .equals(currentUserEmail);

        if (!isAdmin && !isProjectOwner && !isAssignee) {
            throw new ForbiddenException(
                    "You are not authorized to access comments for this task");
        }

        return task;
    }

    // ADD COMMENT
    @Transactional
    public CommentResponse addComment(
            Long projectId,
            Long taskId,
            CommentRequest request,
            String currentUserEmail,
            boolean isAdmin) {

        Task task = getAuthorizedTask(
                projectId, taskId, currentUserEmail, isAdmin);

        User user = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        if (!user.isActive()) {
            throw new ForbiddenException(
                    "Inactive users cannot add comments");
        }

        Comment comment = new Comment();
        comment.setContent(request.getContent());
        comment.setTask(task);
        comment.setUser(user);

        Comment savedComment = commentRepository.save(comment);
        
        taskActivityService.recordActivity(
                task.getId(),
                currentUserEmail,
                "COMMENT_ADDED",
                "A comment was added"
        );

        return convertToResponse(savedComment);
    }

    // GET COMMENTS
    @Transactional(readOnly = true)
    public List<CommentResponse> getComments(
            Long projectId,
            Long taskId,
            String currentUserEmail,
            boolean isAdmin) {

        getAuthorizedTask(
                projectId, taskId, currentUserEmail, isAdmin);

        return commentRepository
                .findByTaskIdOrderByCreatedAtAsc(taskId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // DELETE COMMENT
    @Transactional
    public void deleteComment(
            Long commentId,
            String currentUserEmail,
            boolean isAdmin) {

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Comment not found"));

        boolean isOwner = comment.getUser()
                .getEmail()
                .equals(currentUserEmail);

        if (!isOwner && !isAdmin) {
            throw new ForbiddenException(
                    "You are not authorized to delete this comment");
        }

        
        commentRepository.delete(comment);
        
        Long taskId = comment.getTask().getId();

        commentRepository.delete(comment);

        taskActivityService.recordActivity(
                taskId,
                currentUserEmail,
                "COMMENT_DELETED",
                "A comment was deleted"
        );
    }

    // CONVERT COMMENT ENTITY TO RESPONSE
    private CommentResponse convertToResponse(Comment comment) {

        CommentResponse response = new CommentResponse();

        response.setId(comment.getId());
        response.setContent(comment.getContent());
        response.setTaskId(comment.getTask().getId());
        response.setUserId(comment.getUser().getId());
        response.setUserName(comment.getUser().getFullName());
        response.setCreatedAt(comment.getCreatedAt());
        
        

        return response;
    }
}
