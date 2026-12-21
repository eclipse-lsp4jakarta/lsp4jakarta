/*******************************************************************************
* Copyright (c) 2023, 2026 IBM Corporation and others.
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
package org.eclipse.lsp4jakarta.snippets;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import org.eclipse.lsp4jakarta.commons.JavaCursorContextKind;
import org.eclipse.lsp4jakarta.commons.JavaCursorContextResult;
import org.eclipse.lsp4jakarta.commons.ProjectLabelInfoEntry;
import org.eclipse.lsp4jakarta.ls.commons.snippets.ISnippetContext;
import org.eclipse.lsp4jakarta.ls.commons.snippets.Snippet;
import org.eclipse.lsp4jakarta.ls.java.JavaTextDocumentSnippetRegistry;
import org.junit.Test;

/**
 * Test for JakartaEE snippet registry.
 **/

public class JakartaSnippetRegistryTest {

    JavaTextDocumentSnippetRegistry registry = new JavaTextDocumentSnippetRegistry();

    @Test
    public void haveJavaSnippets() {
        assertFalse("Tests has no Jakarta Java snippets", registry.getSnippets().isEmpty());
    }

    /**
     * Jakarta Bean Validation snippets - @Email
     */
    @Test
    public void beanValidationSnippetsTest() {
        Optional<Snippet> beanValidationSnippet = findByPrefix("@Email", registry);
        assertTrue("@Email Java snippet is not present in SnippetRegistry", beanValidationSnippet.isPresent());

        Optional<Snippet> constraintAnnotation = findByPrefix("validation_constraint_annotation", registry);
        assertTrue("validation_constraint_annotation Java snippet is not present in SnippetRegistry", beanValidationSnippet.isPresent());

        Optional<Snippet> constraintValidator = findByPrefix("validation_constraint_validator", registry);
        assertTrue("validation_constraint_validator Java snippet is not present in SnippetRegistry", beanValidationSnippet.isPresent());

        snippetsContextTest(beanValidationSnippet, "jakarta.validation.constraints.Email",
                            JavaCursorContextKind.BEFORE_METHOD);
        snippetsContextTest(constraintAnnotation, "jakarta.validation.Constraint",
                            JavaCursorContextKind.IN_EMPTY_FILE);
        snippetsContextTest(constraintValidator, "jakarta.validation.ConstraintValidator",
                            JavaCursorContextKind.IN_EMPTY_FILE);

    }

    /**
     * Jakarta EJB snippets - @MessageDriven, Timer Service (programmatic)
     */
    @Test
    public void ejbSnippetsTest() {
        Optional<Snippet> ejbSnippet = findByPrefix("ejb_messagedriven_bean", registry);
        assertTrue("ejb_messagedriven_bean Java snippet is not present in SnippetRegistry", ejbSnippet.isPresent());

        Optional<Snippet> ejbTimerProgrammaticSnippet = findByPrefix("ejb_timer_programmatic", registry);
        assertTrue("ejb_timer_programmatic Java snippet is not present in SnippetRegistry", ejbTimerProgrammaticSnippet.isPresent());

        snippetsContextTest(ejbSnippet, "jakarta.jms.MessageListener",
                            JavaCursorContextKind.IN_EMPTY_FILE);
        snippetsContextTest(ejbTimerProgrammaticSnippet, "jakarta.ejb.TimerService",
                            JavaCursorContextKind.IN_EMPTY_FILE);

    }

    /**
     * Jakarta Persistence snippets. - persist_context, persist_context_extended,
     * persist_context_extended_unsync, persist_entity, persist_named_entitygraph,
     * persist_entity_listener, persist_named_query.
     */
    @Test
    public void persistenceSnippetsTest() {
        Optional<Snippet> persistContextSnippet = findByPrefix("persist_context", registry);
        assertTrue("persist_context Java snippet is not present in SnippetRegistry", persistContextSnippet.isPresent());

        Optional<Snippet> persistContextExtendedSnippet = findByPrefix("persist_context_extended", registry);
        assertTrue("persist_context_extended Java snippet is not present in SnippetRegistry",
                   persistContextExtendedSnippet.isPresent());

        Optional<Snippet> persistContextExtendedunsyncSnippet = findByPrefix("persist_context_extended_unsync",
                                                                             registry);
        assertTrue("persist_context_extended_unsync Java snippet is not present in SnippetRegistry",
                   persistContextExtendedunsyncSnippet.isPresent());

        Optional<Snippet> persistEntitySnippet = findByPrefix("persist_entity", registry);
        assertTrue("persist_entity Java snippet is not present in SnippetRegistry", persistEntitySnippet.isPresent());

        Optional<Snippet> persistNamedEntityGraphSnippet = findByPrefix("persist_named_entitygraph", registry);
        assertTrue("persist_named_entitygraph Java snippet is not present in SnippetRegistry", persistNamedEntityGraphSnippet.isPresent());

        Optional<Snippet> persistEntityListener = findByPrefix("persist_entity_listener", registry);
        assertTrue("persist_entity_listener Java snippet is not present in SnippetRegistry", persistEntityListener.isPresent());

        Optional<Snippet> persistNamedQuerySnippet = findByPrefix("persist_named_query", registry);
        assertTrue("persist_named_query Java snippet is not present in SnippetRegistry", persistNamedQuerySnippet.isPresent());

        snippetsContextTest(persistContextSnippet, "jakarta.persistence.PersistenceContextType",
                            JavaCursorContextKind.BEFORE_METHOD);
        snippetsContextTest(persistContextExtendedSnippet, "jakarta.persistence.PersistenceContextType",
                            JavaCursorContextKind.BEFORE_METHOD);
        snippetsContextTest(persistContextExtendedunsyncSnippet, "jakarta.persistence.PersistenceContextType",
                            JavaCursorContextKind.BEFORE_METHOD);
        snippetsContextTest(persistEntitySnippet, "jakarta.persistence.Entity", JavaCursorContextKind.IN_EMPTY_FILE);
        snippetsContextTest(persistNamedEntityGraphSnippet, "jakarta.persistence.NamedEntityGraph", JavaCursorContextKind.BEFORE_CLASS);
        snippetsContextTest(persistEntityListener, "jakarta.persistence.EntityListeners", JavaCursorContextKind.IN_EMPTY_FILE);
        snippetsContextTest(persistNamedQuerySnippet, "jakarta.persistence.NamedQuery", JavaCursorContextKind.BEFORE_CLASS);

    }

    /**
     * Jakarta RESTful Web Services snippets - jakarta_rest_class, jakarta_rest_get
     * rest_post, rest_put, rest_delete, rest_head
     */
    @Test
    public void restfulWebServicesSnippetsPrefixTest() {
        Optional<Snippet> restClassSnippet = findByPrefix("jakarta_rest_class", registry);
        assertTrue("jakarta_rest_class Java snippet is not present in SnippetRegistry", restClassSnippet.isPresent());

        Optional<Snippet> restGetSnippet = findByPrefix("jakarta_rest_get", registry);
        assertTrue("jakarta_rest_get Java snippet is not present in SnippetRegistry", restGetSnippet.isPresent());

        Optional<Snippet> restPostSnippet = findByPrefix("rest_post", registry);
        assertTrue("rest_post Java snippet is not present in SnippetRegistry", restPostSnippet.isPresent());

        Optional<Snippet> restPutSnippet = findByPrefix("rest_put", registry);
        assertTrue("rest_put Java snippet is not present in SnippetRegistry", restPutSnippet.isPresent());

        Optional<Snippet> restDeleteSnippet = findByPrefix("rest_delete", registry);
        assertTrue("rest_delete Java snippet is not present in SnippetRegistry", restDeleteSnippet.isPresent());

        Optional<Snippet> restHeadSnippet = findByPrefix("rest_head", registry);
        assertTrue("rest_head Java snippet is not present in SnippetRegistry", restHeadSnippet.isPresent());

        snippetsContextTest(restClassSnippet, "jakarta.ws.rs.GET", JavaCursorContextKind.IN_EMPTY_FILE);
        snippetsContextTest(restGetSnippet, "jakarta.ws.rs.GET", JavaCursorContextKind.NONE);
        snippetsContextTest(restGetSnippet, "jakarta.ws.rs.GET", JavaCursorContextKind.BEFORE_METHOD);
        snippetsContextTest(restPostSnippet, "jakarta.ws.rs.POST", JavaCursorContextKind.BEFORE_METHOD);
        snippetsContextTest(restPutSnippet, "jakarta.ws.rs.PUT", JavaCursorContextKind.BEFORE_METHOD);
        snippetsContextTest(restDeleteSnippet, "jakarta.ws.rs.DELETE", JavaCursorContextKind.BEFORE_METHOD);
        snippetsContextTest(restHeadSnippet, "jakarta.ws.rs.HEAD", JavaCursorContextKind.BEFORE_METHOD);

    }

    /**
     * Jakarta RESTful Web Services RestClient snippets - rest_client_class,
     * rest_client_simple, rest_client_get, rest_client_post
     */
    @Test
    public void restfulWebServicesRestClientSnippetsTest() {
        Optional<Snippet> restClientClassSnippet = findByPrefix("rest_client_class", registry);
        assertTrue("rest_client_class Java snippet is not present in SnippetRegistry", restClientClassSnippet.isPresent());

        snippetsContextTest(restClientClassSnippet, "jakarta.ws.rs.client.Client", JavaCursorContextKind.IN_EMPTY_FILE);
    }

    /**
     * Jakarta Servlet snippets - servlet_generic, servlet_doget
     * servlet_dopost, servlet_webfilter, servlet_security
     */
    @Test
    public void ServletSnippetsTest() {
        Optional<Snippet> servletGenericSnippet = findByPrefix("servlet_generic", registry);
        assertTrue("servlet_generic Java snippet is not present in SnippetRegistry", servletGenericSnippet.isPresent());

        Optional<Snippet> servletDoGetSnippet = findByPrefix("servlet_doget", registry);
        assertTrue("servlet_doget Java snippet is not present in SnippetRegistry", servletDoGetSnippet.isPresent());

        Optional<Snippet> servletDoPostSnippet = findByPrefix("servlet_dopost", registry);
        assertTrue("servlet_dopost Java snippet is not present in SnippetRegistry", servletDoPostSnippet.isPresent());

        Optional<Snippet> servletWebFilterSnippet = findByPrefix("servlet_webfilter", registry);
        assertTrue("servlet_webfilter Java snippet is not present in SnippetRegistry",
                   servletWebFilterSnippet.isPresent());
        Optional<Snippet> servletMultipartConfigSnippet = findByPrefix("servlet_multipartconfig", registry);
        assertTrue("servlet_multipartconfig Java snippet is not present in SnippetRegistry",
                   servletMultipartConfigSnippet.isPresent());
        Optional<Snippet> servletWebListenerSnippet = findByPrefix("servlet_weblistener", registry);
        assertTrue("servlet_weblistener Java snippet is not present in SnippetRegistry",
                   servletWebListenerSnippet.isPresent());
        Optional<Snippet> servletServletSecuritySnippet = findByPrefix("servlet_security", registry);
        assertTrue("servletsecurity Java snippet is not present in SnippetRegistry",
                   servletServletSecuritySnippet.isPresent());
        Optional<Snippet> servletConnectionSnippet = findByPrefix("servlet_connection", registry);
        assertTrue("servlet_connection Java snippet is not present in SnippetRegistry",
                   servletConnectionSnippet.isPresent());

        snippetsContextTest(servletGenericSnippet, "jakarta.servlet.GenericServlet",
                            JavaCursorContextKind.IN_EMPTY_FILE);
        snippetsContextTest(servletDoGetSnippet, "jakarta.servlet.http.HttpServlet",
                            JavaCursorContextKind.IN_EMPTY_FILE);
        snippetsContextTest(servletDoPostSnippet, "jakarta.servlet.http.HttpServlet",
                            JavaCursorContextKind.IN_EMPTY_FILE);
        snippetsContextTest(servletWebFilterSnippet, "jakarta.servlet.Filter", JavaCursorContextKind.IN_EMPTY_FILE);
        snippetsContextTest(servletMultipartConfigSnippet, "jakarta.servlet.http.HttpServlet", JavaCursorContextKind.IN_EMPTY_FILE);
        snippetsContextTest(servletWebListenerSnippet, "jakarta.servlet.ServletContextListener", JavaCursorContextKind.IN_EMPTY_FILE);
        snippetsContextTest(servletServletSecuritySnippet, "jakarta.servlet.http.HttpServlet", JavaCursorContextKind.IN_EMPTY_FILE);
        snippetsContextTest(servletConnectionSnippet, "jakarta.servlet.ServletConnection", JavaCursorContextKind.BEFORE_METHOD);
    }

    /**
     * Jakarta Servlet - DataSourceDefinition snippet
     */
    @Test
    public void dataSourceDefinitionSnippetTest() {
        Optional<Snippet> dataSourceSnippet = findByPrefix("servlet_datasource_definition", registry);
        assertTrue("servlet_datasource_definition Java snippet is not present in SnippetRegistry",
                   dataSourceSnippet.isPresent());

        snippetsContextTest(dataSourceSnippet, "jakarta.annotation.sql.DataSourceDefinition",
                            JavaCursorContextKind.IN_EMPTY_FILE);
    }

    /**
     * Jakarta Transactions snippets - tx_user_inject,
     * tx_user_jndi, @ Transactional
     */
    @Test
    public void TransactionsSnippetsTest() {
        Optional<Snippet> txUserInjectSnippet = findByPrefix("tx_user_inject", registry);
        assertTrue("tx_user_inject Java snippet is not present in SnippetRegistry", txUserInjectSnippet.isPresent());

        Optional<Snippet> txUserJndiSnippet = findByPrefix("tx_user_jndi", registry);
        assertTrue("tx_user_jndi Java snippet is not present in SnippetRegistry", txUserJndiSnippet.isPresent());

        Optional<Snippet> transactionalSnippet = findByPrefix("@Transactional", registry);
        assertTrue("@Transactional Java snippet is not present in SnippetRegistry", transactionalSnippet.isPresent());

        snippetsContextTest(txUserInjectSnippet, "jakarta.transaction.UserTransaction",
                            JavaCursorContextKind.BEFORE_METHOD);
        snippetsContextTest(txUserJndiSnippet, "jakarta.transaction.UserTransaction",
                            JavaCursorContextKind.BEFORE_METHOD);
        snippetsContextTest(transactionalSnippet, "jakarta.transaction.Transactional",
                            JavaCursorContextKind.IN_METHOD_ANNOTATIONS);

    }

    @Test
    public void websocketSnippetsTest() {
        Optional<Snippet> wsServerSnippet = findByPrefix("websocket_server_endpoint", registry);
        Optional<Snippet> wsClientSnippet = findByPrefix("websocket_client_endpoint", registry);
        Optional<Snippet> wsProgrammaticSnippet = findByPrefix("websocket_programmatic_endpoint", registry);

        assertTrue("server_endpoint Java snippet is not present in SnippetRegistry", wsServerSnippet.isPresent());
        assertTrue("client_endpoint Java snippet is not present in SnippetRegistry", wsClientSnippet.isPresent());
        assertTrue("programmatic_endpoint Java snippet is not present in SnippetRegistry", wsProgrammaticSnippet.isPresent());

        snippetsContextTest(wsServerSnippet, "jakarta.websocket.server.ServerEndpoint",
                            JavaCursorContextKind.IN_EMPTY_FILE);
        snippetsContextTest(wsClientSnippet, "jakarta.websocket.ClientEndpoint",
                            JavaCursorContextKind.IN_EMPTY_FILE);
        snippetsContextTest(wsProgrammaticSnippet, "jakarta.websocket.Endpoint",
                            JavaCursorContextKind.IN_EMPTY_FILE);

    }

    /**
     * Jakarta Interceptor snippet test - interceptor_class
     */
    @Test
    public void InterceptorSnippetsTest() {
        Optional<Snippet> interceptorAnnotationSnippet = findByPrefix("interceptor_class", registry);
        assertTrue("interceptor_class Java snippet is not present in SnippetRegistry", interceptorAnnotationSnippet.isPresent());

        snippetsContextTest(interceptorAnnotationSnippet, "jakarta.interceptor.Interceptor",
                            JavaCursorContextKind.IN_EMPTY_FILE);
    }

    /**
     * Jakarta binding snippets test case- @Qualifier, @Scope
     */
    @Test
    public void DISnippetsTest() {
        Optional<Snippet> diQualifierAnnotationSnippet = findByPrefix("di_qualifier", registry);
        Optional<Snippet> diScopeAnnotationSnippet = findByPrefix("di_scope_annotation", registry);

        assertTrue("di_qualifier Java snippet is not present in SnippetRegistry", diQualifierAnnotationSnippet.isPresent());
        assertTrue("di_scope_annotation Java snippet is not present in SnippetRegistry", diScopeAnnotationSnippet.isPresent());

        snippetsContextTest(diQualifierAnnotationSnippet, "jakarta.inject.Qualifier",
                            JavaCursorContextKind.IN_EMPTY_FILE);
        snippetsContextTest(diScopeAnnotationSnippet, "jakarta.inject.Scope",
                            JavaCursorContextKind.IN_EMPTY_FILE);
    }

    /**
     * Jakarta Faces snippet test - faces_behavior, faces_flowscoped, faces_views
     */
    @Test
    public void FacesSnippetsTest() {
        Optional<Snippet> facesBehaviorSnippet = findByPrefix("faces_behavior", registry);
        assertTrue("faces_behavior Java snippet is not present in SnippetRegistry", facesBehaviorSnippet.isPresent());

        Optional<Snippet> facesFlowScopedSnippet = findByPrefix("faces_flowscoped", registry);
        assertTrue("faces_flowscoped Java snippet is not present in SnippetRegistry", facesFlowScopedSnippet.isPresent());

        Optional<Snippet> facesViewsSnippet = findByPrefix("faces_view", registry);
        assertTrue("faces_view Java snippet is not present in SnippetRegistry", facesViewsSnippet.isPresent());

        snippetsContextTest(facesBehaviorSnippet, "jakarta.faces.component.behavior.ClientBehaviorBase",
                            JavaCursorContextKind.IN_EMPTY_FILE);
        snippetsContextTest(facesFlowScopedSnippet, "jakarta.faces.flow.FlowScoped",
                            JavaCursorContextKind.IN_EMPTY_FILE);
        snippetsContextTest(facesViewsSnippet, "jakarta.faces.view.facelets.Facelet",
                            JavaCursorContextKind.IN_EMPTY_FILE);
    }

    /**
     * Snippets tagged with minVersion 9 apply to EE 9, 10 and 11 projects.
     */
    @Test
    public void snippetSupportsLaterVersionsThanMinVersionTest() {
        Snippet servletSnippet = findByPrefix("servlet_generic", registry).get();
        assertTrue("servlet_generic should support EE 9", servletSnippet.supportsVersion("9"));
        assertTrue("servlet_generic should support EE 10", servletSnippet.supportsVersion("10"));
        assertTrue("servlet_generic should support EE 11", servletSnippet.supportsVersion("11"));
    }

    /**
     * faces_view needs Faces 4.1 (EE 11), so it is only offered from EE 11.
     */
    @Test
    public void snippetNotSupportedBeforeMinVersionTest() {
        Snippet facesViewSnippet = findByPrefix("faces_view", registry).get();
        assertFalse("faces_view should not be offered in EE 9", facesViewSnippet.supportsVersion("9"));
        assertFalse("faces_view should not be offered in EE 10", facesViewSnippet.supportsVersion("10"));
        assertTrue("faces_view should be offered in EE 11", facesViewSnippet.supportsVersion("11"));
    }

    @Test
    public void snippetMaxVersionAndNoRestrictionTest() {
        Snippet snippet = new Snippet();
        assertTrue("A snippet without version bounds supports all versions", snippet.supportsVersion("9"));

        snippet.setMinVersion(10);
        snippet.setMaxVersion(10);
        assertFalse(snippet.supportsVersion("9"));
        assertTrue(snippet.supportsVersion("10"));
        assertFalse("maxVersion 10 excludes EE 11", snippet.supportsVersion("11"));
    }

    // Verify whether the snippet is present in the registry.
    private static Optional<Snippet> findByPrefix(String prefix, JavaTextDocumentSnippetRegistry registry) {
        return registry.getSnippets().stream().filter(snippet -> snippet.getPrefixes().contains(prefix)).findFirst();
    }

    // Verify whether the snippet context is present in the registry.
    private void snippetsContextTest(Optional<Snippet> snippet, String contextType,
                                     JavaCursorContextKind javaCursorContextKind) {

        ISnippetContext<?> context = snippet.get().getContext();
        assertNotNull(snippet.get().getPrefixes() + " snippet context is null", context);
        assertTrue(snippet.get().getPrefixes() + " snippet context is not a Java context",
                   context instanceof SnippetContextForJava);

        ProjectLabelInfoEntry projectInfo = new ProjectLabelInfoEntry("", null, new ArrayList<>(), Collections.emptyList());
        boolean match = ((SnippetContextForJava) context).isMatch(context(projectInfo, javaCursorContextKind));
        assertFalse("Project should not have " + contextType + " type", match);

        ProjectLabelInfoEntry projectInfo1 = new ProjectLabelInfoEntry("", null, Arrays.asList(contextType), Collections.emptyList());
        boolean match1 = ((SnippetContextForJava) context).isMatch(context(projectInfo1, javaCursorContextKind,
                                                                           snippet.get().getPrefixes().isEmpty() ? "" : snippet.get().getPrefixes().get(0)));
        if (javaCursorContextKind.getValue() == 10) {
            assertFalse("Project should not have " + contextType + " type", match);
        } else {
            assertTrue("Project has no " + contextType + " type", match1);
        }

    }

    private static JavaSnippetCompletionContext context(ProjectLabelInfoEntry projectInfo,
                                                        JavaCursorContextKind javaCursorContext) {
        return context(projectInfo, javaCursorContext, "");
    }

    private static JavaSnippetCompletionContext context(ProjectLabelInfoEntry projectInfo,
                                                        JavaCursorContextKind javaCursorContext, String prefix) {
        return new JavaSnippetCompletionContext(projectInfo, new JavaCursorContextResult(javaCursorContext, prefix));
    }
}
