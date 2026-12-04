package jakarta.ws.rs;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

// INVALID: vendor-specific annotation added to an existing Jakarta package.
@Retention(RetentionPolicy.RUNTIME)
public @interface VendorBinding {
}
