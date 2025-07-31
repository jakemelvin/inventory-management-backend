package com.loic.gestiondestock.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VentesResponseDto {
    private Integer id;
    private String code;
    private Instant dateVente;
    private String commentaire;
    private Integer entrepriseId;
    private List<LigneVenteResponseDto> ligneVentes;

    // Méthode utilitaire pour convertir une entité en DTO
    public static VentesResponseDto fromEntity(com.loic.gestiondestock.model.Ventes ventes) {
        if (ventes == null) return null;
        return VentesResponseDto.builder()
                .id(ventes.getId())
                .code(ventes.getCode())
                .dateVente(ventes.getDateVente())
                .commentaire(ventes.getCommentaire())
                .entrepriseId(ventes.getEntreprise_id())
                .build();
    }
} 