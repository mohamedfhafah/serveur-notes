package fr.univ_amu.fr.formation.m1info.gla.data.dto;

import java.util.Map;

public record GradeDTO(Map<CourseDTO, Double> grades) {
}
