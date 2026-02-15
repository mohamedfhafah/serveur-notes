package fr.univ_amu.fr.formation.m1info.gla.model;

/**
 * Exception for illegal change of an identifier
 */
public class IllegalIdSettingException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public IllegalIdSettingException(String message) {
        super(message);
    }
}
