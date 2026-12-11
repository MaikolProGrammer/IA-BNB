package com.aibnb.backend.application.service;

import com.aibnb.backend.application.dto.comparacion.InmuebleComparacionDto;
import java.util.List;

public interface ComparacionService {
    List<InmuebleComparacionDto> comparar(List<Long> publicacionIds);
}
