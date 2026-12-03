package com.rotana.springmvc.service;

import com.rotana.springmvc.dto.media.CreateMediaRequest;
import com.rotana.springmvc.dto.media.MediaResponse;
import com.rotana.springmvc.dto.media.UpdateMediaRequest;
import com.rotana.springmvc.utils.PageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface MediaService {
    PageResponse<MediaResponse> getAll(Pageable pageable);

    MediaResponse getById(Long id);

    MediaResponse update(Long id, UpdateMediaRequest request);

    void delete(Long id);

    MediaResponse upload(MultipartFile file);

    List<MediaResponse> uploadMultiple(List<MultipartFile> files);

}