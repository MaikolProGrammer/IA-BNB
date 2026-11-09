package com.aibnb.backend.infrastructure.persistence.repository;

import com.aibnb.backend.infrastructure.persistence.entity.Municipio;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MunicipioRepository extends JpaRepository<Municipio, Long> {

    List<Municipio> findByDepartamentoIdOrderByNombreAsc(Long departamentoId);

    Optional<Municipio> findByCodigoDane(String codigoDane);
}
