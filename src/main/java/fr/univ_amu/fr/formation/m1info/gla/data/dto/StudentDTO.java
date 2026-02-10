package fr.univ_amu.fr.formation.m1info.gla.data.dto;

import fr.univ_amu.fr.formation.m1info.gla.data.ClonableWithNewID;
import fr.univ_amu.fr.formation.m1info.gla.storage.Identifiable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record StudentDTO(Integer id, String name, String surname, List<Integer> courses,
                         Map<Integer, Map<String, Double>> marks)
        implements ClonableWithNewID<Integer, StudentDTO>, Identifiable<Integer> {

    public StudentDTO(Integer id, String name, String surname, List<Integer> courses,
                      Map<Integer, Map<String, Double>> marks) {
        this.id = id;
        this.name = name;
        this.surname = surname;
        this.courses = new ArrayList<>(courses);
        this.marks = new HashMap<>();
        marks.forEach((k, v) -> this.marks.put(k, new HashMap<>(v)));
    }

    @Override
    public List<Integer> courses() {
        return new ArrayList<>(courses);
    }

    @Override
    public Map<Integer, Map<String, Double>> marks() {
        Map<Integer, Map<String, Double>> copy = new HashMap<>();
        marks.forEach((k, v) -> copy.put(k, new HashMap<>(v)));
        return copy;
    }

    @Override
    public StudentDTO clone(Integer newID) {
        return new StudentDTO(newID, this.name, this.surname, this.courses, this.marks);
    }
}