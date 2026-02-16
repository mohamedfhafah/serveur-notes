package fr.univ_amu.fr.formation.m1info.gla.data;

public class UnknownTeacherException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public UnknownTeacherException(String message) {
        super(message);
    }
}
