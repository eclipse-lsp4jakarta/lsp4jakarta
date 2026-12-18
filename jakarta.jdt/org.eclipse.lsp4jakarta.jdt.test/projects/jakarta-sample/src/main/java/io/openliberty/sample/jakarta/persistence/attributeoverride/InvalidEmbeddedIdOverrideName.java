package io.openliberty.sample.jakarta.persistence.attributeoverride;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;

/**
 * Invalid: name="zipcode" on an @EmbeddedId field does not exist in Address (only "street" and "city").
 * Expected: diagnostic InvalidAttributeOverrideName on the @AttributeOverride annotation.
 */
@Entity
public class InvalidEmbeddedIdOverrideName {
    @EmbeddedId
    @AttributeOverride(name = "zipcode", column = @Column(name = "ID_ZIP"))
    private Address address;
}
