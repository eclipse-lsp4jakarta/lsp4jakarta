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

import java.io.IOException;
import java.io.InputStream;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import org.eclipse.lsp4jakarta.commons.JakartaVersionNotificationParams;

/**
 * Manages the Jakarta EE version of each project.
 * <p>
 * It keeps the selected versions in memory, persists them through
 * {@link JakartaVersionFileStore} and, on reset, asks the client to choose a
 * version when the project supports several. All operations on a project are
 * serialized with a per-project lock.
 * </p>
 * <p>
 * A project's version is resolved in this order: memory cache, version file,
 * detection. When the version is resolved by {@link #resolve(String, String)}
 * the user is never prompted: the single detected version, or the default
 * version when several are detected, is applied and, if the client supports
 * version selection, the client is notified of the latter. Only
 * {@link #reset(String)} prompts the user, when several versions are
 * detected. If the user cancels that selection, the default version is applied.
 * </p>
 */
public class JakartaProjectVersionManager {

    private static final Logger LOGGER = Logger.getLogger(JakartaProjectVersionManager.class.getName());

    private static final String MULTIPLE_VERSIONS_MESSAGE = "Multiple Jakarta EE versions were detected. The default version has been applied. Use the reset Jakarta version action to select a different version.";
    private static final String SINGLE_VERSION_MESSAGE = "Only one Jakarta EE version was detected. It has been applied.";

    private static final String DEFAULT_VERSION_PROPERTY_KEY = "jakarta.default.version";
    private static final String LOWEST = "lowest";
    private static final String HIGHEST = "highest";
    private static final String DEFAULT_VERSION_STRATEGY = loadDefaultVersionStrategy();

    private final Map<String, VersionData> projectVersions = new ConcurrentHashMap<>();
    // Version selection prompts waiting for the user's answer, by project
    private final Map<String, CompletableFuture<String>> activeVersionRequests = new ConcurrentHashMap<>();
    private final Map<String, Object> projectLocks = new ConcurrentHashMap<>();

    private final Function<Map<String, Object>, CompletableFuture<String>> versionSelector;
    private final BooleanSupplier versionSelectorSupported;
    private final Consumer<JakartaVersionNotificationParams> versionNotifier;
    private final Consumer<String> onVersionResolved;
    private final BiFunction<String, String, CompletableFuture<List<JakartaVersion>>> versionDetector;

    /**
     * Creates a version manager.
     *
     * @param versionSelector sends the version selection request to the client and returns the chosen version
     * @param versionSelectorSupported tells whether the client is able to let the user select a version
     * @param versionNotifier sends a notification to the client when a version was applied without asking the user
     * @param onVersionResolved called with the project URI each time a version is set asynchronously
     * @param versionDetector analyzes the classpath of the project and returns the detected Jakarta versions.
     *            It receives the project URI and the URI of a Java file of the project, which is null
     *            when no file is available (reset)
     */
    public JakartaProjectVersionManager(Function<Map<String, Object>, CompletableFuture<String>> versionSelector,
                                        BooleanSupplier versionSelectorSupported,
                                        Consumer<JakartaVersionNotificationParams> versionNotifier,
                                        Consumer<String> onVersionResolved,
                                        BiFunction<String, String, CompletableFuture<List<JakartaVersion>>> versionDetector) {
        this.versionSelector = versionSelector;
        this.versionSelectorSupported = versionSelectorSupported;
        this.versionNotifier = versionNotifier;
        this.onVersionResolved = onVersionResolved;
        this.versionDetector = versionDetector;
    }

    /**
     * Returns the cached version data of a project.
     *
     * @param projectUri the project URI, may be null
     * @return the version data, or null if the project has none or the URI is null
     */
    public VersionData getVersionData(String projectUri) {
        return projectUri == null ? null : projectVersions.get(projectUri);
    }

    /**
     * Returns the numeric level of a project's selected version, as used for snippet filtering.
     *
     * @param projectUri the project URI, may be null
     * @return the level as a string (for example "10"), or null if the project has no version
     */
    public String getSelectedVersionLevel(String projectUri) {
        VersionData versionData = getVersionData(projectUri);
        return versionData == null ? null : String.valueOf(JakartaVersion.fromLabel(versionData.getVersion()).getLevel());
    }

    /**
     * Tells whether the version of the project is already known, either in the
     * memory cache or in the version file (which is then loaded into the cache).
     * When it is, there is no need to analyze the classpath.
     *
     * @param projectUri the project URI
     * @return true if the version is available
     */
    public boolean isVersionAvailable(String projectUri) {
        synchronized (lockFor(projectUri)) {
            if (projectVersions.containsKey(projectUri)) {
                LOGGER.info("Jakarta EE version loaded from in-memory cache for project: " + projectUri);
                return true;
            }

            VersionData versionData = JakartaVersionFileStore.readVersionData(projectUri);
            if (versionData != null) {
                projectVersions.put(projectUri, versionData);
                LOGGER.info("Jakarta EE version " + versionData.getVersion() + " loaded from version file for project: " + projectUri);
                return true;
            }
            LOGGER.info("Jakarta EE version not found in cache or version file for project: " + projectUri);
            return false;
        }
    }

    /**
     * Detects the Jakarta versions of a project and applies one without asking the user:
     * the single detected version, or the default one when several are detected (the client
     * is notified if it supports version selection).
     *
     * @param projectUri the project URI
     * @param fileUri the URI of a Java file of the project
     */
    public void resolve(String projectUri, String fileUri) {
        versionDetector.apply(projectUri, fileUri).thenAcceptAsync(detectedVersions -> {
            synchronized (lockFor(projectUri)) {
                if (activeVersionRequests.containsKey(projectUri)) {
                    LOGGER.info("Version selection is pending, skipping version resolution for project: " + projectUri);
                    return;
                }
                List<String> versions = labelsOf(detectedVersions);
                if (versions.size() == 1) {
                    LOGGER.info("Single Jakarta EE version " + versions.get(0) + " detected for project: " + projectUri);
                    store(projectUri, new VersionData(versions.get(0), SelectionMode.SINGLE_VERSION, versions));
                } else {
                    applyDefaultVersion(projectUri, detectedVersions, versions);
                    if (versions.size() > 1) {
                        // Client capability check
                        if (versionSelectorSupported.getAsBoolean()) {
                            notifyClient(projectUri, versions, MULTIPLE_VERSIONS_MESSAGE);
                        } else {
                            LOGGER.info("Client does not support version selection. Using the " + DEFAULT_VERSION_STRATEGY + " detected Jakarta EE version for project: "
                                        + projectUri);
                        }
                    }
                }
                onVersionResolved.accept(projectUri);
            }
        });
    }

    /**
     * Resets the version of a project: forgets the current version, then detects
     * the Jakarta versions again. A single detected version is applied and the client
     * is notified. When several versions are detected, the user is asked to select one.
     * It returns immediately; the {@code onVersionResolved} callback is invoked once the
     * new version is known.
     * <p>
     * The cache and the version file are cleared first, so the classpath analysis
     * always runs to get up-to-date versions.
     * </p>
     *
     * @param projectUri the project URI
     */
    public void reset(String projectUri) {
        if (projectUri == null || projectUri.isEmpty()) {
            LOGGER.warning("Cannot reset version: project URI is null or empty");
            return;
        }

        clear(projectUri);

        // No file URI is available on reset, the project is found from its URI
        versionDetector.apply(projectUri, null).thenAcceptAsync(detectedVersions -> {
            if (detectedVersions.isEmpty()) {
                LOGGER.warning("No versions detected for project: " + projectUri);
                return;
            }
            synchronized (lockFor(projectUri)) {
                applyDetectedVersionsOnReset(projectUri, detectedVersions);
            }
        });
    }

    /**
     * Forgets the version of a project: removes it from the cache, deletes the
     * version file and cancels any pending selection request.
     *
     * @param projectUri the project URI
     */
    private void clear(String projectUri) {
        synchronized (lockFor(projectUri)) {
            VersionData oldVersionData = projectVersions.remove(projectUri);
            if (oldVersionData != null) {
                LOGGER.info("Cleared Jakarta EE version " + oldVersionData.getVersion() + " from cache for project: " + projectUri);
            }

            if (JakartaVersionFileStore.deleteVersion(projectUri)) {
                LOGGER.info("Deleted version file for project: " + projectUri);
            }

            CompletableFuture<String> existingRequest = activeVersionRequests.remove(projectUri);
            if (existingRequest != null && !existingRequest.isDone()) {
                existingRequest.cancel(true);
                LOGGER.info("Cancelled in-flight version request for project: " + projectUri);
            }
        }
    }

    /**
     * Releases all resources: cancels pending selection prompts and clears the caches.
     * Version files on disk are kept so versions survive server restarts.
     */
    public void shutdown() {
        activeVersionRequests.values().forEach(future -> future.cancel(true));
        activeVersionRequests.clear();
        projectVersions.clear();
        projectLocks.clear();
    }

    /**
     * Returns the lock object of a project, creating it on first use.
     *
     * @param projectUri the project URI
     * @return the lock for the project
     */
    private Object lockFor(String projectUri) {
        return projectLocks.computeIfAbsent(projectUri, k -> new Object());
    }

    /**
     * Picks a version from the detected ones after a reset: the only one if there is a single
     * version (the client is notified), otherwise it asks the user.
     * Must be called while holding the project lock.
     *
     * @param projectUri the project URI
     * @param detectedVersions the versions detected on the project's classpath
     */
    private void applyDetectedVersionsOnReset(String projectUri, List<JakartaVersion> detectedVersions) {
        List<String> versions = labelsOf(detectedVersions);

        if (versions.size() == 1) {
            LOGGER.info("Single Jakarta EE version " + versions.get(0) + " detected on reset for project: " + projectUri);
            store(projectUri, new VersionData(versions.get(0), SelectionMode.SINGLE_VERSION, versions));
            notifyClient(projectUri, versions, SINGLE_VERSION_MESSAGE);
        } else {
            promptForVersionSelection(projectUri, "reset", detectedVersions, versions);
            return;
        }
        onVersionResolved.accept(projectUri);
    }

    /**
     * Stores the default version among the detected ones. Must be called while holding the project lock.
     */
    private void applyDefaultVersion(String projectUri, List<JakartaVersion> detectedVersions, List<String> versions) {
        store(projectUri, new VersionData(selectDefaultVersion(detectedVersions, DEFAULT_VERSION_STRATEGY), SelectionMode.DEFAULT, versions));
    }

    private static List<String> labelsOf(List<JakartaVersion> detectedVersions) {
        return detectedVersions.stream().map(JakartaVersion::getLabel).collect(Collectors.toList());
    }

    /**
     * Notifies the client of the version applied to a project. Must be called after the
     * version was stored.
     *
     * @param projectUri the project URI
     * @param versions the detected version labels
     * @param message the message for the user
     */
    private void notifyClient(String projectUri, List<String> versions, String message) {
        JakartaVersionNotificationParams params = new JakartaVersionNotificationParams(projectUri, projectVersions.get(projectUri).getVersion(), versions, message);
        try {
            versionNotifier.accept(params);
        } catch (RuntimeException e) {
            LOGGER.warning("Could not notify the client of the Jakarta EE version of project " + projectUri + ": " + e.getMessage());
        }
    }

    /**
     * Asks the client to select one of the given versions and, once answered,
     * stores the choice and notifies {@code onVersionResolved}. The pending
     * request is tracked so it can be cancelled by {@link #clear(String)}.
     * A null answer means the user cancelled the selection, in which case the
     * default version is applied.
     *
     * @param projectUri the project URI
     * @param context description of the caller, used in log messages
     * @param detectedVersions the versions detected on the project's classpath
     * @param versions the version labels the user can choose from
     */
    private void promptForVersionSelection(String projectUri, String context, List<JakartaVersion> detectedVersions, List<String> versions) {
        // Only called from the reset flow
        Object projectLock = lockFor(projectUri);

        Map<String, Object> params = new HashMap<>();
        params.put("projectUri", projectUri);
        params.put("versions", versions);

        CompletableFuture<String> versionRequest = versionSelector.apply(params);
        activeVersionRequests.put(projectUri, versionRequest);

        versionRequest.thenAcceptAsync(selectedVersion -> {
            synchronized (projectLock) {
                if (!activeVersionRequests.remove(projectUri, versionRequest)) {
                    // The version was reset while this prompt was open
                    return;
                }

                if (selectedVersion != null) {
                    store(projectUri, new VersionData(selectedVersion, SelectionMode.USER_SELECTED, versions));
                } else {
                    LOGGER.info("Jakarta EE version selection cancelled (" + context + "). Using the " + DEFAULT_VERSION_STRATEGY + " detected Jakarta EE version for project: "
                                + projectUri);
                    applyDefaultVersion(projectUri, detectedVersions, versions);
                }
                onVersionResolved.accept(projectUri);
            }
        }).exceptionally(ex -> {
            synchronized (projectLock) {
                activeVersionRequests.remove(projectUri, versionRequest);
                LOGGER.severe("Error during version selection (" + context + ") for project " + projectUri + ": " + ex.getMessage());
            }
            return null;
        });
    }

    /**
     * Caches the version data and persists it to the project's version file.
     * A failed write is logged; the in-memory value is kept.
     *
     * @param projectUri the project URI
     * @param versionData the version data to store
     */
    private void store(String projectUri, VersionData versionData) {
        projectVersions.put(projectUri, versionData);
        if (JakartaVersionFileStore.writeVersion(projectUri, versionData)) {
            LOGGER.info("Jakarta EE version " + versionData.getVersion() + " (" + versionData.getSelectionMode() + ") saved for project: " + projectUri);
        } else {
            LOGGER.warning("Jakarta EE version " + versionData.getVersion() + " set but failed to save to file for project: " + projectUri);
        }
    }

    /**
     * Picks the default version among the detected ones.
     *
     * @param detectedVersions the versions detected on the project's classpath
     * @param strategy {@value #LOWEST} to pick the lowest version, anything else picks the highest
     * @return the label of the chosen version, or the label of Jakarta EE 9 if nothing was detected
     */
    static String selectDefaultVersion(List<JakartaVersion> detectedVersions, String strategy) {
        Comparator<JakartaVersion> byLevel = Comparator.comparingInt(JakartaVersion::getLevel);
        return detectedVersions.stream().max(LOWEST.equals(strategy) ? byLevel.reversed() : byLevel).map(JakartaVersion::getLabel).orElse(JakartaVersion.EE_9.getLabel());
    }

    /**
     * Loads the default version strategy ({@value #LOWEST} or {@value #HIGHEST}) from application.properties.
     * Falls back to {@value #HIGHEST} if the file or property is missing or has another value.
     */
    private static String loadDefaultVersionStrategy() {
        try (InputStream input = JakartaProjectVersionManager.class.getResourceAsStream("/application.properties")) {
            if (input != null) {
                Properties properties = new Properties();
                properties.load(input);
                String value = properties.getProperty(DEFAULT_VERSION_PROPERTY_KEY);
                if (value != null && LOWEST.equalsIgnoreCase(value.trim())) {
                    return LOWEST;
                }
            }
        } catch (IOException | RuntimeException e) {
            LOGGER.warning("Could not load application.properties, using the " + HIGHEST + " detected version as default: " + e.getMessage());
        }
        return HIGHEST;
    }
}
