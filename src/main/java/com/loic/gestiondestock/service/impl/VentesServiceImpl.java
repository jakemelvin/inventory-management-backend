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
import com.loic.gestiondestock.repository.CommandeClientRepository;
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
    public VentesServiceImpl(VentesRepository ventesRepository,
                             ArticleRepository articleRepository,
                             LigneVenteRepository ligneVenteRepository) {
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

        // 2. Vérification unicité du code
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

        // 3. Vérification des articles pour chaque ligne
        dto.getLigneVentes().forEach(ligneDto -> {
            articleRepository.findById(ligneDto.getArticleId())
                    .orElseThrow(() -> new InvalidEntityException(
                            "L'article avec ID " + ligneDto.getArticleId() + " n'existe pas",
                            ErrorCodes.ARTICLE_NOT_FOUND,
                            List.of("Article introuvable : " + ligneDto.getArticleId())
                    ));
        });

        // 4. Sauvegarde de la vente
        Ventes ventes = ventesRepository.save(VentesRequestDto.toEntity(dto));

        // 5. Sauvegarde des lignes
        dto.getLigneVentes().forEach(ligneDto -> {
            LigneVente ligne = LigneVenteRequestDto.toEntity(ligneDto);
            ligne.setVente(ventes);
            ligne.setArticle(articleRepository.findById(ligneDto.getArticleId()).get());
            ligneVenteRepository.save(ligne);
        });

        return VentesResponseDto.fromEntity(ventes);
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
        return ventesRepository.findVentesByCode(code.trim())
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
        if (!ventesRepository.existsById(id)) {
            throw new EntityNotFoundException(
                    "Aucune vente avec l'ID " + id + " n'a été trouvée dans la BDD",
                    ErrorCodes.VENTES_NOT_FOUND
            );
        }
        ligneVenteRepository.deleteAllByVenteId(id); // supprime d’abord les lignes associées
        ventesRepository.deleteById(id);
    }

    @Override
    @Transactional
    public VentesResponseDto update(Integer id, VentesRequestDto dto) {
        if (dto == null || id == null) {
            log.error("Ventes ou son ID ne peut pas être null");
            throw new InvalidEntityException(
                    "La vente ou son ID ne peut pas être null",
                    ErrorCodes.VENTES_NOT_VALID,
                    Collections.emptyList()
            );
        }

        // Vérification existence vente
        Ventes existing = ventesRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Aucune vente avec l'ID " + id + " n'a été trouvée dans la BDD",
                        ErrorCodes.VENTES_NOT_FOUND
                ));

        // Mise à jour des champs
        existing.setCode(dto.getCode());
        existing.setDateVente(dto.getDateVente());
        existing.setCommentaire(dto.getCommentaire());
        existing.setEntreprise_id(dto.getEntrepriseId());

        // Mise à jour des lignes (simple stratégie : on supprime et on recrée)
        ligneVenteRepository.deleteAllByVenteId(id);
        dto.getLigneVentes().forEach(ligneDto -> {
            LigneVente ligne = LigneVenteRequestDto.toEntity(ligneDto);
            ligne.setVente(existing);
            ligne.setArticle(articleRepository.findById(ligneDto.getArticleId()).get());
            ligneVenteRepository.save(ligne);
        });

        Ventes saved = ventesRepository.save(existing);
        return VentesResponseDto.fromEntity(saved);
    }


}
