package com.loic.gestiondestock.validator;

import com.loic.gestiondestock.dto.RolesRequestDto;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class RolesValidator {
    public static List<String> validate(RolesRequestDto rolesDto) {
        List<String> errors = new ArrayList<>();

        if (rolesDto == null ||!StringUtils.hasLength(rolesDto.getRoleName())) {
            errors.add("Veillez renseigner le nom du role");
        }

        if (rolesDto.getUtilisateurId() == null){
            errors.add("Veillez renseigner l'identifiant de l'utilisateur'");
        }

        return errors;
    }
}
