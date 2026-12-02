package com.rotana.springmvc.service.impl;

import com.rotana.springmvc.dto.media.MediaResponse;
import com.rotana.springmvc.service.MediaService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

@Service
public class MediaServiceImpl implements MediaService {
    private final Path uploadPath;
    private final String baseUrl;
    private final String clientUrl;

    public MediaServiceImpl(@Value("${media.location}") String mediaLocation,
                            @Value("${media.base-url}") String baseUrl,
                            @Value("${media.client-url}") String clientUrl) {
        this.uploadPath = Path.of(mediaLocation).toAbsolutePath().normalize();
        this.baseUrl = baseUrl.replaceAll("/+$", "");
        this.clientUrl = clientUrl.replaceAll("/+$", "");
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
            return getMediaByName(name);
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
    public MediaResponse getMediaByName(String name) {
        Path target;
        try {
            Path fileName = Path.of(name);
            if (name.isBlank() || name.contains("\\") || fileName.isAbsolute()
                    || fileName.getNameCount() != 1 || name.equals(".") || name.equals("..")) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid media name");
            }
            target = uploadPath.resolve(fileName);
        } catch (InvalidPathException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid media name", e);
        }

        if (!Files.isRegularFile(target, LinkOption.NOFOLLOW_LINKS)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Media not found");
        }
        try {
            return MediaResponse.builder()
                    .fileName(name)
                    .contentType(Files.probeContentType(target))
                    .size(Files.size(target))
                    .url(baseUrl + clientUrl + "/" + name)
                    .build();
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to get media", e);
        }
    }
}