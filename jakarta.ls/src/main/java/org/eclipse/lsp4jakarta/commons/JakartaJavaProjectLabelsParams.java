/*******************************************************************************
* Copyright (c) 2020, 2026 Red Hat Inc. and others.
*
* This program and the accompanying materials are made available under the
* terms of the Eclipse Public License v. 2.0 which is available at
* http://www.eclipse.org/legal/epl-2.0, or the Apache License, Version 2.0
* which is available at https://www.apache.org/licenses/LICENSE-2.0.
*
* SPDX-License-Identifier: EPL-2.0 OR Apache-2.0
*
* Contributors:
*     Red Hat Inc. - initial API and implementation
*******************************************************************************/
package org.eclipse.lsp4jakarta.commons;

import java.util.List;

/**
 * Jakarta Java Project labels
 *
 * Based on:
 * https://github.com/eclipse/lsp4mp/blob/0.9.0/microprofile.ls/org.eclipse.lsp4mp.ls/src/main/java/org/eclipse/lsp4mp/commons/MicroProfileJavaProjectLabelsParams.java
 *
 * @author Angelo ZERR
 *
 */
public class JakartaJavaProjectLabelsParams {

    private String uri;

    private String projectUri;

    private List<String> types;

    private boolean computeJakartaVersions;

    /**
     * Returns the Java file uri.
     *
     * @return the Java file uri
     */
    public String getUri() {
        return uri;
    }

    /**
     * Set the Java file uri.
     *
     * @param uri the Java file uri.
     */
    public void setUri(String uri) {
        this.uri = uri;
    }

    /**
     * Returns the project uri.
     *
     * @return the project uri, only used when the Java file uri is not set
     */
    public String getProjectUri() {
        return projectUri;
    }

    /**
     * Set the project uri.
     *
     * @param projectUri the project uri.
     */
    public void setProjectUri(String projectUri) {
        this.projectUri = projectUri;
    }

    /**
     * Returns the Java types list to check.
     *
     * <p>
     * If the owner Java project of the Java file URI contains some type in the
     * classpath, it will return the type as label in
     * {@link ProjectLabelInfoEntry#getLabels()}
     * </p>
     *
     * @return the Java types list to check
     */
    public List<String> getTypes() {
        return types;
    }

    /**
     * Set the Java types list to check.
     *
     * @param types the Java types list to check.
     */
    public void setTypes(List<String> types) {
        this.types = types;
    }

    /**
     * Returns true if the Jakarta versions of the project must be computed
     * (which triggers a classpath analysis) and false otherwise.
     *
     * @return true if the Jakarta versions must be computed, false by default
     */
    public boolean isComputeJakartaVersions() {
        return computeJakartaVersions;
    }

    /**
     * Set whether the Jakarta versions of the project must be computed.
     *
     * @param computeJakartaVersions true to compute the Jakarta versions.
     */
    public void setComputeJakartaVersions(boolean computeJakartaVersions) {
        this.computeJakartaVersions = computeJakartaVersions;
    }
}
