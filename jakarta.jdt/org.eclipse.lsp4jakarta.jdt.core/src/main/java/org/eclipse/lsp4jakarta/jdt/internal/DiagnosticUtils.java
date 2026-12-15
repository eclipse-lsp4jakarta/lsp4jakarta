/*******************************************************************************
 * Copyright (c) 2022, 2026 IBM Corporation and others.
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
package org.eclipse.lsp4jakarta.jdt.internal;

import java.beans.Introspector;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.commons.lang3.StringUtils;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.jdt.core.Flags;
import org.eclipse.jdt.core.IAnnotation;
import org.eclipse.jdt.core.ICompilationUnit;
import org.eclipse.jdt.core.IField;
import org.eclipse.jdt.core.IImportContainer;
import org.eclipse.jdt.core.IImportDeclaration;
import org.eclipse.jdt.core.IJavaElement;
import org.eclipse.jdt.core.IMember;
import org.eclipse.jdt.core.IMemberValuePair;
import org.eclipse.jdt.core.IMethod;
import org.eclipse.jdt.core.IType;
import org.eclipse.jdt.core.ITypeHierarchy;
import org.eclipse.jdt.core.JavaModelException;
import org.eclipse.jdt.core.Signature;
import org.eclipse.jdt.core.dom.ITypeBinding;
import org.eclipse.jdt.internal.corext.util.JavaModelUtil;
import org.eclipse.lsp4jakarta.jdt.core.JakartaCorePlugin;
import org.eclipse.lsp4jakarta.jdt.core.utils.JDTTypeUtils;
import org.eclipse.lsp4jakarta.jdt.core.utils.TypeHierarchyUtils;
import org.eclipse.lsp4jakarta.jdt.internal.cdi.Constants;
import org.eclipse.lsp4jakarta.jdt.internal.core.java.ManagedBean;
import org.eclipse.lsp4jakarta.jdt.internal.di.DIUtils;

/**
 *
 * Abstract class for collecting Java diagnostics.
 *
 */
@SuppressWarnings("restriction")
public class DiagnosticUtils {

    private static final Logger LOGGER = Logger.getLogger(DiagnosticUtils.class.getName());

    private static final String LEVEL1_URI_REGEX = "(?:\\/(?:(?:\\{(\\w|-|%20|%21|%23|%24|%25|%26|%27|%28|%29|%2A|%2B|%2C|%2F|%3A|%3B|%3D|%3F|%40|%5B|%5D)+\\})|(?:(\\w|%20|%21|%23|%24|%25|%26|%27|%28|%29|%2A|%2B|%2C|%2F|%3A|%3B|%3D|%3F|%40|%5B|%5D)+)))*\\/?";

    public static final String NAME_MUST_START_WITH_SET = "NameMustStartWithSet";
    public static final String MUST_DECLARE_EXACTLY_ONE_PARAM = "MustDeclareExactlyOneParam";
    public static final String RETURN_TYPE_MUST_BE_VOID = "ReturnTypeMustBeVoid";
    public static final String METHOD_MUST_BE_PUBLIC = "MethodMustBePublic";
    public static final String FIELD_MUST_EXIST_IN_SETTER = "FieldMustExistInSetter";

    /** Fully qualified name of {@code java.lang.Object}. */
    public static final String OBJECT_FQ_NAME = "java.lang.Object";

    /**
     * Returns true if the given annotation matches the given annotation name and
     * false otherwise.
     *
     * @param unit compilation unit of Java class.
     * @param annotation given annotation object.
     * @param annotationFQName the fully qualified annotation name.
     * @return true if the given annotation matches the given annotation name and
     *         false otherwise.
     */
    public static boolean isMatchedAnnotation(ICompilationUnit unit, IAnnotation annotation, String annotationFQName) throws JavaModelException {
        String elementName = annotation.getElementName();
        if (nameEndsWith(annotationFQName, elementName) && unit != null) {
            // For performance reason, we check if the import of annotation name is
            // declared
            if (isImportedJavaElement(unit, annotationFQName) == true)
                return true;
            // only check fully qualified annotations
            if (annotationFQName.equals(elementName)) {
                IJavaElement parent = annotation.getParent();
                IType declaringType = (parent instanceof IType) ? (IType) parent : ((parent instanceof IMember) ? ((IMember) parent).getDeclaringType() : null);
                if (declaringType != null) {
                    String[][] fqName = declaringType.resolveType(elementName); // the call could be expensive
                    if (fqName != null && fqName.length == 1) {
                        return annotationFQName.equals(JavaModelUtil.concatenateName(fqName[0][0], fqName[0][1]));
                    }
                }
            }
        }
        return false;
    }

    /**
     * Return true if any of the annotation in the array matches the given annotationFQName
     *
     * @param unit
     * @param annotations
     * @param annotationFQName
     * @return
     * @throws JavaModelException
     */
    public static boolean isMatchedAnnotation(ICompilationUnit unit, IAnnotation[] annotations, String annotationFQName) throws JavaModelException {
        for (IAnnotation annotation : annotations) {
            if (isMatchedAnnotation(unit, annotation, annotationFQName)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns true if the java element name matches the given fully qualified java
     * element name and false otherwise.
     *
     * @param unit compilation unit of Java class.
     * @param annotation given annotation object.
     * @param annotationFQName the fully qualified annotation name.
     * @return true if the java element name matches the given fully qualified java
     *         element name and false otherwise.
     */
    public static boolean isMatchedJavaElement(IType type, String javaElementName, String javaElementFQName) throws JavaModelException {
        if (nameEndsWith(javaElementFQName, javaElementName)) {
            // For performance reason, we check if the import of annotation name is
            // declared
            if (isImportedJavaElement(type.getCompilationUnit(), javaElementFQName) == true)
                return true;
            // only check fully qualified java element
            // The second condition handles implicit java.lang types, which don't require explicit imports.
            if (javaElementFQName.equals(javaElementName) || javaElementFQName.startsWith("java.lang")) {
                String[][] fqName = type.resolveType(javaElementName); // the call could be expensive
                if (fqName != null && fqName.length == 1) {
                    return javaElementFQName.equals(JavaModelUtil.concatenateName(fqName[0][0], fqName[0][1]));
                }
            }
        }
        return false;
    }

    /**
     * Returns true if the given Java class imports the given Java element and false
     * otherwise.
     *
     * @param type Java class.
     * @param javaElementFQName given Java element fully qualified name.
     * @return true if the Java class imports the given Java element and false
     *         otherwise.
     */
    public static boolean isImportedJavaElement(ICompilationUnit unit, String javaElementFQName) throws JavaModelException {

        if (!unit.isOpen()) {
            unit.open(null);
        }

        IImportContainer container = unit.getImportContainer();
        if (container == null) {
            return false;
        }

        IImportDeclaration[] importDeclArray = unit.getImports();

        for (IImportDeclaration importDeclaration : importDeclArray) {
            if (importDeclaration.isOnDemand()) {
                String fqn = importDeclaration.getElementName();
                String qualifier = fqn.substring(0, fqn.lastIndexOf('.'));
                if (qualifier.equals(javaElementFQName.substring(0, javaElementFQName.lastIndexOf('.')))) {
                    return true;
                }
            } else if (importDeclaration.getElementName().equals(javaElementFQName)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns true if the given Java class imports one of the given Java elements
     * and false otherwise.
     *
     * @param type Java class.
     * @param javaElementFQName given Java element fully qualified names.
     * @return true if the Java class imports one of the given Java elements and
     *         false otherwise.
     */
    protected static boolean isImportedJavaElement(ICompilationUnit unit, String[] javaElementFQNames) throws JavaModelException {
        if (!unit.isOpen()) {
            unit.open(null);
        }

        IImportContainer container = unit.getImportContainer();
        if (container == null) {
            return false;
        }

        IImportDeclaration[] importDeclArray = unit.getImports();

        for (IImportDeclaration importDeclaration : importDeclArray) {
            if (importDeclaration.isOnDemand()) {
                String fqn = importDeclaration.getElementName();
                String qualifier = fqn.substring(0, fqn.lastIndexOf('.'));
                boolean imports = Stream.of(javaElementFQNames).anyMatch(elementFQName -> {
                    return qualifier.equals(elementFQName.substring(0, elementFQName.lastIndexOf('.')));
                });
                if (imports == true) {
                    return true;
                }
            } else {
                String importName = importDeclaration.getElementName();
                if (Stream.of(javaElementFQNames).anyMatch(elementFQName -> importName.equals(elementFQName)) == true)
                    return true;
            }
        }
        return false;

    }

    /**
     * Returns true if the given Java class implements one of the given interfaces
     * and false otherwise.
     *
     * @param type Java class.
     * @param interfaceFQNames given interfaces with fully qualified name.
     * @return true if the Java class implements one of the given interfaces and
     *         false otherwise.
     */
    public static boolean doesImplementInterfaces(IType type, String[] interfaceFQNames) throws JavaModelException {
        // Walk the full supertype hierarchy so that interfaces implemented by a
        // superclass (inherited implementation) are also considered.
        ITypeHierarchy typeHierarchy = type.newSupertypeHierarchy(new NullProgressMonitor());
        IType[] interfaces = typeHierarchy.getAllInterfaces();
        for (IType interfase : interfaces) {
            String fqName = interfase.getFullyQualifiedName();
            if (Stream.of(interfaceFQNames).anyMatch(name -> fqName.equals(name)) == true)
                return true;
        }
        return false;
    }

    /**
     * Returns the unrestricted set of bean types for a given type: the type itself,
     * all superclasses (excluding {@code java.lang.Object}), and all directly or
     * indirectly implemented interfaces.
     *
     * <p>Uses {@link ITypeHierarchy#newSupertypeHierarchy} to walk the full
     * supertype hierarchy without manual recursion.</p>
     *
     * @param type the bean type to inspect
     * @return list of fully qualified names of all unrestricted bean types;
     *         empty if the hierarchy cannot be resolved
     */
    public static List<String> getUnrestrictedBeanTypes(IType type) {
        try {
            ITypeHierarchy hierarchy = type.newSupertypeHierarchy(new NullProgressMonitor());
            return Stream.concat(
                                 Stream.of(type.getFullyQualifiedName()),
                                 Stream.concat(
                                               Arrays.stream(hierarchy.getAllSuperclasses(type)).map(IType::getFullyQualifiedName).filter(fqn -> !OBJECT_FQ_NAME.equals(fqn)),
                                               Arrays.stream(hierarchy.getAllInterfaces()).map(IType::getFullyQualifiedName))).collect(Collectors.toList());
        } catch (JavaModelException e) {
            JakartaCorePlugin.logException("Error collecting unrestricted bean types for: " + type.getFullyQualifiedName(), e);
            return new ArrayList<>();
        }
    }

    /**
     * Resolves a JDT type signature to an {@link IType} by erasing generic parameters
     * and delegating name resolution to {@link ManagedBean#getChildITypeByName}.
     *
     * @param declaringType the type in whose context the signature should be resolved
     * @param typeSignature the JDT type signature to resolve
     * @return the resolved {@link IType}, or {@code null} if resolution fails
     */
    public static IType resolveTypeFromSignature(IType declaringType, String typeSignature) {
        try {
            String typeName = Signature.toString(Signature.getTypeErasure(typeSignature));
            return ManagedBean.getChildITypeByName(declaringType, typeName);
        } catch (Exception e) {
            JakartaCorePlugin.logException("Error resolving type from signature: " + typeSignature, e);
            return null;
        }
    }

    /**
     * Returns matched Java element fully qualified name.
     *
     * @param type Java class.
     * @param javaElement Java element name
     * @param javaElementFQNames given fully qualified name array.
     * @return Matched fully qualified name and null otherwise.
     */
    public static String getMatchedJavaElementName(IType type, String javaElementName, String[] javaElementFQNames) throws JavaModelException {
        String[] matches = (String[]) Stream.of(javaElementFQNames).filter(fqName -> nameEndsWith(fqName, javaElementName)).toArray(String[]::new);
        if (matches.length > 0) {
            if (isMatchedJavaElement(type, javaElementName, matches[0]) == true) // only check the first one for now
                return matches[0];
        }
        return null;
    }

    /**
     * Returns matched Java element fully qualified names.
     * This is the core implementation that accepts Collections for maximum flexibility.
     *
     * @param type the type representing the class
     * @param javaElementNames Java element names collection (Set or List)
     * @param javaElementFQNames given fully qualified name collection (Set or List)
     * @return matched Java element fully qualified names
     */
    public static List<String> getMatchedJavaElementNames(IType type, Collection<String> javaElementNames,
                                                          Collection<String> javaElementFQNames) {
        return javaElementFQNames.stream().filter(fqName -> {
            boolean anyMatch = javaElementNames.stream().anyMatch(name -> {
                try {
                    return isMatchedJavaElement(type, name, fqName);
                } catch (JavaModelException e) {
                    JakartaCorePlugin.logException("Failed to get matched Java element FQ names", e);
                    return false;
                }
            });
            return anyMatch;
        }).collect(Collectors.toList());
    }

    /**
     * Returns matched Java element fully qualified names.
     * Convenience overload that accepts arrays and delegates to the Collection-based method.
     *
     * @param type the type representing the class
     * @param javaElementNames Java element names array
     * @param javaElementFQNames given fully qualified name array
     * @return matched Java element fully qualified names
     */
    public static List<String> getMatchedJavaElementNames(IType type, String[] javaElementNames,
                                                          String[] javaElementFQNames) {
        return getMatchedJavaElementNames(type, Arrays.asList(javaElementNames), Arrays.asList(javaElementFQNames));
    }

    /**
     * Returns matched Java element fully qualified names.
     * Convenience overload that accepts an {@link IAnnotation} array directly,
     * extracting element names internally via {@link IAnnotation#getElementName()}.
     *
     * @param type the type representing the class
     * @param annotations the annotations whose element names will be matched
     * @param javaElementFQNames given fully qualified name array
     * @return matched Java element fully qualified names
     */
    public static List<String> getMatchedJavaElementNames(IType type, IAnnotation[] annotations,
                                                          String[] javaElementFQNames) {
        List<String> names = Stream.of(annotations).map(IAnnotation::getElementName).collect(Collectors.toList());
        return getMatchedJavaElementNames(type, names, Arrays.asList(javaElementFQNames));
    }

    /**
     * Returns true if the given fully qualified name ends with the given name and
     * false otherwise
     *
     * @param fqName fully qualified name
     * @param name either simple name or fully qualified name
     * @return true if the given fully qualified name ends with the given name and
     *         false otherwise
     */
    public static boolean nameEndsWith(String fqName, String name) {
        // add a prefix '.' to simple name
        // e.g. 'jakarta.validation.constraints.DecimalMin' should NOT end with 'Min'
        // here
        return fqName.equals(name) || fqName.endsWith("." + name);
    }

    /**
     * Returns simple name for the given fully qualified name.
     *
     * @param fqName a fully qualified name or simple name
     * @return simple name for given fully qualified name
     */
    public static String getSimpleName(String fqName) {
        int idx = fqName.lastIndexOf('.');
        if (idx != -1 && idx != fqName.length() - 1) {
            return fqName.substring(idx + 1);
        }
        return fqName;
    }

    /**
     * Returns true if the given method is a constructor and false otherwise.
     *
     * @param m method
     * @return true if the given method is a constructor and false otherwise
     */
    public static boolean isConstructorMethod(IMethod m) {
        try {
            return m.isConstructor();
        } catch (JavaModelException e) {
            JakartaCorePlugin.logException("Failed to check constructor method", e);
            return false;
        }
    }

    /**
     * Returns a list of all accessors (getter and setter) of the given field.
     * Note that for boolean fields the accessor of the form "isField" is retuned
     * "getField" is not present.
     *
     * @param unit the compilation unit the field belongs to
     * @param field the accesors of this field are returned
     * @return a list of accessor methods
     * @throws JavaModelException
     */
    public static List<IMethod> getFieldAccessors(ICompilationUnit unit, IField field) throws JavaModelException {
        List<IMethod> accessors = new ArrayList<IMethod>();
        String fieldName = field.getElementName();
        fieldName = fieldName.substring(0, 1).toUpperCase() + fieldName.substring(1);
        List<String> accessorNames = new ArrayList<String>();
        accessorNames.add("get" + fieldName);
        accessorNames.add("set" + fieldName);
        accessorNames.add("is" + fieldName);

        for (IType type : unit.getAllTypes()) {
            for (IMethod method : type.getMethods()) {
                String methodName = method.getElementName();
                if (accessorNames.contains(methodName))
                    accessors.add(method);
            }
        }
        return accessors;
    }

    /**
     * Returns true if the input URI starts with a leading slash.
     *
     * @param uri The string URI.
     * @return True if the input URI starts with a leading slash. False, otherwise.
     */
    public static boolean hasLeadingSlash(String uri) {
        return uri.startsWith("/");
    }

    /**
     * Returns true if the input URI represents a valid level 1 (URI template) path.
     * <a href="https://datatracker.ietf.org/doc/html/rfc6570">RFC 6570</a>.
     *
     * @param uriString The URI.
     * @return Returns true if the input URI represents a valid level 1 (URI
     *         template) path.
     */
    public static boolean isValidLevel1URI(String uriString) {
        return uriString.matches(LEVEL1_URI_REGEX);
    }

    /**
     * getDataTypeName
     * Converts signature type name into its type name.
     *
     * @param type
     * @return
     */
    public static String getDataTypeName(String type) {
        int length = type.length();
        if (length > 0 && type.charAt(0) == 'Q' && type.charAt(length - 1) == ';') {
            return type.substring(1, length - 1);
        }
        return type;
    }

    /**
     * isPublic
     * Check if the given method is public or not
     *
     * @param method
     * @return
     * @throws JavaModelException
     */
    public static boolean isPublic(IMethod method) throws JavaModelException {
        int flags = method.getFlags();
        return Flags.isPublic(flags);
    }

    /**
     * hasField
     * Checks if the given type has a field matching the method name.
     *
     * @param methodName
     * @param type
     * @return
     * @throws JavaModelException
     */
    private static boolean hasField(String methodName, IType type) throws JavaModelException {
        if (methodName == null || methodName.length() <= 3) {
            return false;
        }
        String expectedFieldName = Introspector.decapitalize(methodName.substring(3));
        if (expectedFieldName.isEmpty()) {
            return false;
        }
        IField field = type.getField(expectedFieldName);
        return field.exists();
    }

    /**
     * validateSetterMethod
     * This is to check whether a method is a valid setter.
     *
     * @param method
     * @param iType
     * @return
     * @throws JavaModelException
     */
    public static List<CommonErrorCode> validateSetterMethod(IMethod method, IType parentType) throws JavaModelException {

        List<CommonErrorCode> errorCodes = new ArrayList<CommonErrorCode>();
        String methodName = method.getElementName();
        if (!methodName.startsWith("set")) {
            errorCodes.add(CommonErrorCode.NameMustStartWithSet);
        }
        if (!hasField(methodName, parentType)) {
            errorCodes.add(CommonErrorCode.FieldMustExistInSetter);
        }
        if (!"V".equalsIgnoreCase(method.getReturnType())) {
            errorCodes.add(CommonErrorCode.ReturnTypeMustBeVoid);
        }
        if (method.getParameterTypes().length != 1) {
            errorCodes.add(CommonErrorCode.MustDeclareExactlyOneParam);
        }
        if (!isPublic(method)) {
            errorCodes.add(CommonErrorCode.MethodMustBePublic);
        }
        return errorCodes;
    }

    /**
     * getAnnotationMemberValue
     * Get an annotation member value with type casting.
     *
     * @param annotation the annotation
     * @param memberName the member/attribute name
     * @param type the expected type class
     * @return the member value cast to the specified type, or null if not found or type mismatch
     * @throws JavaModelException if there's an error accessing the annotation
     */
    @SuppressWarnings("unchecked")
    public static <T> T getAnnotationMemberValue(IAnnotation annotation, String memberName, Class<T> type) throws JavaModelException {
        for (var pair : annotation.getMemberValuePairs()) {
            if (memberName.equals(pair.getMemberName())) {
                Object value = pair.getValue();
                return type.isInstance(value) ? (T) value : null;
            }
        }
        return null;
    }

    /**
     * getAnnotationMemberValues
     * Get the values of an array-valued annotation member, normalizing JDT's
     * two representations into a single list.
     *
     * <p>JDT's {@link IMemberValuePair#getValue()} returns an {@code Object[]} when
     * the member is written with array notation (e.g. {@code {@A, @B}}), but returns
     * the bare element when a single value is given without braces
     * (e.g. {@code @A}). Both forms are handled here.</p>
     *
     * @param annotation the annotation
     * @param memberName the member/attribute name
     * @param elementType the expected type of each element; elements of other types are skipped
     * @return the matching elements, or an empty list if the member is absent
     * @throws JavaModelException if there's an error accessing the annotation
     */
    public static <T> List<T> getAnnotationMemberValues(IAnnotation annotation, String memberName,
                                                        Class<T> elementType) throws JavaModelException {
        Object value = getAnnotationMemberValue(annotation, memberName, Object.class);
        if (value == null) {
            return List.of();
        }
        Stream<?> items = (value instanceof Object[]) ? Arrays.stream((Object[]) value) : Stream.of(value);
        return items.filter(elementType::isInstance).map(elementType::cast).collect(Collectors.toList());
    }

    /**
     * Returns all class-literal values for a named member of an annotation.
     *
     * <p>JDT represents {@code Class<?>} literals in annotations as
     * {@link IMemberValuePair#K_CLASS} pairs whose value is the class name as a
     * {@link String} (the {@code .class} suffix is already stripped). A member
     * may hold a single class ({@code @Foo(Bar.class)}) or an array
     * ({@code @Foo({Bar.class, Baz.class})}); both forms are handled.</p>
     *
     * @param annotation the annotation to inspect
     * @param memberName the member/attribute name whose class values are wanted
     * @return an unordered list of class names (simple or fully qualified,
     *         as stored by JDT); never {@code null}, empty when the member is
     *         absent or carries no {@code K_CLASS} values
     * @throws JavaModelException if there is an error accessing the Java model
     */
    public static List<String> getAnnotationClassValues(IAnnotation annotation, String memberName) throws JavaModelException {
        return Arrays.stream(annotation.getMemberValuePairs()).filter(pair -> memberName.equals(pair.getMemberName())
                                                                              && pair.getValueKind() == IMemberValuePair.K_CLASS).flatMap(pair -> {
                                                                                  Object raw = pair.getValue();
                                                                                  if (raw instanceof Object[]) {
                                                                                      return Arrays.stream((Object[]) raw).filter(String.class::isInstance).map(String.class::cast);
                                                                                  } else if (raw instanceof String) {
                                                                                      return Stream.of((String) raw);
                                                                                  } else {
                                                                                      return Stream.empty();
                                                                                  }
                                                                              }).collect(Collectors.toList());
    }

    /**
     * Returns {@code true} if the given {@code @Priority} annotation carries a
     * negative integer value.
     *
     * <p>Reads the {@code value} member and treats any {@link Number} whose
     * {@link Number#intValue()} is less than zero as negative. Returns
     * {@code false} when the member is absent, non-numeric, or a model error
     * occurs.
     *
     * @param priorityAnnotation the {@code @Priority} annotation to inspect
     * @return {@code true} if the priority value is negative; {@code false} otherwise
     * @throws JavaModelException if there is an error accessing the Java model
     */
    public static boolean isNegativePriorityValue(IAnnotation priorityAnnotation) throws JavaModelException {
        Number value = getAnnotationMemberValue(priorityAnnotation, "value", Number.class);
        return value != null && value.intValue() < 0;
    }

    /**
     * Helper method to extract annotation names from a field.
     *
     * @param field the field to extract annotations from
     * @return array of annotation names
     * @throws JavaModelException if unable to access field annotations
     */
    public static String[] getAnnotationNames(IField field) throws JavaModelException {
        return Stream.of(field.getAnnotations()).map(annotation -> annotation.getElementName()).toArray(String[]::new);
    }

    /**
     * Helper method to extract annotation names from a method.
     *
     * @param method the method to extract annotations from
     * @return array of annotation names
     * @throws JavaModelException if unable to access method annotations
     */
    public static String[] getAnnotationNames(IMethod method) throws JavaModelException {
        return Stream.of(method.getAnnotations()).map(annotation -> annotation.getElementName()).toArray(String[]::new);
    }

    /**
     * Returns the annotations declared on a type, field, or method member.
     *
     * @param member the type, field, or method member
     * @return array of annotations declared on the member
     * @throws JavaModelException if unable to access member annotations
     * @throws IllegalArgumentException if the member is not an {@link IType}, {@link IField}, or {@link IMethod}
     */
    public static IAnnotation[] getAnnotations(IMember member) throws JavaModelException {
        if (member instanceof IType) {
            return ((IType) member).getAnnotations();
        } else if (member instanceof IField) {
            return ((IField) member).getAnnotations();
        } else if (member instanceof IMethod) {
            return ((IMethod) member).getAnnotations();
        }
        throw new IllegalArgumentException("Unsupported IMember type: " + member.getClass().getName());
    }

    /**
     * Extracts nested {@link IAnnotation} objects from a container annotation's
     * named member (e.g. the {@code value} element of {@code @AttributeOverrides}
     * or {@code @Resources}).
     *
     * <p>Handles both a single nested annotation and an array of nested annotations
     * transparently.
     *
     * @param container the container annotation (e.g. {@code @AttributeOverrides})
     * @param memberName the member element whose value holds the nested annotation(s)
     *            (typically {@code "value"})
     * @return a list of nested {@link IAnnotation} objects; never {@code null}
     * @throws JavaModelException if the annotation model cannot be accessed
     */
    public static List<IAnnotation> getNestedAnnotations(IAnnotation container, String memberName) throws JavaModelException {
        List<IAnnotation> result = new ArrayList<>();
        for (IMemberValuePair pair : container.getMemberValuePairs()) {
            if (memberName.equals(pair.getMemberName())) {
                Object val = pair.getValue();
                if (val instanceof Object[]) {
                    for (Object item : (Object[]) val) {
                        if (item instanceof IAnnotation) {
                            result.add((IAnnotation) item);
                        }
                    }
                } else if (val instanceof IAnnotation) {
                    result.add((IAnnotation) val);
                }
            }
        }
        return result;
    }

    /**
     * Converts a list of fully qualified annotation names to a comma-separated
     * string of simple names, each prefixed with the given {@code prefix}.
     *
     * <p>Use {@code prefix = "@"} to produce display strings such as
     * {@code "@AfterBegin"}, or {@code prefix = ""} for plain simple names.
     *
     * @param annotations the fully qualified annotation names
     * @param prefix the string to prepend to each simple name (e.g. {@code "@"})
     * @return comma-separated simple annotation names with the given prefix
     */
    public static String getSimpleAnnotationNames(List<String> annotations, String prefix) {
        return annotations.stream().map(fq -> prefix + getSimpleName(fq)).distinct().collect(Collectors.joining(", "));
    }

    /**
     * Returns the fully-qualified name of the first type argument from a parameterised
     * superinterface on the given class binding.
     *
     * <p>For example, given a class that implements {@code ObserverMethod<AuditEvent>},
     * this method returns {@code "java.lang.AuditEvent"} when called with
     * {@code interfaceFQName = "jakarta.enterprise.inject.spi.ObserverMethod"}.
     *
     * @param classBinding the type binding of the class to inspect
     * @param interfaceFQName the fully-qualified name of the superinterface to search for
     * @return the FQN of the first type argument, or {@code "java.lang.Object"} if not found
     */
    public static String resolveTypeArgumentFQName(ITypeBinding classBinding, String interfaceFQName) {
        for (ITypeBinding iface : classBinding.getInterfaces()) {
            if (interfaceFQName.equals(iface.getErasure().getQualifiedName())) {
                ITypeBinding[] args = iface.getTypeArguments();
                if (args.length > 0 && args[0] != null) {
                    return args[0].getQualifiedName();
                }
            }
        }
        return "java.lang.Object";
    }

    /**
     * Returns {@code true} if the given JDT type signature represents a raw
     * (unparameterized) {@code Event} type from {@code jakarta.enterprise.event}.
     *
     * <p>A raw {@code Event} has no type arguments, i.e. the signature has no
     * {@code <…>} part. Parameterized forms such as {@code Event<String>} are valid
     * and are not flagged. Array component types are unwrapped recursively so that
     * {@code Event[]} is also treated as raw.
     *
     * <p>Callers should guard with
     * {@link #isImportedJavaElement(ICompilationUnit, String)} before calling this
     * method to avoid false positives from user-defined classes named {@code Event}.
     *
     * @param typeSignature the JDT type signature to check
     * @return {@code true} if the signature is the raw {@code Event} type;
     *         {@code false} otherwise
     */
    public static boolean isRawEventType(String typeSignature) {
        if (StringUtils.isBlank(typeSignature)) {
            return false;
        }
        // Unwrap array component types — Event[] would also be raw
        if (Signature.getTypeSignatureKind(typeSignature) == Signature.ARRAY_TYPE_SIGNATURE) {
            return isRawEventType(Signature.getElementType(typeSignature));
        }
        String erasure = Signature.getTypeErasure(typeSignature);
        String simpleName = Signature.getSignatureSimpleName(erasure);
        // Raw type has no type arguments
        return "Event".equals(simpleName) && Signature.getTypeArguments(typeSignature).length == 0;
    }

    /**
     * Returns true if the given set of annotations on an injection point carries only the implicit
     * {@code @Default} qualifier — that is, no qualifier annotation other than {@code @Default} or
     * {@code @Any} is present (excluding {@code @Inject} itself, which is not a qualifier).
     *
     * @param unit the compilation unit containing the injection point
     * @param type the declaring type
     * @param annotations the annotations on the injection point element (field or parameter)
     * @return true if the injection point has the {@code @Default} qualifier
     * @throws JavaModelException if there is an error accessing the Java model
     */
    public static boolean hasDefaultQualifier(ICompilationUnit unit, IType type,
                                              IAnnotation[] annotations) throws JavaModelException {
        boolean hasExplicitDefault = false;
        boolean hasCustomQualifier = false;

        for (IAnnotation annotation : annotations) {
            // @Inject is not a qualifier; @Any is a built-in qualifier but not a custom one — skip both
            if (isMatchedAnnotation(unit, annotation, Constants.INJECT_FQ_NAME)
                || isMatchedAnnotation(unit, annotation, Constants.CDI_ANY_FQ_NAME)) {
                continue;
            }
            if (isMatchedAnnotation(unit, annotation, Constants.CDI_DEFAULT_FQ_NAME)) {
                hasExplicitDefault = true;
            } else if (DIUtils.isQualifier(annotation, unit, type)) {
                // Only count annotations that are actual CDI qualifiers (meta-annotated with @Qualifier)
                hasCustomQualifier = true;
            }
        }

        return hasExplicitDefault || !hasCustomQualifier;
    }

    /**
     * Finds the first annotation in {@code annotations} whose fully-qualified name
     * matches {@code annotationFQ} and returns it, or {@code null} if none matches.
     *
     * <p>This is the get-the-instance companion to
     * {@link #isMatchedAnnotation(ICompilationUnit, IAnnotation[], String)}, which
     * only returns a boolean. Use this overload when the caller needs the
     * {@link IAnnotation} object itself (e.g. to read its member values).
     *
     * @param unit the compilation unit used for import resolution
     * @param annotations the annotations to search through
     * @param annotationFQ the fully-qualified annotation name to look for
     * @return the first matching {@link IAnnotation}, or {@code null} if not found
     * @throws JavaModelException if JDT cannot inspect the annotations
     */
    public static IAnnotation getMatchedAnnotation(ICompilationUnit unit, IAnnotation[] annotations,
                                                   String annotationFQ) throws JavaModelException {
        for (IAnnotation annotation : annotations) {
            if (isMatchedAnnotation(unit, annotation, annotationFQ)) {
                return annotation;
            }
        }
        return null;
    }

    /**
     * Extracts the simple class name from a JDT type signature string.
     *
     * <p>Handles both simple reference types (e.g. {@code QDepartment;}) and
     * parameterized collection types whose element type is of interest
     * (e.g. {@code QList<QEmployee;>;} → {@code "Employee"}).
     * For a parameterized type the first (and typically only) type argument is
     * returned; for a simple reference type the reference name itself is returned.
     *
     * <p>This is intentionally a <em>simple-name</em> extraction — it does not
     * resolve fully-qualified names. Callers that need the fully-qualified type
     * name should use {@link JDTTypeUtils#getResolvedTypeArguments} instead.
     *
     * @param typeSignature a JDT type signature (e.g. from
     *            {@link IField#getTypeSignature()} or {@link IMethod#getReturnType()})
     * @return the simple class name extracted from the signature, or {@code null}
     *         if the signature is {@code null} or cannot be parsed
     */
    public static String getElementTypeSimpleName(String typeSignature) {
        if (typeSignature == null) {
            return null;
        }
        // Parameterized type: extract first type argument — e.g. QList<QEmployee;>;
        int angleOpen = typeSignature.indexOf('<');
        int angleClose = typeSignature.lastIndexOf('>');
        if (angleOpen != -1 && angleClose != -1) {
            String inner = typeSignature.substring(angleOpen + 1, angleClose);
            return getDataTypeName(inner);
        }
        // Simple reference type: QDepartment;
        return getDataTypeName(typeSignature);
    }

    /**
     * Returns {@code true} if the entity type uses field-based access, i.e. at
     * least one field on {@code type} directly carries {@code @Id} or
     * {@code @EmbeddedId}.
     *
     * <p>JPA access type is determined by the placement of {@code @Id} on the
     * declaring entity — no superclass walk is needed here.
     *
     * @param type the entity type to inspect
     * @param unit the compilation unit, used for import resolution
     * @param idFQ the fully-qualified name of {@code @Id}
     * @param embeddedIdFQ the fully-qualified name of {@code @EmbeddedId}
     * @return {@code true} if any field on {@code type} is annotated with
     *         {@code @Id} or {@code @EmbeddedId}
     * @throws JavaModelException if the Java model cannot be accessed
     */
    public static boolean isFieldBasedAccess(IType type, ICompilationUnit unit,
                                             String idFQ, String embeddedIdFQ) throws JavaModelException {
        for (IField field : type.getFields()) {
            if (isMatchedAnnotation(unit, field.getAnnotations(), idFQ)
                || isMatchedAnnotation(unit, field.getAnnotations(), embeddedIdFQ)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns {@code true} if {@code type} itself or any superclass in its
     * hierarchy declares a field with the given {@code fieldName}.
     * {@link TypeHierarchyUtils#collectSuperTypes} includes the starting type,
     * so fields declared directly on the entity are found without a separate check.
     *
     * @param type the type to start the search from (inclusive)
     * @param fieldName the simple field name to look for
     * @return {@code true} if a matching field is found in {@code type} or any superclass
     * @throws JavaModelException if the Java model cannot be accessed
     */
    public static boolean hasFieldInHierarchy(IType type, String fieldName) throws JavaModelException {
        Set<IType> hierarchy = new HashSet<>();
        TypeHierarchyUtils.collectSuperTypes(type, hierarchy);
        for (IType t : hierarchy) {
            IField field = t.getField(fieldName);
            if (field != null && field.exists()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns the JavaBeans property name for the given method if it qualifies as
     * a property getter: a non-static, no-argument method whose name follows
     * {@code get<Name>} or {@code is<Name>} conventions and whose return type is
     * not {@code void}. Returns {@code null} if any condition is not met.
     *
     * @param method the method to inspect
     * @return the property name (e.g. {@code "name"}), or {@code null} if not a getter
     * @throws JavaModelException if the Java model cannot be inspected
     */
    public static String getterPropertyName(IMethod method) throws JavaModelException {
        if (method.getNumberOfParameters() != 0
            || Flags.isStatic(method.getFlags())
            || JDTTypeUtils.isVoidReturnType(method)) {
            return null;
        }
        return getterPropertyName(method.getElementName());
    }

    /**
     * Derives a Java bean property name from a method name using
     * {@link Introspector#decapitalize}.
     * Returns {@code null} if the name does not follow getter conventions
     * ({@code get<Name>} or {@code is<Name>}).
     *
     * @param methodName the method name (e.g. {@code "getName"}, {@code "isActive"})
     * @return the property name (e.g. {@code "name"}, {@code "active"}), or {@code null}
     */
    public static String getterPropertyName(String methodName) {
        if (methodName == null) {
            return null;
        }
        if (methodName.startsWith("get") && methodName.length() > 3) {
            return Introspector.decapitalize(methodName.substring(3));
        }
        if (methodName.startsWith("is") && methodName.length() > 2) {
            return Introspector.decapitalize(methodName.substring(2));
        }
        return null;
    }

    /**
     * Checks whether a method name follows the setter naming convention, which is
     * {@code set} followed by an upper-case letter.
     *
     * @param methodName the method name (e.g. {@code "setName"})
     * @return true for {@code "setName"}, false for {@code "settings"} or {@code "set"}
     */
    public static boolean isSetterName(String methodName) {
        return methodName != null && methodName.length() > 3 && methodName.startsWith("set")
               && Character.isUpperCase(methodName.charAt(3));
    }

}
