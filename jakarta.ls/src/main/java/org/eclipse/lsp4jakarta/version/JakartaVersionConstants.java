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

package org.eclipse.lsp4jakarta.version;

/**
 * Constants used to manage the Jakarta EE version of a project.
 */
public final class JakartaVersionConstants {

    private JakartaVersionConstants() {}

    public static final String MULTIPLE_VERSIONS_MESSAGE = "Multiple Jakarta EE versions were detected. The default version has been applied. Use the reset Jakarta version action to select a different version.";
    public static final String SINGLE_VERSION_MESSAGE = "Only one Jakarta EE version was detected. It has been applied.";

    // Strategies to pick the default version among the detected ones
    public static final String LOWEST = "lowest";
    public static final String HIGHEST = "highest";
    public static final String DEFAULT_VERSION_STRATEGY = HIGHEST;
}
