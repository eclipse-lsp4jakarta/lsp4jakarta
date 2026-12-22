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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;
import java.util.stream.Collectors;

import org.eclipse.lsp4j.ClientCapabilities;
import org.eclipse.lsp4j.DidOpenTextDocumentParams;
import org.eclipse.lsp4j.DidSaveTextDocumentParams;
import org.eclipse.lsp4j.HoverCapabilities;
import org.eclipse.lsp4j.TextDocumentClientCapabilities;
import org.eclipse.lsp4j.TextDocumentIdentifier;
import org.eclipse.lsp4j.TextDocumentItem;
import org.eclipse.lsp4jakarta.commons.JakartaJavaDiagnosticsParams;
import org.eclipse.lsp4jakarta.commons.JakartaJavaProjectLabelsParams;
import org.eclipse.lsp4jakarta.commons.ProjectLabelInfoEntry;
import org.eclipse.lsp4jakarta.ls.JakartaLanguageServer;
import org.eclipse.lsp4jakarta.ls.JakartaTextDocumentService;
import org.eclipse.lsp4jakarta.ls.api.JakartaLanguageClientAPI;
import org.eclipse.lsp4jakarta.ls.commons.client.ExtendedClientCapabilities;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * Tests that the diagnostics requests sent on save and on version reset are
 * grouped by project, so that each project is validated with its own Jakarta EE version.
 */
public class JakartaTextDocumentServiceVersionTest {

    private static final String EE_9 = JakartaVersion.EE_9.getLabel();
    private static final String EE_10 = JakartaVersion.EE_10.getLabel();
    private static final String EE_11 = JakartaVersion.EE_11.getLabel();

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private final List<JakartaJavaDiagnosticsParams> diagnosticsCalls = new CopyOnWriteArrayList<>();
    // project URI by file URI, answered by the client stub
    private final Map<String, String> projectOfFile = new ConcurrentHashMap<>();
    // versions the client stub detects on the classpath of a project, by project URI
    private final Map<String, List<JakartaVersion>> detectedVersions = new ConcurrentHashMap<>();

    private JakartaLanguageServer server;
    private JakartaTextDocumentService service;

    private String projectA;
    private String projectB;

    @Before
    public void setUp() throws IOException {
        projectA = tmp.newFolder("projectA").toString();
        projectB = tmp.newFolder("projectB").toString();

        // the versions are already stored, so no classpath analysis is needed on open
        store(projectA, EE_10);
        store(projectB, EE_11);

        server = new JakartaLanguageServer();
        server.setLanguageClient(createClient());
        service = (JakartaTextDocumentService) server.getTextDocumentService();

        // the hover capabilities are read when diagnostics are requested
        TextDocumentClientCapabilities textDocument = new TextDocumentClientCapabilities();
        textDocument.setHover(new HoverCapabilities());
        ClientCapabilities capabilities = new ClientCapabilities();
        capabilities.setTextDocument(textDocument);
        service.updateClientCapabilities(capabilities, new ExtendedClientCapabilities());
    }

    @Test
    public void didSaveValidatesEachProjectWithItsOwnVersion() throws Exception {
        open("file:///a/A1.java", projectA);
        open("file:///a/A2.java", projectA);
        open("file:///b/B1.java", projectB);
        awaitDiagnosticsCalls(3);
        diagnosticsCalls.clear();

        service.didSave(new DidSaveTextDocumentParams(new TextDocumentIdentifier("file:///a/A1.java")));

        // one request per project
        assertEquals(2, diagnosticsCalls.size());

        JakartaJavaDiagnosticsParams callA = callWithVersion(EE_10);
        assertEquals(Arrays.asList("file:///a/A1.java", "file:///a/A2.java"), sorted(callA.getUris()));
        assertEquals(Arrays.asList(EE_10), callA.getSettings().getAvailableVersions());

        JakartaJavaDiagnosticsParams callB = callWithVersion(EE_11);
        assertEquals(Arrays.asList("file:///b/B1.java"), callB.getUris());
    }

    @Test
    public void didSaveWithOneProjectSendsOneRequest() throws Exception {
        open("file:///a/A1.java", projectA);
        open("file:///a/A2.java", projectA);
        awaitDiagnosticsCalls(2);
        diagnosticsCalls.clear();

        service.didSave(new DidSaveTextDocumentParams(new TextDocumentIdentifier("file:///a/A1.java")));

        assertEquals(1, diagnosticsCalls.size());
        JakartaJavaDiagnosticsParams call = diagnosticsCalls.get(0);
        assertEquals(EE_10, call.getSettings().getSelectedVersion());
        assertEquals(Arrays.asList("file:///a/A1.java", "file:///a/A2.java"), sorted(call.getUris()));
    }

    @Test
    public void didSaveWithoutOpenDocumentsSendsNothing() {
        service.didSave(new DidSaveTextDocumentParams(new TextDocumentIdentifier("file:///a/A1.java")));

        assertTrue(diagnosticsCalls.isEmpty());
    }

    @Test
    public void resetRevalidatesOnlyTheFilesOfThatProject() throws Exception {
        open("file:///a/A1.java", projectA);
        open("file:///a/A2.java", projectA);
        open("file:///b/B1.java", projectB);
        awaitDiagnosticsCalls(3);
        diagnosticsCalls.clear();

        // after the reset the client detects a single version for project A
        detectedVersions.put(projectA, Arrays.asList(JakartaVersion.EE_9));

        server.resetJakartaVersion(projectA);
        awaitDiagnosticsCalls(1);
        // give a wrongly sent second request the time to arrive
        TimeUnit.MILLISECONDS.sleep(300);

        assertEquals(1, diagnosticsCalls.size());
        JakartaJavaDiagnosticsParams call = diagnosticsCalls.get(0);
        assertEquals(EE_9, call.getSettings().getSelectedVersion());
        assertEquals(Arrays.asList("file:///a/A1.java", "file:///a/A2.java"), sorted(call.getUris()));
    }

    private JakartaJavaDiagnosticsParams callWithVersion(String version) {
        List<JakartaJavaDiagnosticsParams> calls = diagnosticsCalls.stream().filter(c -> version.equals(c.getSettings().getSelectedVersion())).collect(Collectors.toList());
        assertEquals("Expected one diagnostics request with version " + version, 1, calls.size());
        return calls.get(0);
    }

    private static List<String> sorted(List<String> uris) {
        return uris.stream().sorted().collect(Collectors.toList());
    }

    private void open(String fileUri, String projectUri) {
        projectOfFile.put(fileUri, projectUri);
        service.didOpen(new DidOpenTextDocumentParams(new TextDocumentItem(fileUri, "java", 1, "class A {}")));
    }

    private void store(String projectUri, String version) {
        VersionData data = new VersionData(version, SelectionMode.USER_SELECTED, Arrays.asList(version));
        assertTrue(JakartaVersionFileStore.writeVersion(projectUri, data));
    }

    private void awaitDiagnosticsCalls(int expected) throws InterruptedException {
        waitFor(() -> diagnosticsCalls.size() >= expected);
        assertTrue("Expected at least " + expected + " diagnostics requests but got " + diagnosticsCalls.size(), diagnosticsCalls.size() >= expected);
    }

    private static void waitFor(BooleanSupplier condition) throws InterruptedException {
        long end = System.currentTimeMillis() + 5000;
        while (!condition.getAsBoolean() && System.currentTimeMillis() < end) {
            TimeUnit.MILLISECONDS.sleep(20);
        }
    }

    /**
     * A client that answers the project labels and diagnostics requests and records the
     * diagnostics requests. Everything else is ignored.
     */
    private JakartaLanguageClientAPI createClient() {
        return (JakartaLanguageClientAPI) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] { JakartaLanguageClientAPI.class }, (proxy, method, args) -> {
            switch (method.getName()) {
                case "getJavaProjectLabels":
                    return CompletableFuture.completedFuture(projectLabels((JakartaJavaProjectLabelsParams) args[0]));
                case "getJavaDiagnostics":
                    diagnosticsCalls.add((JakartaJavaDiagnosticsParams) args[0]);
                    return CompletableFuture.completedFuture(Collections.emptyList());
                default:
                    return method.getReturnType() == CompletableFuture.class ? CompletableFuture.completedFuture(null) : null;
            }
        });
    }

    private ProjectLabelInfoEntry projectLabels(JakartaJavaProjectLabelsParams params) {
        String projectUri = params.getUri() != null ? projectOfFile.get(params.getUri()) : params.getProjectUri();
        assertNotNull("Unknown project for " + params.getUri(), projectUri);
        List<JakartaVersion> versions = detectedVersions.getOrDefault(projectUri, Collections.emptyList());
        return new ProjectLabelInfoEntry(projectUri, projectUri, Arrays.asList("jakarta"), versions);
    }
}
