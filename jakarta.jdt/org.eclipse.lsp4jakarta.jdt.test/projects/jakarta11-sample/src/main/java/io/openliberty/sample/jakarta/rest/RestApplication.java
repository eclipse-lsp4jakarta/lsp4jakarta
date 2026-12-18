package io.openliberty.sample.jakarta.rest;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/**
 * REST Application config using Jakarta EE 11:
 *  - Jakarta REST 4.0
 */
@ApplicationPath("/api")
public class RestApplication extends Application {
}
