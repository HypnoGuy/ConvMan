package com.convman.convention;

import com.convman.convention.dto.ConventionResponse;
import com.convman.convention.dto.CreateConventionRequest;
import com.convman.convention.dto.UpdateConventionRequest;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
interface ConventionMapper {

    ConventionResponse toResponse(Convention convention);

    List<ConventionResponse> toResponseList(List<Convention> conventions);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "version", ignore = true)
    Convention toEntity(CreateConventionRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "version", ignore = true)
    void updateEntity(UpdateConventionRequest request, @MappingTarget Convention convention);
}
