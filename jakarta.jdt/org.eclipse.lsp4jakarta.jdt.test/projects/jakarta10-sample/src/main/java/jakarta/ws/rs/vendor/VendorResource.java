package jakarta.ws.rs.vendor;

import jakarta.ws.rs.Path;

// INVALID: a valid JAX-RS resource still gets the namespace diagnostic (and no other diagnostic).
@Path("/vendor")
public class VendorResource {
}
