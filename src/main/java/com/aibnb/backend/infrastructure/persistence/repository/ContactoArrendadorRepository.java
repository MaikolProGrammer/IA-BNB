package com.aibnb.backend.infrastructure.persistence.repository;

import com.aibnb.backend.infrastructure.persistence.entity.ContactoArrendador;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactoArrendadorRepository extends JpaRepository<ContactoArrendador, Long> {

    List<ContactoArrendador> findByArrendadorId(Long arrendadorId);

    Optional<ContactoArrendador> findByIdAndArrendadorId(Long id, Long arrendadorId);
}
