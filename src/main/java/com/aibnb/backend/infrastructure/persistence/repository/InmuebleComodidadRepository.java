package com.aibnb.backend.infrastructure.persistence.repository;

import com.aibnb.backend.infrastructure.persistence.entity.InmuebleComodidad;
import com.aibnb.backend.infrastructure.persistence.entity.InmuebleComodidadId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InmuebleComodidadRepository extends JpaRepository<InmuebleComodidad, InmuebleComodidadId> {

    List<InmuebleComodidad> findByInmuebleId(Long inmuebleId);

    void deleteByInmuebleId(Long inmuebleId);
}
