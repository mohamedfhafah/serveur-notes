package fr.univ_amu.fr.formation.m1info.gla.data;

public class UnknownCourseException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public UnknownCourseException(String message) {
        super(message);
    }
}
