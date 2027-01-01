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

package org.eclipse.lsp4jakarta.jdt.test.data;

import static org.eclipse.lsp4jakarta.jdt.test.core.JakartaForJavaAssert.assertJavaDiagnostics;
import static org.eclipse.lsp4jakarta.jdt.test.core.JakartaForJavaAssert.d;

import java.util.Arrays;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.runtime.Path;
import org.eclipse.jdt.core.IJavaProject;
import org.eclipse.lsp4j.Diagnostic;
import org.eclipse.lsp4j.DiagnosticSeverity;
import org.eclipse.lsp4jakarta.commons.JakartaJavaDiagnosticsParams;
import org.eclipse.lsp4jakarta.jdt.core.utils.IJDTUtils;
import org.eclipse.lsp4jakarta.jdt.internal.core.ls.JDTUtilsLSImpl;
import org.eclipse.lsp4jakarta.jdt.test.core.BaseJakartaTest;
import org.junit.Test;

public class DataDiagnosticsTest extends BaseJakartaTest {

    private static final IJDTUtils IJDT_UTILS = JDTUtilsLSImpl.getInstance();

    @Test
    public void testValidProductRepository() throws Exception {
        IJavaProject javaProject = loadJavaProject("jakarta11-sample", "");
        IFile javaFile = javaProject.getProject().getFile(
                                                          new Path("src/main/java/io/openliberty/sample/jakarta/data/ValidProductRepository.java"));
        String uri = javaFile.getLocation().toFile().toURI().toString();

        JakartaJavaDiagnosticsParams diagnosticsParams = new JakartaJavaDiagnosticsParams();
        diagnosticsParams.setUris(Arrays.asList(uri));

        assertJavaDiagnostics(diagnosticsParams, IJDT_UTILS);
    }

    @Test
    public void testInvalidProductRepositoryMultipleLifecycle() throws Exception {
        IJavaProject javaProject = loadJavaProject("jakarta11-sample", "");
        IFile javaFile = javaProject.getProject().getFile(
                                                          new Path("src/main/java/io/openliberty/sample/jakarta/data/InvalidProductRepositoryMultipleLifecycle.java"));
        String uri = javaFile.getLocation().toFile().toURI().toString();

        JakartaJavaDiagnosticsParams diagnosticsParams = new JakartaJavaDiagnosticsParams();
        diagnosticsParams.setUris(Arrays.asList(uri));

        Diagnostic insertDiagnostic = d(8, 4, 11,
                                        "Repository methods may not declare more than one of the mutually exclusive annotations: @Find, @Query, @Insert, @Update, @Delete, or @Save.",
                                        DiagnosticSeverity.Error, "jakarta-data",
                                        "MutuallyExclusiveRepositoryMethodAnnotations");
        Diagnostic updateDiagnostic = d(9, 4, 11,
                                        "Repository methods may not declare more than one of the mutually exclusive annotations: @Find, @Query, @Insert, @Update, @Delete, or @Save.",
                                        DiagnosticSeverity.Error, "jakarta-data",
                                        "MutuallyExclusiveRepositoryMethodAnnotations");

        assertJavaDiagnostics(diagnosticsParams, IJDT_UTILS, insertDiagnostic, updateDiagnostic);
    }

    @Test
    public void testInvalidProductRepositoryQueryAndLifecycle() throws Exception {
        IJavaProject javaProject = loadJavaProject("jakarta11-sample", "");
        IFile javaFile = javaProject.getProject().getFile(
                                                          new Path("src/main/java/io/openliberty/sample/jakarta/data/InvalidProductRepositoryQueryAndLifecycle.java"));
        String uri = javaFile.getLocation().toFile().toURI().toString();

        JakartaJavaDiagnosticsParams diagnosticsParams = new JakartaJavaDiagnosticsParams();
        diagnosticsParams.setUris(Arrays.asList(uri));

        Diagnostic queryDiagnostic = d(8, 4, 35,
                                       "Repository methods may not declare more than one of the mutually exclusive annotations: @Find, @Query, @Insert, @Update, @Delete, or @Save.",
                                       DiagnosticSeverity.Error, "jakarta-data",
                                       "MutuallyExclusiveRepositoryMethodAnnotations");
        Diagnostic deleteDiagnostic = d(9, 4, 11,
                                        "Repository methods may not declare more than one of the mutually exclusive annotations: @Find, @Query, @Insert, @Update, @Delete, or @Save.",
                                        DiagnosticSeverity.Error, "jakarta-data",
                                        "MutuallyExclusiveRepositoryMethodAnnotations");

        assertJavaDiagnostics(diagnosticsParams, IJDT_UTILS, queryDiagnostic, deleteDiagnostic);
    }

    @Test
    public void testInvalidProductRepositoryFindAndQuery() throws Exception {
        IJavaProject javaProject = loadJavaProject("jakarta11-sample", "");
        IFile javaFile = javaProject.getProject().getFile(
                                                          new Path("src/main/java/io/openliberty/sample/jakarta/data/InvalidProductRepositoryFindAndQuery.java"));
        String uri = javaFile.getLocation().toFile().toURI().toString();

        JakartaJavaDiagnosticsParams diagnosticsParams = new JakartaJavaDiagnosticsParams();
        diagnosticsParams.setUris(Arrays.asList(uri));

        Diagnostic findDiagnostic = d(8, 4, 9,
                                      "Repository methods may not declare more than one of the mutually exclusive annotations: @Find, @Query, @Insert, @Update, @Delete, or @Save.",
                                      DiagnosticSeverity.Error, "jakarta-data",
                                      "MutuallyExclusiveRepositoryMethodAnnotations");
        Diagnostic queryDiagnostic = d(9, 4, 54,
                                       "Repository methods may not declare more than one of the mutually exclusive annotations: @Find, @Query, @Insert, @Update, @Delete, or @Save.",
                                       DiagnosticSeverity.Error, "jakarta-data",
                                       "MutuallyExclusiveRepositoryMethodAnnotations");

        assertJavaDiagnostics(diagnosticsParams, IJDT_UTILS, findDiagnostic, queryDiagnostic);
    }
}
