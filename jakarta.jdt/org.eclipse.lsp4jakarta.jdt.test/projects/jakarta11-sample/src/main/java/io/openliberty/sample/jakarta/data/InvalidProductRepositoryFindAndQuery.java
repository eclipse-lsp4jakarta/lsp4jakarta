package io.openliberty.sample.jakarta.data;

import jakarta.data.repository.DataRepository;
import jakarta.data.repository.Find;
import jakarta.data.repository.Query;

public interface InvalidProductRepositoryFindAndQuery extends DataRepository<Product, Long> {

    @Find
    @Query("SELECT p FROM Product p WHERE p.id = :id")
    Product findById(Long id);
}
