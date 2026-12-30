package com.convman.convention;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.convman.common.exception.ResourceConflictException;
import com.convman.common.exception.ResourceNotFoundException;
import com.convman.convention.dto.ConventionResponse;
import com.convman.convention.dto.CreateConventionRequest;
import com.convman.convention.dto.UpdateConventionRequest;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class ConventionServiceTest {

    @Mock
    private ConventionRepository conventionRepository;

    private ConventionService conventionService;

    @BeforeEach
    void setUp() {
        ConventionMapper mapper = Mappers.getMapper(ConventionMapper.class);
        conventionService = new ConventionService(conventionRepository, mapper);
    }

    @Test
    void createConventionNormalizesCodeAndPersists() {
        CreateConventionRequest request = new CreateConventionRequest(
                "con026",
                LocalDate.of(2026, 8, 14),
                LocalDate.of(2026, 8, 16),
                LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 8, 10));

        when(conventionRepository.existsByCode("CON026")).thenReturn(false);
        when(conventionRepository.save(any(Convention.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ConventionResponse response = conventionService.createConvention(request);

        assertThat(response.code()).isEqualTo("CON026");
        assertThat(response.startDate()).isEqualTo(LocalDate.of(2026, 8, 14));
        verify(conventionRepository).save(any(Convention.class));
    }

    @Test
    void createConventionThrowsConflictWhenCodeAlreadyExists() {
        CreateConventionRequest request = new CreateConventionRequest(
                "CON026",
                LocalDate.of(2026, 8, 14),
                LocalDate.of(2026, 8, 16),
                null,
                null);

        when(conventionRepository.existsByCode("CON026")).thenReturn(true);

        assertThatThrownBy(() -> conventionService.createConvention(request))
                .isInstanceOf(ResourceConflictException.class)
                .hasMessageContaining("CON026");
    }

    @Test
    void getConventionByIdThrowsNotFoundWhenMissing() {
        when(conventionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> conventionService.getConventionById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void updateConventionRejectsDuplicateCodeOnDifferentConvention() {
        Convention existing = new Convention(
                "CON026",
                LocalDate.of(2026, 8, 14),
                LocalDate.of(2026, 8, 16),
                null,
                null);
        ReflectionTestUtils.setField(existing, "version", 0L);

        UpdateConventionRequest request = new UpdateConventionRequest(
                "CON027",
                LocalDate.of(2027, 8, 14),
                LocalDate.of(2027, 8, 16),
                null,
                null,
                0L);

        when(conventionRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(conventionRepository.existsByCodeAndIdNot("CON027", 1L)).thenReturn(true);

        assertThatThrownBy(() -> conventionService.updateConvention(1L, request))
                .isInstanceOf(ResourceConflictException.class)
                .hasMessageContaining("CON027");
    }

    @Test
    void updateConventionRejectsStaleVersionWithOptimisticLockingFailure() {
        Convention existing = new Convention(
                "CON026",
                LocalDate.of(2026, 8, 14),
                LocalDate.of(2026, 8, 16),
                null,
                null);
        ReflectionTestUtils.setField(existing, "version", 2L);

        UpdateConventionRequest request = new UpdateConventionRequest(
                "CON026",
                LocalDate.of(2026, 8, 14),
                LocalDate.of(2026, 8, 16),
                null,
                null,
                1L);

        when(conventionRepository.findById(1L)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> conventionService.updateConvention(1L, request))
                .isInstanceOf(ObjectOptimisticLockingFailureException.class);
    }
}
