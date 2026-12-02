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
package org.eclipse.lsp4jakarta.jdt.test.jaxrs;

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

public class JakartaJaxrsTest extends BaseJakartaTest {

    protected static IJDTUtils IJDT_UTILS = JDTUtilsLSImpl.getInstance();

    @Test
    public void testConstraintOnConstructor() throws Exception {
        IJavaProject javaProject = loadJavaProject("jakarta-sample", "");
        IFile javaFile = javaProject.getProject().getFile(new Path("src/main/java/io/openliberty/sample/jakarta/jaxrs/ConstraintOnConstructor.java"));
        String uri = javaFile.getLocation().toFile().toURI().toString();

        JakartaJavaDiagnosticsParams diagnosticsParams = new JakartaJavaDiagnosticsParams();
        diagnosticsParams.setUris(Arrays.asList(uri));

        // test expected diagnostics
        Diagnostic d1 = d(10, 32, 40,
                          "Constraint annotations are not allowed for constructors and setters in jax-rs context.",
                          DiagnosticSeverity.Error, "jakarta-jaxrs", "InvalidConstraintTarget");

        assertJavaDiagnostics(diagnosticsParams, IJDT_UTILS, d1);

    }

    @Test
    public void testConstraintOnSetter() throws Exception {
        IJavaProject javaProject = loadJavaProject("jakarta-sample", "");
        IFile javaFile = javaProject.getProject().getFile(new Path("src/main/java/io/openliberty/sample/jakarta/jaxrs/ConstraintOnSetter.java"));
        String uri = javaFile.getLocation().toFile().toURI().toString();

        JakartaJavaDiagnosticsParams diagnosticsParams = new JakartaJavaDiagnosticsParams();
        diagnosticsParams.setUris(Arrays.asList(uri));

        // test expected diagnostics
        Diagnostic d1 = d(14, 21, 29,
                          "Constraint annotations are not allowed for constructors and setters in jax-rs context.",
                          DiagnosticSeverity.Error, "jakarta-jaxrs", "InvalidConstraintTarget");

        assertJavaDiagnostics(diagnosticsParams, IJDT_UTILS, d1);

    }

    // ---- Reserved 'jakarta' namespace: invalid scenarios ----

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
                          DiagnosticSeverity.Error, "jakarta-jaxrs", "InvalidJakartaNamespace");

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

    @Test
    public void testJakartaNamespaceRootPackage() throws Exception {
        assertInvalidJakartaNamespace("jakarta/RootNamespaceClass.java", "jakarta");
    }

    @Test
    public void testJakartaNamespaceCustomPackage() throws Exception {
        assertInvalidJakartaNamespace("jakarta/vendor/CustomPackageClass.java", "jakarta.vendor");
    }

    @Test
    public void testJakartaNamespaceSubPackageOfJakartaRest() throws Exception {
        assertInvalidJakartaNamespace("jakarta/ws/rs/vendor/SubPackageClass.java", "jakarta.ws.rs.vendor");
    }

    @Test
    public void testJakartaNamespaceInterface() throws Exception {
        assertInvalidJakartaNamespace("jakarta/vendor/VendorInterface.java", "jakarta.vendor");
    }

    @Test
    public void testJakartaNamespaceAnnotation() throws Exception {
        assertInvalidJakartaNamespace("jakarta/vendor/VendorAnnotation.java", "jakarta.vendor");
    }

    @Test
    public void testJakartaNamespaceEnum() throws Exception {
        assertInvalidJakartaNamespace("jakarta/vendor/VendorEnum.java", "jakarta.vendor");
    }

    @Test
    public void testJakartaNamespaceRecord() throws Exception {
        assertInvalidJakartaNamespace("jakarta/vendor/VendorRecord.java", "jakarta.vendor");
    }

    @Test
    public void testJakartaNamespaceSealedClass() throws Exception {
        assertInvalidJakartaNamespace("jakarta/vendor/VendorSealedClass.java", "jakarta.vendor");
    }

    @Test
    public void testJakartaNamespaceSealedInterface() throws Exception {
        assertInvalidJakartaNamespace("jakarta/vendor/VendorSealedInterface.java", "jakarta.vendor");
    }

    @Test
    public void testJakartaNamespaceMultipleTypesInOneFile() throws Exception {
        // a single diagnostic on the package declaration, not one per type
        assertInvalidJakartaNamespace("jakarta/vendor/MultiTypeFile.java", "jakarta.vendor");
    }

    @Test
    public void testJakartaNamespacePackageInfo() throws Exception {
        assertInvalidJakartaNamespace("jakarta/vendor/package-info.java", "jakarta.vendor");
    }

    @Test
    public void testJakartaNamespaceVendorApi() throws Exception {
        assertInvalidJakartaNamespace("jakarta/vendor/api/VendorApi.java", "jakarta.vendor.api");
    }

    @Test
    public void testJakartaNamespaceVendorSpi() throws Exception {
        assertInvalidJakartaNamespace("jakarta/vendor/spi/VendorSpi.java", "jakarta.vendor.spi");
    }

    @Test
    public void testJakartaNamespaceVendorExtensionPoint() throws Exception {
        assertInvalidJakartaNamespace("jakarta/vendor/extension/VendorExtensionPoint.java", "jakarta.vendor.extension");
    }

    @Test
    public void testJakartaNamespaceVendorImplementationPackage() throws Exception {
        assertInvalidJakartaNamespace("jakarta/vendor/impl/VendorImpl.java", "jakarta.vendor.impl");
    }

    @Test
    public void testJakartaNamespaceGeneratedSource() throws Exception {
        assertInvalidJakartaNamespace("jakarta/vendor/generated/GeneratedVendorType.java", "jakarta.vendor.generated");
    }

    @Test
    public void testJakartaNamespaceClassInExistingJakartaPackage() throws Exception {
        assertInvalidJakartaNamespace("jakarta/ws/rs/VendorResourceClass.java", "jakarta.ws.rs");
    }

    @Test
    public void testJakartaNamespaceInterfaceInExistingJakartaPackage() throws Exception {
        assertInvalidJakartaNamespace("jakarta/ws/rs/VendorResourceInterface.java", "jakarta.ws.rs");
    }

    @Test
    public void testJakartaNamespaceAnnotationInExistingJakartaPackage() throws Exception {
        assertInvalidJakartaNamespace("jakarta/ws/rs/VendorBinding.java", "jakarta.ws.rs");
    }

    @Test
    public void testJakartaNamespaceModifiedJakartaClass() throws Exception {
        assertInvalidJakartaNamespace("jakarta/ws/rs/core/ModifiedResponse.java", "jakarta.ws.rs.core");
    }

    @Test
    public void testJakartaNamespaceModifiedJakartaInterface() throws Exception {
        assertInvalidJakartaNamespace("jakarta/ws/rs/ext/ModifiedProvider.java", "jakarta.ws.rs.ext");
    }

    @Test
    public void testJakartaNamespaceModifiedJakartaAnnotation() throws Exception {
        assertInvalidJakartaNamespace("jakarta/ws/rs/ModifiedGET.java", "jakarta.ws.rs");
    }

    @Test
    public void testJakartaNamespaceForkedApi() throws Exception {
        assertInvalidJakartaNamespace("jakarta/ws/rs/forked/ForkedRuntimeDelegate.java", "jakarta.ws.rs.forked");
    }

    @Test
    public void testJakartaNamespaceReplacedSpecType() throws Exception {
        assertInvalidJakartaNamespace("jakarta/ws/rs/replaced/VendorWebApplicationException.java", "jakarta.ws.rs.replaced");
    }

    @Test
    public void testJakartaNamespaceOtherJakartaSpecification() throws Exception {
        assertInvalidJakartaNamespace("jakarta/persistence/vendor/VendorEntityHelper.java", "jakarta.persistence.vendor");
    }

    @Test
    public void testJakartaNamespaceOnJaxrsResourceClass() throws Exception {
        // a class that is also a @Path resource still gets exactly one namespace diagnostic
        assertInvalidJakartaNamespace("jakarta/ws/rs/vendor/VendorResource.java", "jakarta.ws.rs.vendor");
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

    @Test
    public void testNoJakartaNamespaceDiagnosticForRecordAndEnumInOwnPackage() throws Exception {
        assertNoJakartaNamespaceDiagnostic("io/openliberty/sample/jakarta/rest/namespace/valid/ValidRecordAndEnum.java");
    }

}
