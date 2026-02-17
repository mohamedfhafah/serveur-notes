package fr.univ_amu.fr.formation.m1info.gla.storage;

import fr.univ_amu.fr.formation.m1info.gla.data.ClonableWithNewID;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Generic version of the "In Memory" DAO
 * @param <T> a DAO class (usually a record)
 * @param <F> the identifier factory
 * @param <K> the class of the index element
 */
public class InMemoryDAO<K, F extends IdentifierFactory<K>,
        T extends Identifiable<K> & ClonableWithNewID<K, T> & VersionedEntity<T>>
        implements DAO<K,T> {

    private final List<T> elements;

    private final F identifierFactory;

    public InMemoryDAO(F identifierFactory) {
        this.elements = new ArrayList<>();
        this.identifierFactory = identifierFactory;
    }

    @Override
    public Optional<T> get(K key) {
        return elements.stream().filter(s -> s.id().equals(key)).findFirst();
    }

    @Override
    public List<T> getAll() {
        return List.copyOf(elements);
    }

    @Override
    public K create(T element) {
        K id = identifierFactory.next();
        T newElement = element.clone(id).withVersion(0);
        elements.add(newElement);
        return id;
    }

    @Override
    public void update(T element) {
        T current = get(element.id())
                .orElseThrow(() -> new IllegalArgumentException("Entity not found: " + element.id()));
        if (current.version() != element.version()) {
            throw new OptimisticLockConflictException("Version conflict for id " + element.id());
        }
        elements.removeIf(s -> s.id().equals(element.id()));
        elements.add(element.withVersion(element.version() + 1));
    }

    @Override
    public void delete(T element) {
        T current = get(element.id())
                .orElseThrow(() -> new IllegalArgumentException("Entity not found: " + element.id()));
        if (current.version() != element.version()) {
            throw new OptimisticLockConflictException("Version conflict for id " + element.id());
        }
        elements.removeIf(s -> s.id().equals(element.id()));
    }

}
