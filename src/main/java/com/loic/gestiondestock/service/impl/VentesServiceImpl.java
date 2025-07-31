package com.loic.gestiondestock.service.impl;

import com.loic.gestiondestock.dto.LigneVenteRequestDto;
import com.loic.gestiondestock.dto.LigneVenteResponseDto;
import com.loic.gestiondestock.dto.VentesRequestDto;
import com.loic.gestiondestock.dto.VentesResponseDto;
import com.loic.gestiondestock.exception.EntityNotFoundException;
import com.loic.gestiondestock.exception.ErrorCodes;
import com.loic.gestiondestock.exception.InvalidEntityException;
import com.loic.gestiondestock.model.Article;
import com.loic.gestiondestock.model.LigneVente;
import com.loic.gestiondestock.model.Ventes;
import com.loic.gestiondestock.repository.ArticleRepository;
import com.loic.gestiondestock.repository.LigneVenteRepository;
import com.loic.gestiondestock.repository.VentesRepository;
import com.loic.gestiondestock.service.VentesService;
import com.loic.gestiondestock.validator.VentesValidator;
import io.micrometer.common.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
public class VentesServiceImpl implements VentesService {

    private final VentesRepository ventesRepository;
    private final ArticleRepository articleRepository;
    private final LigneVenteRepository ligneVenteRepository;

    @Autowired
    public VentesServiceImpl(VentesRepository ventesRepository, ArticleRepository articleRepository, LigneVenteRepository ligneVenteRepository) {
        this.ventesRepository = ventesRepository;
        this.articleRepository = articleRepository;
        this.ligneVenteRepository = ligneVenteRepository;
    }

    @Override
    @Transactional
    public VentesResponseDto save(VentesRequestDto dto) {
        if (dto == null) {
            log.error("Ventes is null");
            throw new InvalidEntityException(
                    "La vente ne peut pas être null",
                    ErrorCodes.VENTES_NOT_VALID,
                    Collections.emptyList()
            );
        }

        // 1. Validation métier
        List<String> errors = VentesValidator.validate(dto);
        if (!errors.isEmpty()) {
            log.error("Ventes is not valid: {}", dto);
            throw new InvalidEntityException(
                    "La vente n'est pas valide",
                    ErrorCodes.VENTES_NOT_VALID,
                    errors
            );
        }

        // 2. Vérification des articles sur chaque ligne
        List<String> articleErrors = new ArrayList<>();

        dto.getLigneVentes().forEach(ligneVenteDto -> {
            Optional<Article> article = articleRepository.findById(ligneVenteDto.getArticleId());
            if (article.isEmpty()) {
                articleErrors.add("L'article avec l'ID " + ligneVenteDto.getArticleId() + " n'a pas ete trouvé dans la BDD");
            }
        });

        if (!articleErrors.isEmpty()) {
            log.error("One or more articles were not found in the DB, {}", errors);
            throw new InvalidEntityException("Une ou plusieurs articles n'ont pas été trouvés dans la BDD", ErrorCodes.ARTICLE_NOT_FOUND, articleErrors);
        }
        Ventes savedVentes = ventesRepository.save(VentesRequestDto.toEntity(dto));
        dto.getLigneVentes().forEach(ligneVenteDto -> {
            LigneVente ligneVente = LigneVenteRequestDto.toEntity(ligneVenteDto);
            ligneVente.setVente(savedVentes);
            ligneVenteRepository.save(ligneVente);
        });
        // 3. Unicité du code de vente
        if (StringUtils.isNotBlank(dto.getCode())) {
            ventesRepository.findVentesByCode(dto.getCode().trim())
                    .ifPresent(existing -> {
                        throw new InvalidEntityException(
                                "Une vente avec ce code existe déjà",
                                ErrorCodes.VENTES_NOT_VALID,
                                List.of("Doublon de code : " + dto.getCode())
                        );
                    });
        }
        // 4. Persistance de l'entité Ventes
        Ventes entity = VentesRequestDto.toEntity(dto);
        Ventes saved = ventesRepository.save(entity);

        // 5. Retour du DTO reconstruit
        return VentesResponseDto.fromEntity(saved);
    }

    @Override
    public VentesResponseDto findById(Integer id) {
        if (id == null) {
            log.error("Ventes ID is null");
            return null;
        }
        return ventesRepository.findById(id)
                .map(VentesResponseDto::fromEntity)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Aucune vente avec l'ID " + id + " n'a été trouvée dans la BDD",
                        ErrorCodes.VENTES_NOT_FOUND
                ));
    }

    @Override
    public VentesResponseDto findByCodeVente(String code) {
        if (StringUtils.isBlank(code)) {
            log.error("Ventes CODE is null or blank");
            return null;
        }
        return ventesRepository.findVentesByCode(code)
                .map(VentesResponseDto::fromEntity)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Aucune vente avec le CODE \"" + code + "\" n'a été trouvée dans la BDD",
                        ErrorCodes.VENTES_NOT_FOUND
                ));
    }

    @Override
    public List<VentesResponseDto> findAll() {
        return ventesRepository.findAll().stream()
                .map(VentesResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(Integer id) {
        if (id == null) {
            log.error("Ventes ID is null");
            return;
        }
        ventesRepository.deleteById(id);
    }

    @Override
    public VentesResponseDto update(Integer id, VentesRequestDto dto) {
        if (dto == null || id == null) {
            log.error("Ventes ou son ID ne peut pas être null");
            throw new InvalidEntityException(
                    "La vente ou son ID ne peut pas être null",
                    ErrorCodes.VENTES_NOT_VALID,
                    Collections.emptyList()
            );
        }
        List<String> errors = VentesValidator.validate(dto);
        if (!errors.isEmpty()) {
            log.error("Ventes is not valid: {}", dto);
            throw new InvalidEntityException(
                    "La vente n'est pas valide",
                    ErrorCodes.VENTES_NOT_VALID,
                    errors
            );
        }
        Ventes existing = ventesRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Aucune vente avec l'ID " + id + " n'a été trouvée dans la BDD",
                        ErrorCodes.VENTES_NOT_FOUND
                ));
        Ventes toSave = VentesRequestDto.toEntity(dto);
        toSave.setId(existing.getId());
        Ventes saved = ventesRepository.save(toSave);
        return VentesResponseDto.fromEntity(saved);
    }
}
