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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.jdt.core.IAnnotation;
import org.eclipse.jdt.core.ICompilationUnit;
import org.eclipse.jdt.core.IMethod;
import org.eclipse.jdt.core.IType;
import org.eclipse.jdt.core.JavaModelException;
import org.eclipse.lsp4j.Diagnostic;
import org.eclipse.lsp4j.DiagnosticSeverity;
import org.eclipse.lsp4j.Range;
import org.eclipse.lsp4jakarta.jdt.core.java.diagnostics.IJavaDiagnosticsParticipant;
import org.eclipse.lsp4jakarta.jdt.core.java.diagnostics.JavaDiagnosticsContext;
import org.eclipse.lsp4jakarta.jdt.core.utils.IJDTUtils;
import org.eclipse.lsp4jakarta.jdt.core.utils.PositionUtils;
import org.eclipse.lsp4jakarta.jdt.internal.DiagnosticUtils;
import org.eclipse.lsp4jakarta.jdt.internal.Messages;
import org.eclipse.lsp4jakarta.jdt.internal.core.ls.JDTUtilsLSImpl;

/**
 * Diagnostics participant for Jakarta Data specification validation.
 */
public class DataDiagnosticsParticipant implements IJavaDiagnosticsParticipant {

    private static final Logger LOGGER = Logger.getLogger(DataDiagnosticsParticipant.class.getName());

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Diagnostic> collectDiagnostics(JavaDiagnosticsContext context, IProgressMonitor monitor) throws CoreException {
        String uri = context.getUri();
        IJDTUtils utils = JDTUtilsLSImpl.getInstance();
        ICompilationUnit unit = utils.resolveCompilationUnit(uri);
        List<Diagnostic> diagnostics = new ArrayList<>();

        if (unit == null) {
            return diagnostics;
        }

        for (IType type : unit.getAllTypes()) {
            try {
                for (IMethod method : type.getMethods()) {
                    checkMutuallyExclusiveMethodAnnotations(method, unit, uri, diagnostics, context);
                }
            } catch (JavaModelException e) {
                LOGGER.log(Level.WARNING, "Error collecting Jakarta Data diagnostics for type: " + type.getElementName(), e);
            }
        }

        return diagnostics;
    }

    /**
     * Checks if a repository method declares more than one of the mutually exclusive annotations:
     * {@code @Find}, {@code @Query}, {@code @Insert}, {@code @Update}, {@code @Delete}, or {@code @Save}.
     *
     * @param method the method to validate
     * @param unit the compilation unit
     * @param uri the document URI
     * @param diagnostics the list of diagnostics to collect into
     * @param context the diagnostics context
     * @throws JavaModelException if an error occurs accessing the Java model
     */
    private void checkMutuallyExclusiveMethodAnnotations(IMethod method, ICompilationUnit unit, String uri,
                                                         List<Diagnostic> diagnostics, JavaDiagnosticsContext context) throws JavaModelException {
        List<IAnnotation> matchedAnnotations = Arrays.stream(method.getAnnotations()).filter(annotation -> Arrays.stream(Constants.MUTUALLY_EXCLUSIVE_METHOD_ANNOTATIONS).anyMatch(fqName -> {
            try {
                return DiagnosticUtils.isMatchedAnnotation(unit, annotation, fqName);
            } catch (JavaModelException e) {
                return false;
            }
        })).collect(Collectors.toList());

        if (matchedAnnotations.size() > 1) {
            for (IAnnotation annotation : matchedAnnotations) {
                Range range = PositionUtils.toNameRange(annotation, context.getUtils());
                diagnostics.add(context.createDiagnostic(uri,
                                                         Messages.getMessage("MutuallyExclusiveRepositoryMethodAnnotations"), range,
                                                         Constants.DIAGNOSTIC_SOURCE,
                                                         ErrorCode.MutuallyExclusiveRepositoryMethodAnnotations,
                                                         DiagnosticSeverity.Error));
            }
        }
    }
}
