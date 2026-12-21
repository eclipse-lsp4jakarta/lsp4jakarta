package io.openliberty.sample.jakarta.persistence.attributeoverride;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import java.util.Map;

/**
 * Valid: name="key.city" on a Map-typed @ManyToMany — "key." prefix present,
 * "city" exists in the key type Address.
 * Expected: no diagnostic.
 */
@Entity
public class ValidManyToManyMapOverride {
    @Id
    private Long id;

    @ManyToMany
    @AttributeOverride(name = "key.city", column = @Column(name = "KEY_CITY"))
    private Map<Address, Person> byAddress;
}
