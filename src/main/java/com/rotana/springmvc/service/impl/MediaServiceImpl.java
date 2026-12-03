package com.rotana.springmvc.service.impl;

import com.rotana.springmvc.domain.Media;
import com.rotana.springmvc.dto.media.CreateMediaRequest;
import com.rotana.springmvc.dto.media.MediaResponse;
import com.rotana.springmvc.dto.media.UpdateMediaRequest;
import com.rotana.springmvc.mapper.MediaMapper;
import com.rotana.springmvc.repository.MediaRepository;
import com.rotana.springmvc.service.MediaService;
import com.rotana.springmvc.utils.PageResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

@Service
public class MediaServiceImpl implements MediaService {
    private final Path uploadPath;
    private final String baseUrl;
    private final String clientUrl;
    private final MediaRepository mediaRepo;
    private final MediaMapper mediaMapper;

    public MediaServiceImpl(@Value("${media.location}") String mediaLocation,
                            @Value("${media.base-url}") String baseUrl,
                            @Value("${media.client-url}") String clientUrl,
                            MediaRepository mediaRepo,
                            MediaMapper mediaMapper) {
        this.uploadPath = Path.of(mediaLocation).toAbsolutePath().normalize();
        this.baseUrl = baseUrl.replaceAll("/+$", "");
        this.clientUrl = clientUrl.replaceAll("/+$", "");
        this.mediaRepo = mediaRepo;
        this.mediaMapper = mediaMapper;
    }

    @Override
    public MediaResponse upload(MultipartFile file) {
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File must not be empty");
        }

        String originalName = file.getOriginalFilename();
        String extension = "";
        if (originalName != null) {
            int dot = originalName.lastIndexOf('.');
            if (dot >= 0 && originalName.substring(dot).matches("\\.[A-Za-z0-9]{1,10}")) {
                extension = originalName.substring(dot);
            }
        }
        String name = UUID.randomUUID() + extension;
        try {
            Files.createDirectories(uploadPath);
            try (InputStream input = file.getInputStream()) {
                Files.copy(input, uploadPath.resolve(name));
            }
            CreateMediaRequest request = new CreateMediaRequest(
                    name, file.getContentType(), file.getSize(), baseUrl + clientUrl + "/" + name);
            Media media = mediaMapper.toEntity(request);
            return mediaMapper.toResponse(mediaRepo.save(media));
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to upload media", e);
        }
    }

    @Override
    public List<MediaResponse> uploadMultiple(List<MultipartFile> files) {
        if (files == null || files.isEmpty() || files.stream().anyMatch(MultipartFile::isEmpty)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Files must not be empty");
        }
        return files.stream().map(this::upload).toList();
    }

    @Override
    public PageResponse<MediaResponse> getAll(Pageable pageable) {
        return PageResponse.from(mediaRepo.findAll(pageable).map(mediaMapper::toResponse));
    }

    @Override
    public MediaResponse getById(Long id) {
        return mediaMapper.toResponse(findOrThrow(id));
    }

    @Override
    public MediaResponse update(Long id, UpdateMediaRequest request) {
        Media media = findOrThrow(id);
        String newName = request.fileName().trim();

        if (newName.isBlank() || newName.contains("/") || newName.contains("\\") || newName.contains("..")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid file name");
        }

        Path oldPath = uploadPath.resolve(media.getFileName()).normalize();
        Path newPath = uploadPath.resolve(newName).normalize();

        if (!newPath.startsWith(uploadPath)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid file name");
        }
        if (!newName.equals(media.getFileName()) && Files.exists(newPath)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "File name already exists");
        }

        try {
            if (Files.exists(oldPath) && !oldPath.equals(newPath)) {
                Files.move(oldPath, newPath);
            }
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to rename file", e);
        }

        media.setFileName(newName);
        media.setUrl(baseUrl + clientUrl + "/" + newName);
        return mediaMapper.toResponse(mediaRepo.save(media));
    }

    @Override
    public void delete(Long id) {
        Media media = findOrThrow(id);
        mediaRepo.delete(media);
        try {
            Files.deleteIfExists(uploadPath.resolve(media.getFileName()).normalize());
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to delete media file", e);
        }
    }

    private Media findOrThrow(Long id) {
        return mediaRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Media not found"));
    }

}