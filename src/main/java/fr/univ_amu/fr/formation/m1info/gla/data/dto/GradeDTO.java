package fr.univ_amu.fr.formation.m1info.gla.data.dto;

import java.util.HashMap;
import java.util.Map;

public record GradeDTO(Map<CourseDTO, Double> grades) {
    public GradeDTO(Map<CourseDTO, Double> grades) {
        this.grades = new HashMap<>(grades);
    }

    @Override
    public Map<CourseDTO, Double> grades() {
        return new HashMap<>(grades);
    }
}