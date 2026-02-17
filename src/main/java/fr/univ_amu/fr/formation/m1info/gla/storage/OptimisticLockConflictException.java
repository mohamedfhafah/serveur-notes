package fr.univ_amu.fr.formation.m1info.gla.storage;

/**
 * Signals that an optimistic-lock write failed because the entity version changed.
 */
public class OptimisticLockConflictException extends RuntimeException {

    public OptimisticLockConflictException(String message) {
        super(message);
    }
}
