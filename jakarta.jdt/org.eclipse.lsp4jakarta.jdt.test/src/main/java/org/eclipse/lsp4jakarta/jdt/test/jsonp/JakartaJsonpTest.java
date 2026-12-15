/*******************************************************************************
 * Copyright (c) 2022, 2026 IBM Corporation and others.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v. 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *     Yijia Jing
 *******************************************************************************/
package org.eclipse.lsp4jakarta.jdt.test.jsonp;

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

public class JakartaJsonpTest extends BaseJakartaTest {
    protected static IJDTUtils IJDT_UTILS = JDTUtilsLSImpl.getInstance();

    @Test
    public void invalidPointerTarget() throws Exception {
        IJavaProject javaProject = loadJavaProject("jakarta-sample", "");
        IFile javaFile = javaProject.getProject().getFile(
                                                          new Path("src/main/java/io/openliberty/sample/jakarta/jsonp/CreatePointerInvalidTarget.java"));
        String uri = javaFile.getLocation().toFile().toURI().toString();

        JakartaJavaDiagnosticsParams diagnosticsParams = new JakartaJavaDiagnosticsParams();
        diagnosticsParams.setUris(Arrays.asList(uri));

        Diagnostic d1 = d(20, 60, 64,
                          "Json.createPointer target must be a sequence of '/' prefixed tokens or an empty String.",
                          DiagnosticSeverity.Error, "jakarta-jsonp", "InvalidJsonCreatePointerTarget");

        Diagnostic d2 = d(21, 62, 70,
                          "Json.createPointer target must be a sequence of '/' prefixed tokens or an empty String.",
                          DiagnosticSeverity.Error, "jakarta-jsonp", "InvalidJsonCreatePointerTarget");

        Diagnostic d3 = d(22, 60, 80,
                          "Json.createPointer target must be a sequence of '/' prefixed tokens or an empty String.",
                          DiagnosticSeverity.Error, "jakarta-jsonp", "InvalidJsonCreatePointerTarget");

        assertJavaDiagnostics(diagnosticsParams, IJDT_UTILS, d1, d2, d3);
    }

    @Test
    public void invalidJsonObjectBuilder() throws Exception {
        IJavaProject javaProject = loadJavaProject("jakarta-sample", "");
        IFile javaFile = javaProject.getProject().getFile(
                                                          new Path("src/main/java/io/openliberty/sample/jakarta/jsonp/CreateInvalidJsonObjectBuilder.java"));
        String uri = javaFile.getLocation().toFile().toURI().toString();

        JakartaJavaDiagnosticsParams diagnosticsParams = new JakartaJavaDiagnosticsParams();
        diagnosticsParams.setUris(Arrays.asList(uri));

        Diagnostic d1 = d(22, 58, 62,
                          "The JsonObjectBuilder class does not allow null to be used as a name while building the JSON object.",
                          DiagnosticSeverity.Error, "jakarta-jsonp", "InvalidJsonObjectBuilderKey");

        Diagnostic d2 = d(29, 59, 63,
                          "The JsonObjectBuilder class does not allow null to be used as a name while building the JSON object.",
                          DiagnosticSeverity.Error, "jakarta-jsonp", "InvalidJsonObjectBuilderKey");

        assertJavaDiagnostics(diagnosticsParams, IJDT_UTILS, d1, d2);
    }

    @Test
    public void invalidJsonArrayBuilder() throws Exception {
        IJavaProject javaProject = loadJavaProject("jakarta-sample", "");
        IFile javaFile = javaProject.getProject().getFile(
                                                          new Path("src/main/java/io/openliberty/sample/jakarta/jsonp/CreateInvalidJsonArrayBuilder.java"));
        String uri = javaFile.getLocation().toFile().toURI().toString();

        JakartaJavaDiagnosticsParams diagnosticsParams = new JakartaJavaDiagnosticsParams();
        diagnosticsParams.setUris(Arrays.asList(uri));

        Diagnostic invalidJsonArrayBuilderStringNull = d(17, 14, 27,
                                                         "JsonArrayBuilder class does not allow null to be used as a value while building the JSON array.",
                                                         DiagnosticSeverity.Error, "jakarta-jsonp", "InvalidJsonArrayBuilderValue");

        Diagnostic invalidJsonArrayBuilderNull = d(20, 14, 18,
                                                   "JsonArrayBuilder class does not allow null to be used as a value while building the JSON array.",
                                                   DiagnosticSeverity.Error, "jakarta-jsonp", "InvalidJsonArrayBuilderValue");

        Diagnostic invalidArrayBuilderTwoParamString = d(23, 17, 30,
                                                         "JsonArrayBuilder class does not allow null to be used as a value while building the JSON array.",
                                                         DiagnosticSeverity.Error, "jakarta-jsonp", "InvalidJsonArrayBuilderValue");

        assertJavaDiagnostics(diagnosticsParams, IJDT_UTILS, invalidJsonArrayBuilderStringNull, invalidJsonArrayBuilderNull, invalidArrayBuilderTwoParamString);
    }

    @Test
    public void manualJsonMappingToPojo() throws Exception {
        IJavaProject javaProject = loadJavaProject("jakarta10-sample", "");
        IFile javaFile = javaProject.getProject().getFile(
                                                          new Path("src/main/java/io/openliberty/sample/jakarta/jsonp/ManualJsonMappingToPojo.java"));
        String uri = javaFile.getLocation().toFile().toURI().toString();

        JakartaJavaDiagnosticsParams diagnosticsParams = new JakartaJavaDiagnosticsParams();
        diagnosticsParams.setUris(Arrays.asList(uri));

        String message = "JSON values are copied into an object field by field. Consider using Jakarta JSON Binding (Jsonb.fromJson) for type-safe binding with less boilerplate code.";

        Diagnostic mappedThroughVariable = d(48, 33, 43, message,
                                             DiagnosticSeverity.Warning, "jakarta-jsonp", "UseJsonbInsteadOfManualMapping");

        Diagnostic mappedThroughChainedCall = d(58, 74, 84, message,
                                                DiagnosticSeverity.Warning, "jakarta-jsonp", "UseJsonbInsteadOfManualMapping");

        Diagnostic mappedThroughConstructor = d(69, 33, 43, message,
                                                DiagnosticSeverity.Warning, "jakarta-jsonp", "UseJsonbInsteadOfManualMapping");

        Diagnostic mappedThroughFieldAssignment = d(76, 33, 43, message,
                                                    DiagnosticSeverity.Warning, "jakarta-jsonp", "UseJsonbInsteadOfManualMapping");

        Diagnostic mappedSingleValue = d(93, 33, 43, message,
                                         DiagnosticSeverity.Warning, "jakarta-jsonp", "UseJsonbInsteadOfManualMapping");

        Diagnostic mappedThroughJsonValues = d(130, 33, 43, message,
                                               DiagnosticSeverity.Warning, "jakarta-jsonp", "UseJsonbInsteadOfManualMapping");

        assertJavaDiagnostics(diagnosticsParams, IJDT_UTILS, mappedThroughVariable, mappedThroughChainedCall,
                              mappedThroughConstructor, mappedThroughFieldAssignment, mappedSingleValue, mappedThroughJsonValues);
    }

}
