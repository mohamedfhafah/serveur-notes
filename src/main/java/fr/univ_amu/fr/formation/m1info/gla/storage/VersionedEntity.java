package fr.univ_amu.fr.formation.m1info.gla.storage;

/**
 * Represents an entity carrying an optimistic-lock version.
 *
 * @param <T> concrete entity type
 */
public interface VersionedEntity<T> {
    /**
     * Returns the current optimistic-lock version.
     *
     * @return current version
     */
    long version();

    /**
     * Returns a copy of the current entity with an updated version.
     *
     * @param newVersion target version
     * @return copied entity with the given version
     */
    T withVersion(long newVersion);
}
