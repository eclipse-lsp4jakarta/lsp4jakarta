package io.openliberty.sample.jakarta.data;

import jakarta.data.repository.DataRepository;
import jakarta.data.repository.Insert;
import jakarta.data.repository.Update;

public interface InvalidProductRepositoryMultipleLifecycle extends DataRepository<Product, Long> {

    @Insert
    @Update
    void save(Product product);
}
