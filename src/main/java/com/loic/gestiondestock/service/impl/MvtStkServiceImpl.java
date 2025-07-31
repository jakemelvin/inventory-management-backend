package com.loic.gestiondestock.service.impl;

import com.loic.gestiondestock.dto.MvtStkRequestDto;
import com.loic.gestiondestock.dto.MvtStkResponseDto;
import com.loic.gestiondestock.exception.EntityNotFoundException;
import com.loic.gestiondestock.exception.ErrorCodes;
import com.loic.gestiondestock.exception.InvalidEntityException;
import com.loic.gestiondestock.model.MvtStk;
import com.loic.gestiondestock.repository.ArticleRepository;
import com.loic.gestiondestock.repository.MvtStkRepository;
import com.loic.gestiondestock.service.MvtStkService;
import com.loic.gestiondestock.validator.MvtStkValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class MvtStkServiceImpl implements MvtStkService {

    private final MvtStkRepository mvtStkRepository;
    private final ArticleRepository articleRepository;

    @Autowired
    public MvtStkServiceImpl(MvtStkRepository mvtStkRepository, ArticleRepository articleRepository) {
        this.mvtStkRepository = mvtStkRepository;
        this.articleRepository = articleRepository;
    }

    @Override
    @Transactional
    public MvtStkResponseDto save(MvtStkRequestDto dto) {
        if (dto == null) {
            log.error("MvtStk is null");
            throw new InvalidEntityException(
                    "Le mouvement de stock ne peut pas être null",
                    ErrorCodes.MVT_STK_NOT_VALID,
                    Collections.emptyList()
            );
        }
        // 1. Validation métier
        List<String> errors = MvtStkValidator.validate(dto);
        if (!errors.isEmpty()) {
            log.error("MvtStk is not valid: {}", dto);
            throw new InvalidEntityException(
                    "Le mouvement de stock n'est pas valide",
                    ErrorCodes.MVT_STK_NOT_VALID,
                    errors
            );
        }
        // 2. Vérification de l'article lié
        if (dto.getArticleId() == null) {
            throw new InvalidEntityException(
                    "L'article associé au mouvement ne peut pas être null",
                    ErrorCodes.MVT_STK_NOT_VALID,
                    List.of("Article manquant")
            );
        }
        articleRepository.findById(dto.getArticleId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Aucun article avec l'ID " + dto.getArticleId() + " n'a été trouvé",
                        ErrorCodes.ARTICLE_NOT_FOUND
                ));
        // 3. Persistance du mouvement
        MvtStk entity = MvtStkRequestDto.toEntity(dto);
        MvtStk saved = mvtStkRepository.save(entity);
        // 4. Retour du DTO reconstruit
        return MvtStkResponseDto.fromEntity(saved);
    }

    @Override
    public MvtStkResponseDto findById(Integer id) {
        if (id == null) {
            log.error("MvtStk ID is null");
            return null;
        }
        return mvtStkRepository.findById(id)
                .map(MvtStkResponseDto::fromEntity)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Aucun mouvement de stock avec l'ID " + id + " n'a été trouvé dans la BDD",
                        ErrorCodes.MVT_STK_NOT_FOUND
                ));
    }

    @Override
    public List<MvtStkResponseDto> findAll() {
        return mvtStkRepository.findAll().stream()
                .map(MvtStkResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(Integer id) {
        if (id == null) {
            log.error("MvtStk ID is null");
            return;
        }
        mvtStkRepository.deleteById(id);
    }

    @Override
    public MvtStkResponseDto update(Integer id, MvtStkRequestDto dto) {
        if (dto == null || id == null) {
            log.error("MvtStk or MvtStk ID is null");
            throw new InvalidEntityException(
                    "Le mouvement de stock ou son ID ne peut pas être null",
                    ErrorCodes.MVT_STK_NOT_VALID,
                    Collections.emptyList()
            );
        }
        List<String> errors = MvtStkValidator.validate(dto);
        if (!errors.isEmpty()) {
            log.error("MvtStk is not valid: {}", dto);
            throw new InvalidEntityException(
                    "Le mouvement de stock n'est pas valide",
                    ErrorCodes.MVT_STK_NOT_VALID,
                    errors
            );
        }
        MvtStk existing = mvtStkRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Aucun mouvement de stock avec l'ID " + id + " n'a été trouvé dans la BDD",
                        ErrorCodes.MVT_STK_NOT_FOUND
                ));
        MvtStk toSave = MvtStkRequestDto.toEntity(dto);
        toSave.setId(existing.getId());
        MvtStk saved = mvtStkRepository.save(toSave);
        return MvtStkResponseDto.fromEntity(saved);
    }
}

