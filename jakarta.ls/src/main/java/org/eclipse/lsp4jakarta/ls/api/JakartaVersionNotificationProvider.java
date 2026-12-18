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

package org.eclipse.lsp4jakarta.ls.api;

import org.eclipse.lsp4j.jsonrpc.services.JsonNotification;
import org.eclipse.lsp4jakarta.commons.JakartaVersionNotificationParams;

/**
 * Provider for Jakarta EE version notifications.
 * Allows the server to tell the client which Jakarta EE version was applied to a project.
 */
public interface JakartaVersionNotificationProvider {

    /**
     * Notifies the client that a Jakarta EE version was applied to a project without
     * asking the user.
     * <p>
     * The default implementation does nothing, so clients without a version UI do not
     * have to implement it.
     *
     * @param params the project, the applied version, the detected versions and the message to show
     */
    @JsonNotification("jakarta/versionNotification")
    default void notifyJakartaVersion(JakartaVersionNotificationParams params) {}
}
