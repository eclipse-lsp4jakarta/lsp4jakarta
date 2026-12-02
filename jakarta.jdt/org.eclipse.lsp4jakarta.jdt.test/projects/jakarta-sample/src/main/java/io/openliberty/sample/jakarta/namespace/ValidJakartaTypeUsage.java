package io.openliberty.sample.jakarta.namespace;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;

// VALID: only uses Jakarta types (imports/extends); it does not declare a package in the jakarta.* namespace.
@Path("/valid")
public class ValidJakartaTypeUsage {

    @GET
    public String get() {
        return "ok";
    }
}
