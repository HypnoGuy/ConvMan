package com.convman.convention;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

interface ConventionRepository extends JpaRepository<Convention, Long> {

    List<Convention> findAllByOrderByStartDateAsc();

    Optional<Convention> findByCode(String code);

    boolean existsByCode(String code);

    boolean existsByCodeAndIdNot(String code, Long id);
}
