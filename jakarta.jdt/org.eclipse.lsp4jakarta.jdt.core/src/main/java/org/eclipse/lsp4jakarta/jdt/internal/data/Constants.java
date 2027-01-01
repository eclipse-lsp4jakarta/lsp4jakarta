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

package org.eclipse.lsp4jakarta.jdt.internal.data;

/**
 * Jakarta Data constants.
 */
public class Constants {

    /* Jakarta Data method annotations */
    public static final String FIND_FQ_NAME = "jakarta.data.repository.Find";
    public static final String QUERY_FQ_NAME = "jakarta.data.repository.Query";
    public static final String INSERT_FQ_NAME = "jakarta.data.repository.Insert";
    public static final String UPDATE_FQ_NAME = "jakarta.data.repository.Update";
    public static final String DELETE_FQ_NAME = "jakarta.data.repository.Delete";
    public static final String SAVE_FQ_NAME = "jakarta.data.repository.Save";

    public static final String[] MUTUALLY_EXCLUSIVE_METHOD_ANNOTATIONS = {
                                                                           FIND_FQ_NAME,
                                                                           QUERY_FQ_NAME,
                                                                           INSERT_FQ_NAME,
                                                                           UPDATE_FQ_NAME,
                                                                           DELETE_FQ_NAME,
                                                                           SAVE_FQ_NAME
    };

    /* Diagnostics fields constants */
    public static final String DIAGNOSTIC_SOURCE = "jakarta-data";
}
