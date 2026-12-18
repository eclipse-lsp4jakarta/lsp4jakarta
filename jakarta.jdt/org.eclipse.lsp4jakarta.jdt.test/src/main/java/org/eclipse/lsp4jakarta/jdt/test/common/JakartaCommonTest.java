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
package org.eclipse.lsp4jakarta.jdt.test.common;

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

public class JakartaCommonTest extends BaseJakartaTest {

    protected static IJDTUtils IJDT_UTILS = JDTUtilsLSImpl.getInstance();

    private static final String JAKARTA_SAMPLE_ROOT = "src/main/java/";

    private static final String INVALID_JAKARTA_NAMESPACE_MESSAGE = "The 'jakarta' namespace is reserved and must not be used for application packages or types.";

    /**
     * Asserts that exactly one InvalidJakartaNamespace diagnostic is reported on the
     * package name of the given sample file. The package declaration is on line 0.
     */
    private void assertInvalidJakartaNamespace(String sourcePath, String packageName) throws Exception {
        IJavaProject javaProject = loadJavaProject("jakarta10-sample", "");
        IFile javaFile = javaProject.getProject().getFile(new Path(JAKARTA_SAMPLE_ROOT + sourcePath));
        String uri = javaFile.getLocation().toFile().toURI().toString();

        JakartaJavaDiagnosticsParams diagnosticsParams = new JakartaJavaDiagnosticsParams();
        diagnosticsParams.setUris(Arrays.asList(uri));

        // "package " is 8 characters long, the package name starts right after it.
        Diagnostic d1 = d(0, 8, 8 + packageName.length(), INVALID_JAKARTA_NAMESPACE_MESSAGE,
                          DiagnosticSeverity.Error, "jakarta-common", "InvalidJakartaNamespace");

        assertJavaDiagnostics(diagnosticsParams, IJDT_UTILS, d1);
    }

    /**
     * Asserts that no diagnostics are reported for the given sample file.
     */
    private void assertNoJakartaNamespaceDiagnostic(String sourcePath) throws Exception {
        IJavaProject javaProject = loadJavaProject("jakarta10-sample", "");
        IFile javaFile = javaProject.getProject().getFile(new Path(JAKARTA_SAMPLE_ROOT + sourcePath));
        String uri = javaFile.getLocation().toFile().toURI().toString();

        JakartaJavaDiagnosticsParams diagnosticsParams = new JakartaJavaDiagnosticsParams();
        diagnosticsParams.setUris(Arrays.asList(uri));

        assertJavaDiagnostics(diagnosticsParams, IJDT_UTILS);
    }

    // ---- Reserved 'jakarta' namespace: invalid scenarios ----

    @Test
    public void testJakartaNamespaceRootPackage() throws Exception {
        assertInvalidJakartaNamespace("jakarta/RootNamespaceClass.java", "jakarta");
    }

    @Test
    public void testJakartaNamespaceCustomPackage() throws Exception {
        assertInvalidJakartaNamespace("jakarta/vendor/CustomPackageClass.java", "jakarta.vendor");
    }

    @Test
    public void testJakartaNamespacePackageInfo() throws Exception {
        assertInvalidJakartaNamespace("jakarta/vendor/package-info.java", "jakarta.vendor");
    }

    @Test
    public void testJakartaNamespaceMultipleTypesInOneFile() throws Exception {
        // a single diagnostic on the package declaration, not one per type
        assertInvalidJakartaNamespace("jakarta/vendor/MultiTypeFile.java", "jakarta.vendor");
    }

    @Test
    public void testJakartaNamespaceClassInExistingJakartaPackage() throws Exception {
        assertInvalidJakartaNamespace("jakarta/ws/rs/VendorResourceClass.java", "jakarta.ws.rs");
    }

    @Test
    public void testJakartaNamespaceSubPackageOfJakartaRest() throws Exception {
        assertInvalidJakartaNamespace("jakarta/ws/rs/vendor/SubPackageClass.java", "jakarta.ws.rs.vendor");
    }

    // ---- Reserved 'jakarta' namespace: valid scenarios ----

    @Test
    public void testNoJakartaNamespaceDiagnosticForMiddleSegment() throws Exception {
        assertNoJakartaNamespaceDiagnostic("io/openliberty/sample/jakarta/rest/namespace/valid/ValidJakartaSegmentInMiddle.java");
    }

    @Test
    public void testNoJakartaNamespaceDiagnosticForTrailingSegment() throws Exception {
        assertNoJakartaNamespaceDiagnostic("io/openliberty/sample/jakarta/rest/namespace/valid/jakarta/ValidJakartaSegmentAtEnd.java");
    }

    @Test
    public void testNoJakartaNamespaceDiagnosticForJakartaeePrefix() throws Exception {
        assertNoJakartaNamespaceDiagnostic("jakartaee/vendor/ValidJakartaPrefixWithoutDot.java");
    }

    @Test
    public void testNoJakartaNamespaceDiagnosticForJakartaTypeUsage() throws Exception {
        assertNoJakartaNamespaceDiagnostic("io/openliberty/sample/jakarta/rest/namespace/valid/ValidJakartaTypeUsage.java");
    }

}
