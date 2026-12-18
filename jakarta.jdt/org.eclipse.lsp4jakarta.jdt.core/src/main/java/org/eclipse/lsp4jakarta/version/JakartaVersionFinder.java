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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.eclipse.core.resources.IProject;
import org.eclipse.jdt.core.IClasspathEntry;
import org.eclipse.jdt.core.IJavaProject;
import org.eclipse.jdt.core.JavaCore;
import org.eclipse.jdt.core.JavaModelException;

/**
 * Main facade for Jakarta EE version detection.
 * Uses multiple detection strategies to identify the Jakarta EE version.
 */
public class JakartaVersionFinder {

    /**
     * Detection strategy enum to specify which detection method to use.
     */
    public enum DetectionStrategy {
        /** Use JAR filename parsing (default, backward compatible) */
        FILENAME,
        /** Use JAR manifest inspection */
        MANIFEST,
        /** Use class signature detection */
        CLASS_SIGNATURE,
        /** Try manifest first, fallback to filename */
        MANIFEST_THEN_FILENAME,
        /** Try filename first, fallback to manifest */
        FILENAME_THEN_MANIFEST,
        /** Try class signature first, fallback to manifest, then filename */
        CLASS_SIGNATURE_THEN_MANIFEST_THEN_FILENAME
    }

    private static final Logger LOGGER = Logger.getLogger(JakartaVersionFinder.class.getName());

    private static final JarFilenameVersionDetector filenameDetector = new JarFilenameVersionDetector();
    private static final JarManifestVersionDetector manifestDetector = new JarManifestVersionDetector();
    private static final ClassSignatureVersionDetector classSignatureDetector = new ClassSignatureVersionDetector();

    /**
     * Analyzes classpath using the default detection strategy (filename parsing).
     * This method maintains backward compatibility with existing code.
     *
     * @param entries The classpath entries to analyze
     * @return The detected Jakarta version
     */
    public static List<JakartaVersion> analyzeClasspath(IClasspathEntry[] entries) {
        return analyzeClasspath(entries, DetectionStrategy.MANIFEST_THEN_FILENAME);
    }

    public static List<JakartaVersion> analyzeClasspath(IClasspathEntry[] entries, IJavaProject javaProject) {
        return analyzeClasspath(entries, javaProject, DetectionStrategy.MANIFEST_THEN_FILENAME);
    }

    /**
     * Analyzes classpath using the specified detection strategy.
     *
     * @param entries The classpath entries to analyze
     * @param strategy The detection strategy to use
     * @return The detected Jakarta version
     */
    public static List<JakartaVersion> analyzeClasspath(IClasspathEntry[] entries, DetectionStrategy strategy) {
        return analyzeClasspath(entries, null, strategy);
    }

    /**
     * Analyzes classpath using the specified detection strategy with Java project context.
     *
     * @param entries The classpath entries to analyze
     * @param javaProject The Java project (required for CLASS_SIGNATURE strategy)
     * @param strategy The detection strategy to use
     * @return The detected Jakarta version
     */
    public static List<JakartaVersion> analyzeClasspath(IClasspathEntry[] entries, IJavaProject javaProject, DetectionStrategy strategy) {
        List<JakartaVersion> detectedVersions = new ArrayList<>();
        switch (strategy) {
            case MANIFEST:
                detectedVersions = manifestDetector.detectVersion(entries);
                break;

            case FILENAME:
                detectedVersions = filenameDetector.detectVersion(entries);
                break;

            case CLASS_SIGNATURE:
                if (javaProject != null) {
                    detectedVersions = classSignatureDetector.detectVersion(javaProject);
                } else {
                    LOGGER.log(Level.FINE, "CLASS_SIGNATURE strategy requires IJavaProject, falling back to MANIFEST");
                    detectedVersions = manifestDetector.detectVersion(entries);
                }
                break;

            case MANIFEST_THEN_FILENAME:
                detectedVersions = manifestDetector.detectVersion(entries);
                if (isUnknownVersion(detectedVersions)) {
                    LOGGER.log(Level.FINE, "Manifest detection inconclusive, trying filename detection...");
                    detectedVersions = filenameDetector.detectVersion(entries);
                }
                break;

            case FILENAME_THEN_MANIFEST:
                detectedVersions = filenameDetector.detectVersion(entries);
                if (isUnknownVersion(detectedVersions)) {
                    LOGGER.log(Level.FINE, "Filename detection inconclusive, trying manifest detection...");
                    detectedVersions = manifestDetector.detectVersion(entries);
                }
                break;

            case CLASS_SIGNATURE_THEN_MANIFEST_THEN_FILENAME:
                if (javaProject != null) {
                    detectedVersions = classSignatureDetector.detectVersion(javaProject);
                }
                if (isUnknownVersion(detectedVersions)) {
                    LOGGER.log(Level.FINE, "Class signature detection inconclusive, trying manifest detection...");
                    detectedVersions = manifestDetector.detectVersion(entries);
                }
                if (isUnknownVersion(detectedVersions)) {
                    LOGGER.log(Level.FINE, "Manifest detection inconclusive, trying filename detection...");
                    detectedVersions = filenameDetector.detectVersion(entries);
                }
                break;

            default:
                detectedVersions = filenameDetector.detectVersion(entries);
                break;
        }

        // Fallback to JEE9 if version is still unknown
        if (isUnknownVersion(detectedVersions)) {
            LOGGER.log(Level.FINE, "UNKNOWN version: fall back to JEE9");
            detectedVersions.add(JakartaVersion.EE_9);
        }

        return detectedVersions;
    }

    /**
     * Returns the Jakarta EE versions detected on the classpath of the given project.
     *
     * @param project the Eclipse project
     * @return the detected Jakarta EE versions, or an empty list if the project is not a Java project
     */
    public static List<JakartaVersion> getJakartaVersions(IProject project) {
        IJavaProject javaProject = JavaCore.create(project);

        if (javaProject == null) {
            return Collections.emptyList();
        }

        IClasspathEntry[] entries;
        try {
            entries = javaProject.getResolvedClasspath(true);
        } catch (JavaModelException e) {
            LOGGER.log(Level.WARNING, "Could not read the classpath of project " + project.getName() + " to detect the Jakarta EE version", e);
            return Collections.emptyList();
        }
        return analyzeClasspath(entries, javaProject);
    }

    private static boolean isUnknownVersion(List<JakartaVersion> detectedVersions) {
        return detectedVersions.isEmpty()
               || detectedVersions.stream().allMatch(v -> v == JakartaVersion.UNKNOWN);
    }
}
