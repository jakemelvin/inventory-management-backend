package com.loic.gestiondestock.validator;

import com.loic.gestiondestock.dto.MvtStkRequestDto;

import java.util.ArrayList;
import java.util.List;

public class MvtStkValidator {

    public static List<String> validate(MvtStkRequestDto mvtStkDto) {
        List<String> errors = new ArrayList<>();

        if (mvtStkDto.getDateMvt() == null) {
            errors.add("Veillez renseigner la date du mouvement de stock");
        }
        if (mvtStkDto.getArticleId() == null) {
            errors.add("Veillez renseigner l'identifiant de l'article du mouvement de stock");
        }
        if (mvtStkDto.getQuantite()== null) {
            errors.add("Veillez renseigner la quantité du mouvement de stock");
        }
        if (mvtStkDto.getTypeMvt() == null) {
            errors.add("Veillez renseigner le type du mouvement de stock");
        }

        return errors;
    }
}
