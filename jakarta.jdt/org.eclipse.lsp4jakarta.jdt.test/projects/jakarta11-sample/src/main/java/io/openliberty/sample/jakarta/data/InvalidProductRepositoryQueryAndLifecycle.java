package io.openliberty.sample.jakarta.data;

import jakarta.data.repository.DataRepository;
import jakarta.data.repository.Delete;
import jakarta.data.repository.Query;

public interface InvalidProductRepositoryQueryAndLifecycle extends DataRepository<Product, Long> {

    @Query("DELETE FROM Product p")
    @Delete
    void removeAll();
}
