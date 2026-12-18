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
 *     IBM Corporation - initial implementation
 *******************************************************************************/
package org.eclipse.lsp4jakarta.jdt.internal.common;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.jdt.core.ICompilationUnit;
import org.eclipse.jdt.core.IPackageDeclaration;
import org.eclipse.jdt.core.JavaModelException;
import org.eclipse.lsp4j.Diagnostic;
import org.eclipse.lsp4j.DiagnosticSeverity;
import org.eclipse.lsp4j.Range;
import org.eclipse.lsp4jakarta.jdt.core.java.diagnostics.IJavaDiagnosticsParticipant;
import org.eclipse.lsp4jakarta.jdt.core.java.diagnostics.JavaDiagnosticsContext;
import org.eclipse.lsp4jakarta.jdt.core.utils.IJDTUtils;
import org.eclipse.lsp4jakarta.jdt.core.utils.PositionUtils;
import org.eclipse.lsp4jakarta.jdt.internal.Messages;
import org.eclipse.lsp4jakarta.jdt.internal.core.ls.JDTUtilsLSImpl;

/**
 * Diagnostics participant for common/global Jakarta specification rules.
 */
public class CommonDiagnosticsParticipant implements IJavaDiagnosticsParticipant {

    @Override
    public List<Diagnostic> collectDiagnostics(JavaDiagnosticsContext context, IProgressMonitor monitor) throws CoreException {
        String uri = context.getUri();
        IJDTUtils utils = JDTUtilsLSImpl.getInstance();
        ICompilationUnit unit = utils.resolveCompilationUnit(uri);
        List<Diagnostic> diagnostics = new ArrayList<>();

        if (unit == null) {
            return diagnostics;
        }

        checkInvalidJakartaNamespace(context, unit, uri, diagnostics);

        return diagnostics;
    }

    /**
     * Reports a diagnostic on each package declaration that uses the reserved
     * "jakarta" namespace (either "jakarta" or "jakarta.*").
     */
    private void checkInvalidJakartaNamespace(JavaDiagnosticsContext context, ICompilationUnit unit, String uri,
                                              List<Diagnostic> diagnostics) throws JavaModelException {
        for (IPackageDeclaration packageDeclaration : unit.getPackageDeclarations()) {
            String packageName = packageDeclaration.getElementName();
            if (packageName.equals(Constants.JAKARTA_NAMESPACE)
                || packageName.startsWith(Constants.JAKARTA_NAMESPACE + ".")) {
                Range range = PositionUtils.toNameRange(packageDeclaration, context.getUtils());
                diagnostics.add(context.createDiagnostic(uri,
                                                         Messages.getMessage("InvalidJakartaNamespace"),
                                                         range,
                                                         Constants.DIAGNOSTIC_SOURCE,
                                                         ErrorCode.InvalidJakartaNamespace,
                                                         DiagnosticSeverity.Error));
            }
        }
    }

}
