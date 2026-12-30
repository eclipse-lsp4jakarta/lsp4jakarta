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
package org.eclipse.lsp4jakarta.jdt.internal.servlet;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.google.gson.JsonPrimitive;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.jdt.core.dom.ASTNode;
import org.eclipse.lsp4j.CodeAction;
import org.eclipse.lsp4j.CodeActionKind;
import org.eclipse.lsp4j.Diagnostic;
import org.eclipse.lsp4jakarta.commons.codeaction.CodeActionResolveData;
import org.eclipse.lsp4jakarta.commons.codeaction.ICodeActionId;
import org.eclipse.lsp4jakarta.commons.codeaction.JakartaCodeActionId;
import org.eclipse.lsp4jakarta.jdt.core.java.codeaction.ExtendedCodeAction;
import org.eclipse.lsp4jakarta.jdt.core.java.codeaction.IJavaCodeActionParticipant;
import org.eclipse.lsp4jakarta.jdt.core.java.codeaction.JavaCodeActionContext;
import org.eclipse.lsp4jakarta.jdt.core.java.codeaction.JavaCodeActionResolveContext;
import org.eclipse.lsp4jakarta.jdt.core.java.corrections.proposal.ChangeCorrectionProposal;
import org.eclipse.lsp4jakarta.jdt.core.java.corrections.proposal.ServletPatternTransformationProposal;
import org.eclipse.lsp4jakarta.jdt.internal.DiagnosticUtils;
import org.eclipse.lsp4jakarta.jdt.internal.Messages;

/**
 * Consolidated QuickFix participant for Jakarta Servlet URL pattern transformations.
 */
public class ServletUriPatternQuickFix implements IJavaCodeActionParticipant {

    private static final Logger LOGGER = Logger.getLogger(ServletUriPatternQuickFix.class.getName());
    private static final String DATA_PATTERN = "pattern";

    @Override
    public String getParticipantId() {
        return ServletUriPatternQuickFix.class.getName();
    }

    @Override
    public List<? extends CodeAction> getCodeActions(JavaCodeActionContext context, Diagnostic diagnostic,
                                                     IProgressMonitor monitor) throws CoreException {
        if (diagnostic.getCode() == null || diagnostic.getCode().getLeft() == null) {
            return Collections.emptyList();
        }

        String diagnosticCode = diagnostic.getCode().getLeft();
        ICodeActionId id = getCodeActionId(diagnosticCode);
        String label = getLabel(id);

        if (id == null || label == null) {
            return Collections.emptyList();
        }

        Map<String, Object> extendedData = null;
        Object raw = diagnostic.getData();
        String pattern = raw instanceof JsonPrimitive p && p.isString() ? p.getAsString() : raw instanceof String s ? s : null;
        if (pattern != null) {
            // A pattern held in a constant has no string literal to rewrite, so no fix is offered
            if (!ServletPatternTransformationProposal.hasLiteral(context.getCoveredNode(), pattern)) {
                return Collections.emptyList();
            }
            // An unchanged result is a no-op, and an empty one would silently turn the pattern into a
            // context-root mapping, so no fix is offered in either case
            UnaryOperator<String> transformer = getTransformer(id.getId());
            if (transformer != null) {
                String result = transformer.apply(pattern);
                if (result.isEmpty() || result.equals(pattern)) {
                    return Collections.emptyList();
                }
            }
            extendedData = Collections.singletonMap(DATA_PATTERN, pattern);
        }

        ExtendedCodeAction codeAction = new ExtendedCodeAction(label);
        codeAction.setRelevance(0);
        codeAction.setKind(CodeActionKind.QuickFix);
        codeAction.setDiagnostics(Collections.singletonList(diagnostic));
        codeAction.setData(new CodeActionResolveData(context.getUri(), getParticipantId(), context.getParams().getRange(), extendedData, context.getParams().isResourceOperationSupported(), context.getParams().isCommandConfigurationUpdateSupported(), id));

        return Collections.singletonList(codeAction);
    }

    @Override
    public CodeAction resolveCodeAction(JavaCodeActionResolveContext context) {
        CodeAction toResolve = context.getUnresolved();
        if (!(toResolve.getData() instanceof CodeActionResolveData)) {
            return toResolve;
        }

        CodeActionResolveData data = (CodeActionResolveData) toResolve.getData();
        String actionId = data.getCodeActionId();
        UnaryOperator<String> transformer = getTransformer(actionId);
        String label = toResolve.getTitle();

        if (transformer == null) {
            return toResolve;
        }

        ASTNode node = context.getCoveredNode();
        String targetPattern = data.getExtendedDataEntry(DATA_PATTERN) instanceof String s ? s : null;

        ChangeCorrectionProposal proposal = new ServletPatternTransformationProposal(label, context.getCompilationUnit(), 0, node, transformer, targetPattern);

        try {
            toResolve.setEdit(context.convertToWorkspaceEdit(proposal));
        } catch (CoreException e) {
            LOGGER.log(Level.SEVERE, "Unable to create workspace edit for servlet pattern transformation", e);
        }
        return toResolve;
    }

    private static ICodeActionId getCodeActionId(String diagnosticCode) {
        if (ErrorCode.ServletUriMissingLeadingSlash.name().equals(diagnosticCode)) {
            return JakartaCodeActionId.ServletPrefixSlashUrlPattern;
        } else if (ErrorCode.ServletUriContainsFragment.name().equals(diagnosticCode)) {
            return JakartaCodeActionId.ServletRemoveFragmentUrlPattern;
        } else if (ErrorCode.ServletUriContainsQueryString.name().equals(diagnosticCode)) {
            return JakartaCodeActionId.ServletRemoveQueryStringUrlPattern;
        } else if (ErrorCode.ServletUriSpringGlobPattern.name().equals(diagnosticCode)) {
            return JakartaCodeActionId.ServletReplaceGlobUrlPattern;
        }
        return null;
    }

    private static String getLabel(ICodeActionId id) {
        if (JakartaCodeActionId.ServletPrefixSlashUrlPattern.equals(id)) {
            return Messages.getMessage("PrefixSlashToUrlPattern");
        } else if (JakartaCodeActionId.ServletRemoveFragmentUrlPattern.equals(id)) {
            return Messages.getMessage("RemoveFragmentFromUrlPattern");
        } else if (JakartaCodeActionId.ServletRemoveQueryStringUrlPattern.equals(id)) {
            return Messages.getMessage("RemoveQueryStringFromUrlPattern");
        } else if (JakartaCodeActionId.ServletReplaceGlobUrlPattern.equals(id)) {
            return Messages.getMessage("ReplaceGlobInUrlPattern");
        }
        return null;
    }

    private static UnaryOperator<String> getTransformer(String actionId) {
        if (JakartaCodeActionId.ServletPrefixSlashUrlPattern.getId().equals(actionId)) {
            return old -> (!DiagnosticUtils.hasLeadingSlash(old)
                           && !old.startsWith(Constants.EXTENSION_MAPPING_PREFIX)
                           && !old.isEmpty()) ? Constants.FORWARD_SLASH + old : old;
        } else if (JakartaCodeActionId.ServletRemoveFragmentUrlPattern.getId().equals(actionId)) {
            return old -> {
                int idx = old.indexOf(Constants.HASH);
                return idx != -1 ? old.substring(0, idx) : old;
            };
        } else if (JakartaCodeActionId.ServletRemoveQueryStringUrlPattern.getId().equals(actionId)) {
            return old -> {
                int idx = old.indexOf(Constants.QUESTION_MARK);
                return idx != -1 ? old.substring(0, idx) : old;
            };
        } else if (JakartaCodeActionId.ServletReplaceGlobUrlPattern.getId().equals(actionId)) {
            return old -> old.endsWith(Constants.SPRING_GLOB_PATTERN) ? old.substring(0, old.length() - Constants.SPRING_GLOB_PATTERN.length())
                                                                        + Constants.PATH_MAPPING_SUFFIX : old;
        }
        return null;
    }
}
