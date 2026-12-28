package com.convman.convention;

import com.convman.common.exception.ResourceConflictException;
import com.convman.common.exception.ResourceNotFoundException;
import com.convman.convention.dto.ConventionResponse;
import com.convman.convention.dto.CreateConventionRequest;
import com.convman.convention.dto.UpdateConventionRequest;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConventionService {

    private final ConventionRepository conventionRepository;
    private final ConventionMapper conventionMapper;

    ConventionService(ConventionRepository conventionRepository, ConventionMapper conventionMapper) {
        this.conventionRepository = conventionRepository;
        this.conventionMapper = conventionMapper;
    }

    @Transactional(readOnly = true)
    public List<ConventionResponse> listConventions() {
        return conventionMapper.toResponseList(conventionRepository.findAllByOrderByStartDateAsc());
    }

    @Transactional(readOnly = true)
    public ConventionResponse getConventionById(Long id) {
        Convention convention = findOrThrow(id);
        return conventionMapper.toResponse(convention);
    }

    @Transactional(readOnly = true)
    public ConventionResponse getConventionByCode(String code) {
        String normalizedCode = normalizeCode(code);
        Convention convention = conventionRepository.findByCodeIgnoreCase(normalizedCode)
                .orElseThrow(() -> new ResourceNotFoundException("Convention not found with code: " + normalizedCode));
        return conventionMapper.toResponse(convention);
    }

    @Transactional
    public ConventionResponse createConvention(CreateConventionRequest request) {
        String normalizedCode = normalizeCode(request.code());
        if (conventionRepository.existsByCodeIgnoreCase(normalizedCode)) {
            throw new ResourceConflictException("Convention already exists with code: " + normalizedCode);
        }

        Convention convention = conventionMapper.toEntity(request);
        convention.setCode(normalizedCode);
        Convention saved = conventionRepository.save(convention);
        return conventionMapper.toResponse(saved);
    }

    @Transactional
    public ConventionResponse updateConvention(Long id, UpdateConventionRequest request) {
        Convention convention = findOrThrow(id);
        String normalizedCode = normalizeCode(request.code());
        if (conventionRepository.existsByCodeIgnoreCaseAndIdNot(normalizedCode, id)) {
            throw new ResourceConflictException("Convention already exists with code: " + normalizedCode);
        }

        conventionMapper.updateEntity(request, convention);
        convention.setCode(normalizedCode);
        Convention saved = conventionRepository.save(convention);
        return conventionMapper.toResponse(saved);
    }

    @Transactional
    public void deleteConvention(Long id) {
        Convention convention = findOrThrow(id);
        conventionRepository.delete(convention);
    }

    private Convention findOrThrow(Long id) {
        return conventionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Convention not found with id: " + id));
    }

    private String normalizeCode(String code) {
        return code.trim().toUpperCase(Locale.ROOT);
    }
}
