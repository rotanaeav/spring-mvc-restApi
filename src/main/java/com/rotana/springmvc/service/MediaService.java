package com.rotana.springmvc.service;

import com.rotana.springmvc.dto.media.MediaResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface MediaService {
    MediaResponse upload(MultipartFile file);

    List<MediaResponse> uploadMultiple(List<MultipartFile> files);

    MediaResponse getMediaByName(String name);
}