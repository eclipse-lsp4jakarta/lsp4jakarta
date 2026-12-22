/*******************************************************************************
* Copyright (c) 2026 IBM Corporation and others.
*
* This program and the accompanying materials are made available under the
* terms of the Eclipse Public License v. 2.0 which is available at
* http://www.eclipse.org/legal/epl-2.0.
*
* SPDX-License-Identifier: EPL-2.0
*
* Contributors:
*     IBM Corporation - initial API and implementation
*******************************************************************************/
package org.eclipse.lsp4jakarta.commons;

import java.util.List;

/**
 * Parameters of the notification sent to the client when a Jakarta EE version
 * was applied to a project without asking the user.
 */
public class JakartaVersionNotificationParams {

    private String projectUri;

    private String selectedVersion;

    private List<String> availableVersions;

    private String message;

    public JakartaVersionNotificationParams() {}

    public JakartaVersionNotificationParams(String projectUri, String selectedVersion, List<String> availableVersions, String message) {
        this.projectUri = projectUri;
        this.selectedVersion = selectedVersion;
        this.availableVersions = availableVersions;
        this.message = message;
    }

    /**
     * Returns the project URI.
     *
     * @return the project URI
     */
    public String getProjectUri() {
        return projectUri;
    }

    /**
     * Set the project URI.
     *
     * @param projectUri the project URI
     */
    public void setProjectUri(String projectUri) {
        this.projectUri = projectUri;
    }

    /**
     * Returns the Jakarta EE version label that was applied.
     *
     * @return the applied version label
     */
    public String getSelectedVersion() {
        return selectedVersion;
    }

    /**
     * Set the Jakarta EE version label that was applied.
     *
     * @param selectedVersion the applied version label
     */
    public void setSelectedVersion(String selectedVersion) {
        this.selectedVersion = selectedVersion;
    }

    /**
     * Returns the labels of the Jakarta EE versions detected in the project.
     *
     * @return the detected version labels
     */
    public List<String> getAvailableVersions() {
        return availableVersions;
    }

    /**
     * Set the labels of the Jakarta EE versions detected in the project.
     *
     * @param availableVersions the detected version labels
     */
    public void setAvailableVersions(List<String> availableVersions) {
        this.availableVersions = availableVersions;
    }

    /**
     * Returns the message to show to the user.
     *
     * @return the message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Set the message to show to the user.
     *
     * @param message the message
     */
    public void setMessage(String message) {
        this.message = message;
    }
}
