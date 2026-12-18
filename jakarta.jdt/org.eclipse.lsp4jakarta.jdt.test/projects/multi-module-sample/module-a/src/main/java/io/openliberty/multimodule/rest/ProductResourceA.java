package io.openliberty.multimodule.rest;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import io.openliberty.multimodule.persistence.ProductA;
import io.openliberty.multimodule.persistence.ProductRepositoryA;

import java.util.List;

/**
 * Sample REST resource for Module A using:
 *  - Jakarta REST (JAX-RS) 4.0  (EE 11)
 *  - Jakarta CDI 4.1            (EE 11)
 *  - Jakarta Bean Validation 3.1 (EE 11)
 *  - Jakarta Inject 2.0         (EE 9)
 */
@Path("/products-a")
@ApplicationScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductResourceA {

    @Inject
    private ProductRepositoryA productRepository;

    @GET
    public List<ProductA> getAllProducts() {
        return productRepository.findAll();
    }

    @GET
    @Path("/{id}")
    public Response getProduct(@PathParam("id") Long id) {
        ProductA product = productRepository.findById(id);
        if (product == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(product).build();
    }

    @POST
    public Response createProduct(@Valid ProductA product) {
        productRepository.save(product);
        return Response.status(Response.Status.CREATED).entity(product).build();
    }

    @DELETE
    @Path("/{id}")
    public Response deleteProduct(@PathParam("id") Long id) {
        productRepository.delete(id);
        return Response.noContent().build();
    }
}
