package io.openliberty.sample.jakarta.persistence;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

import java.util.List;

/**
 * Sample CDI bean using Jakarta EE 11:
 *  - Jakarta Persistence 3.2
 *  - Jakarta Annotations 3.0
 *  - Jakarta CDI 4.1
 */
@ApplicationScoped
public class ProductRepository {

    @PersistenceContext(unitName = "samplePU")
    private EntityManager entityManager;

    @PostConstruct
    public void init() {
        System.out.println("ProductRepository initialized.");
    }

    @PreDestroy
    public void destroy() {
        System.out.println("ProductRepository destroyed.");
    }

    public void save(Product product) {
        entityManager.persist(product);
    }

    public Product findById(Long id) {
        return entityManager.find(Product.class, id);
    }

    public List<Product> findAll() {
        TypedQuery<Product> query = entityManager.createQuery(
                "SELECT p FROM Product p", Product.class);
        return query.getResultList();
    }

    public void delete(Long id) {
        Product product = findById(id);
        if (product != null) {
            entityManager.remove(product);
        }
    }
}
