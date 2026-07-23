package com.taskflow.backend.domain.file.service;

import com.taskflow.backend.domain.file.dto.response.TaskFileResponse;
import com.taskflow.backend.domain.file.entity.TaskFile;
import com.taskflow.backend.domain.file.repository.TaskFileRepository;
import com.taskflow.backend.domain.project.entity.Project;
import com.taskflow.backend.domain.project.repository.ProjectRepository;
import com.taskflow.backend.domain.task.entity.Task;
import com.taskflow.backend.domain.task.repository.TaskRepository;
import com.taskflow.backend.domain.user.entity.User;
import com.taskflow.backend.domain.user.repository.UserRepository;
import com.taskflow.backend.domain.workspace.repository.WorkspaceMemberRepository;
import com.taskflow.backend.domain.workspace.repository.WorkspaceRepository;
import com.taskflow.backend.global.exception.BusinessException;
import com.taskflow.backend.global.exception.ErrorCode;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TaskFileService {

    private final TaskFileRepository taskFileRepository;
    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMemberRepository workspaceMemberRepository;
    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    @Value("${file.upload-dir}")
    private String uploadDir;

    private Path uploadPath;

    @PostConstruct
    public void init() {
        try {
            uploadPath = Paths.get(uploadDir)
                    .toAbsolutePath()
                    .normalize();

            Files.createDirectories(uploadPath);
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.FILE_UPLOAD_FAILED);
        }
    }

    @Transactional
    public TaskFileResponse uploadFile(
            Long userId,
            Long workspaceId,
            Long projectId,
            Long taskId,
            MultipartFile file
    ) {
        validateFile(file);

        validateWorkspaceExists(workspaceId);

        validateWorkspaceMember(userId, workspaceId);

        getProjectInWorkspace(projectId, workspaceId);

        Task task = getTaskInProject(taskId, projectId);

        User uploader = getUser(userId);

        TaskFile savedTaskFile = saveFile(
                task,
                uploader,
                file
        );

        return TaskFileResponse.from(savedTaskFile);
    }

    @Transactional
    public List<TaskFileResponse> uploadFiles(
            Long userId,
            Long workspaceId,
            Long projectId,
            Long taskId,
            List<MultipartFile> files
    ) {
        if (files == null || files.isEmpty()) {
            throw new BusinessException(ErrorCode.EMPTY_FILE);
        }

        files.forEach(this::validateFile);

        validateWorkspaceExists(workspaceId);

        validateWorkspaceMember(userId, workspaceId);

        getProjectInWorkspace(projectId, workspaceId);

        Task task = getTaskInProject(taskId, projectId);

        User uploader = getUser(userId);

        return files.stream()
                .map(file -> saveFile(task, uploader, file))
                .map(TaskFileResponse::from)
                .toList();
    }

    public List<TaskFileResponse> getFiles(
            Long userId,
            Long workspaceId,
            Long projectId,
            Long taskId
    ) {
        validateWorkspaceExists(workspaceId);

        validateWorkspaceMember(userId, workspaceId);

        getProjectInWorkspace(projectId, workspaceId);

        getTaskInProject(taskId, projectId);

        return taskFileRepository.findAllByTaskIdOrderByCreatedAtDesc(taskId)
                .stream()
                .map(TaskFileResponse::from)
                .toList();
    }

    public TaskFile getDownloadFile(
            Long userId,
            Long workspaceId,
            Long projectId,
            Long taskId,
            Long fileId
    ) {
        validateWorkspaceExists(workspaceId);

        validateWorkspaceMember(userId, workspaceId);

        getProjectInWorkspace(projectId, workspaceId);

        getTaskInProject(taskId, projectId);

        return taskFileRepository.findByIdAndTaskId(
                        fileId,
                        taskId
                )
                .orElseThrow(() -> new BusinessException(ErrorCode.FILE_NOT_FOUND));
    }

    public Resource loadFileAsResource(TaskFile taskFile) {
        try {
            Path filePath = Paths.get(taskFile.getFilePath())
                    .toAbsolutePath()
                    .normalize();

            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                throw new BusinessException(ErrorCode.FILE_NOT_FOUND);
            }

            return resource;
        } catch (MalformedURLException e) {
            throw new BusinessException(ErrorCode.FILE_DOWNLOAD_FAILED);
        }
    }

    private TaskFile saveFile(
            Task task,
            User uploader,
            MultipartFile file
    ) {
        String originalFileName = file.getOriginalFilename() == null
                ? "unknown"
                : file.getOriginalFilename();

        String storedFileName = createStoredFileName(originalFileName);

        Path targetPath = uploadPath.resolve(storedFileName)
                .normalize();

        try {
            file.transferTo(targetPath);
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.FILE_UPLOAD_FAILED);
        }

        TaskFile taskFile = TaskFile.builder()
                .task(task)
                .uploader(uploader)
                .originalFileName(originalFileName)
                .storedFileName(storedFileName)
                .filePath(targetPath.toString())
                .contentType(getContentType(file))
                .fileSize(file.getSize())
                .build();

        return taskFileRepository.save(taskFile);
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.EMPTY_FILE);
        }
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
    }

    private String createStoredFileName(String originalFileName) {
        String extension = extractExtension(originalFileName);

        return UUID.randomUUID() + extension;
    }

    private String extractExtension(String originalFileName) {
        int index = originalFileName.lastIndexOf(".");

        if (index == -1) {
            return "";
        }

        return originalFileName.substring(index);
    }

    private String getContentType(MultipartFile file) {
        if (file.getContentType() == null) {
            return "application/octet-stream";
        }

        return file.getContentType();
    }

    private Project getProjectInWorkspace(
            Long projectId,
            Long workspaceId
    ) {
        return projectRepository.findByIdAndWorkspaceId(
                        projectId,
                        workspaceId
                )
                .orElseThrow(() -> new BusinessException(ErrorCode.PROJECT_NOT_FOUND));
    }

    private Task getTaskInProject(
            Long taskId,
            Long projectId
    ) {
        return taskRepository.findByIdAndProjectId(
                        taskId,
                        projectId
                )
                .orElseThrow(() -> new BusinessException(ErrorCode.TASK_NOT_FOUND));
    }

    private void validateWorkspaceExists(Long workspaceId) {
        boolean existsWorkspace = workspaceRepository.existsById(workspaceId);

        if (!existsWorkspace) {
            throw new BusinessException(ErrorCode.WORKSPACE_NOT_FOUND);
        }
    }

    private void validateWorkspaceMember(
            Long userId,
            Long workspaceId
    ) {
        boolean isMember = workspaceMemberRepository.existsByWorkspaceIdAndUserId(
                workspaceId,
                userId
        );

        if (!isMember) {
            throw new BusinessException(ErrorCode.WORKSPACE_ACCESS_DENIED);
        }
    }
}