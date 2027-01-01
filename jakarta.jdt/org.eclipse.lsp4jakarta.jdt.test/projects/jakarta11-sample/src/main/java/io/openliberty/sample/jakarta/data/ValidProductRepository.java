package io.openliberty.sample.jakarta.data;

import java.util.List;
import jakarta.data.repository.DataRepository;
import jakarta.data.repository.Delete;
import jakarta.data.repository.Find;
import jakarta.data.repository.Insert;
import jakarta.data.repository.Query;
import jakarta.data.repository.Save;
import jakarta.data.repository.Update;

public interface ValidProductRepository extends DataRepository<Product, Long> {

    @Insert
    void add(Product product);

    @Update
    void update(Product product);

    @Delete
    void remove(Product product);

    @Save
    void save(Product product);

    @Find
    Product findById(Long id);

    @Query("SELECT p FROM Product p")
    List<Product> getAllProducts();
}
