package de.muenchen.oss.foerdermittel.backend.common;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.mapstruct.Named;
import org.mapstruct.TargetType;
import org.springframework.stereotype.Component;

@Component
public class ReferenceMapper {

    public static final String RESOLVE_DATABASE = "resolveDatabase";

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Reference mapper for all entities implementing BaseEntity with an UUID
     *
     * @param primaryKey Primary key of the given entity
     * @param entityClass class which should be referenced
     * @return the reference of the entity of the given class
     */
    @Named(RESOLVE_DATABASE)
    public <T> T resolve(final Object primaryKey, @TargetType final Class<T> entityClass) {
        if (primaryKey == null) {
            return null;
        }

        final T entity = entityManager.find(entityClass, primaryKey);
        if (entity == null) {
            throw new NotFoundException(entityClass, primaryKey);
        }
        return entity;
    }

}
