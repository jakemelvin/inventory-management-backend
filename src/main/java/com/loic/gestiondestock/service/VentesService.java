package com.loic.gestiondestock.service;

import com.loic.gestiondestock.dto.VentesRequestDto;
import com.loic.gestiondestock.dto.VentesResponseDto;

import java.util.List;

public interface VentesService {
    VentesResponseDto save(VentesRequestDto ventesDto);

    VentesResponseDto findById(Integer id);

    VentesResponseDto findByCodeVente(String code);

    List<VentesResponseDto> findAll();

    void delete(Integer id);

    VentesResponseDto update(Integer id, VentesRequestDto ventesDto);
}
