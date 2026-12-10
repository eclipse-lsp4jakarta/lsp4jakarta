package io.openliberty.sample.jakarta.persistence.associationoverride;

import jakarta.persistence.ManyToOne;

/**
 * Plain superclass (NOT annotated with @MappedSuperclass) with association field: supervisor.
 * Used to verify that class-level @AssociationOverride only resolves against
 * attributes inherited from a @MappedSuperclass.
 */
public abstract class PlainBase {
    @ManyToOne
    protected Employee supervisor;
}
