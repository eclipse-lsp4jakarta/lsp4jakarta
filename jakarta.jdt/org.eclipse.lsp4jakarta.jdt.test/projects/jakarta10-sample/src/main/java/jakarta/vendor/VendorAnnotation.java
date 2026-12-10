package jakarta.vendor;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

// INVALID: new annotation defined in the jakarta.* namespace.
@Retention(RetentionPolicy.RUNTIME)
public @interface VendorAnnotation {
}
