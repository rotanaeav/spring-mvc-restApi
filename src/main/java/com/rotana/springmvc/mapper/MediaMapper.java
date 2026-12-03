package com.rotana.springmvc.mapper;

import com.rotana.springmvc.domain.Media;
import com.rotana.springmvc.dto.media.CreateMediaRequest;
import com.rotana.springmvc.dto.media.MediaResponse;
import com.rotana.springmvc.dto.media.UpdateMediaRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface MediaMapper {
    MediaResponse toResponse(Media media);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Media toEntity(CreateMediaRequest request);
}
