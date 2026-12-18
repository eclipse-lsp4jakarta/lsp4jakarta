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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.eclipse.lsp4jakarta.commons.JakartaVersionNotificationParams;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class JakartaProjectVersionManagerTest {

    private static final List<JakartaVersion> DETECTED = Arrays.asList(JakartaVersion.EE_10, JakartaVersion.EE_9, JakartaVersion.EE_11);

    private static final String FILE_URI = "file:///project/A.java";

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private String project() throws IOException {
        Path project = tmp.newFolder("project").toPath();
        return project.toString();
    }

    private CountDownLatch resolvedLatch;
    private final List<String> resolved = new CopyOnWriteArrayList<>();
    private final List<JakartaVersionNotificationParams> notifications = new CopyOnWriteArrayList<>();
    private final AtomicInteger prompts = new AtomicInteger();

    private JakartaProjectVersionManager getManager(CompletableFuture<String> answer, boolean selectorSupported) {
        return getManager(answer, selectorSupported, DETECTED);
    }

    private JakartaProjectVersionManager getManager(CompletableFuture<String> answer, boolean selectorSupported, List<JakartaVersion> detected) {
        resolvedLatch = new CountDownLatch(1);
        return new JakartaProjectVersionManager(params -> {
            prompts.incrementAndGet();
            return answer;
        }, () -> selectorSupported, notifications::add, uri -> {
            resolved.add(uri);
            resolvedLatch.countDown();
        }, (projectUri, fileUri) -> CompletableFuture.completedFuture(detected));
    }

    @Test
    public void resolveWithMultipleVersionsAppliesDefaultAndNotifiesWithoutPrompt() throws Exception {
        String project = project();
        JakartaProjectVersionManager manager = getManager(CompletableFuture.completedFuture(JakartaVersion.EE_10.getLabel()), true);

        assertFalse(manager.isVersionAvailable(project));
        manager.resolve(project, FILE_URI);
        assertTrue(resolvedLatch.await(5, TimeUnit.SECONDS));

        VersionData data = manager.getVersionData(project);
        assertNotNull(data);
        assertEquals(JakartaVersion.EE_11.getLabel(), data.getVersion());
        assertEquals(SelectionMode.DEFAULT, data.getSelectionMode());
        assertEquals(Collections.singletonList(project), resolved);
        assertEquals(0, prompts.get());

        assertEquals(1, notifications.size());
        JakartaVersionNotificationParams notification = notifications.get(0);
        assertEquals(project, notification.getProjectUri());
        assertEquals(JakartaVersion.EE_11.getLabel(), notification.getSelectedVersion());
        assertEquals(Arrays.asList("Jakarta EE 10", "Jakarta EE 9", "Jakarta EE 11"), notification.getAvailableVersions());
        assertEquals("Multiple Jakarta EE versions were detected. The default version has been applied. Use the reset Jakarta version action to select a different version.",
                     notification.getMessage());
        manager.shutdown();
    }

    @Test
    public void resolveWithSingleVersionAppliesItWithoutNotification() throws Exception {
        String project = project();
        JakartaProjectVersionManager manager = getManager(new CompletableFuture<>(), true, Collections.singletonList(JakartaVersion.EE_10));

        manager.resolve(project, FILE_URI);
        assertTrue(resolvedLatch.await(5, TimeUnit.SECONDS));

        VersionData data = manager.getVersionData(project);
        assertNotNull(data);
        assertEquals(JakartaVersion.EE_10.getLabel(), data.getVersion());
        assertEquals(SelectionMode.SINGLE_VERSION, data.getSelectionMode());
        assertEquals(0, prompts.get());
        assertTrue(notifications.isEmpty());
        manager.shutdown();
    }

    @Test
    public void resetWithMultipleVersionsPromptsAndAppliesUserSelection() throws Exception {
        String project = project();
        JakartaProjectVersionManager manager = getManager(CompletableFuture.completedFuture(JakartaVersion.EE_10.getLabel()), true);

        manager.reset(project);
        assertTrue(resolvedLatch.await(5, TimeUnit.SECONDS));

        VersionData data = manager.getVersionData(project);
        assertNotNull(data);
        assertEquals(JakartaVersion.EE_10.getLabel(), data.getVersion());
        assertEquals(SelectionMode.USER_SELECTED, data.getSelectionMode());
        assertEquals(1, prompts.get());
        assertTrue(notifications.isEmpty());
        manager.shutdown();
    }

    @Test
    public void resetWithCancelledSelectionAppliesDefaultVersion() throws Exception {
        String project = project();
        JakartaProjectVersionManager manager = getManager(CompletableFuture.completedFuture(null), true);

        manager.reset(project);
        assertTrue(resolvedLatch.await(5, TimeUnit.SECONDS));

        VersionData data = manager.getVersionData(project);
        assertNotNull(data);
        assertEquals(JakartaVersion.EE_11.getLabel(), data.getVersion());
        assertEquals(SelectionMode.DEFAULT, data.getSelectionMode());
        assertEquals(1, prompts.get());
        manager.shutdown();
    }

    @Test
    public void resetWithSingleVersionAppliesItAndNotifiesWithoutPrompt() throws Exception {
        String project = project();
        JakartaProjectVersionManager manager = getManager(new CompletableFuture<>(), true, Collections.singletonList(JakartaVersion.EE_10));

        manager.reset(project);
        assertTrue(resolvedLatch.await(5, TimeUnit.SECONDS));

        VersionData data = manager.getVersionData(project);
        assertNotNull(data);
        assertEquals(JakartaVersion.EE_10.getLabel(), data.getVersion());
        assertEquals(SelectionMode.SINGLE_VERSION, data.getSelectionMode());
        assertEquals(0, prompts.get());
        assertEquals(1, notifications.size());
        assertEquals(JakartaVersion.EE_10.getLabel(), notifications.get(0).getSelectedVersion());
        assertEquals(Collections.singletonList("Jakarta EE 10"), notifications.get(0).getAvailableVersions());
        manager.shutdown();
    }

    @Test
    public void resolveWithClientWithoutSelectorAppliesDefaultVersionWithoutNotification() throws Exception {
        String project = project();
        JakartaProjectVersionManager manager = getManager(new CompletableFuture<>(), false);

        manager.resolve(project, FILE_URI);
        assertTrue(resolvedLatch.await(5, TimeUnit.SECONDS));

        VersionData data = manager.getVersionData(project);
        assertNotNull(data);
        assertEquals(JakartaVersion.EE_11.getLabel(), data.getVersion());
        assertEquals(SelectionMode.DEFAULT, data.getSelectionMode());
        assertEquals(0, prompts.get());
        assertTrue(notifications.isEmpty());
        manager.shutdown();
    }

    @Test
    public void defaultIsHighestDetectedVersion() {
        assertEquals(JakartaVersion.EE_11.getLabel(), JakartaProjectVersionManager.selectDefaultVersion(DETECTED, "highest"));
    }

    @Test
    public void lowestStrategyPicksLowestDetectedVersion() {
        assertEquals(JakartaVersion.EE_9.getLabel(), JakartaProjectVersionManager.selectDefaultVersion(DETECTED, "lowest"));
    }

    @Test
    public void unknownStrategyPicksHighestDetectedVersion() {
        assertEquals(JakartaVersion.EE_11.getLabel(), JakartaProjectVersionManager.selectDefaultVersion(DETECTED, "other"));
    }

    @Test
    public void nothingDetectedFallsBackToEe9() {
        assertEquals(JakartaVersion.EE_9.getLabel(), JakartaProjectVersionManager.selectDefaultVersion(Collections.emptyList(), "highest"));
    }
}
