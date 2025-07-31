package com.loic.gestiondestock.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RolesRequestDto {
    private String roleName;
    private Integer utilisateurId;
    private Integer entrepriseId;

    // Méthode utilitaire pour convertir en entité
    public static com.loic.gestiondestock.model.Roles toEntity(RolesRequestDto dto) {
        if (dto == null) return null;
        com.loic.gestiondestock.model.Roles roles = new com.loic.gestiondestock.model.Roles();
        roles.setRoleName(dto.getRoleName() != null ? com.loic.gestiondestock.model.security.Role.valueOf(dto.getRoleName()) : null);
        roles.setEntreprise_id(dto.getEntrepriseId());
        // L'association à l'utilisateur se fait dans le service à partir de l'id
        return roles;
    }
} 