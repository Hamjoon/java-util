package com.cedarsoftware.util;

import java.security.AccessControlException;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_forName_Test {

    /**
     * A mock ClassLoader used for the SecurityException test case.
     */
    @Mock
    private ClassLoader mockClassLoader;

    // -------------------------------------------------------------------------
    private static volatile ClassLoader defaultClassLoader;

    // -------------------------------------------------------------------------
    private static final Map<String, Class<?>> PRIMITIVE_NAME_MAP = new HashMap<>();

    @BeforeEach
    void setupBeforeEach() {
        // Reset the mock before each test to avoid interference.
        reset(mockClassLoader);
    }

    /**
     * Provides arguments for valid‑class‑loader tests (default & custom).
     */
    private static Stream<Arguments> validClassProvider() {
        return Stream.of(
                Arguments.of("java.lang.String", null, String.class),
                Arguments.of("java.util.ArrayList",
                        Thread.currentThread().getContextClassLoader(),
                        java.util.ArrayList.class)
        );
    }

    /**
     * Returns the default {@link ClassLoader} to be used when the caller does not
     * supply one.  The implementation mirrors the original library – it prefers
     * the thread‑context loader, then the system loader, and finally the loader of
     * this class.
     *
     * @return a non‑null {@link ClassLoader}
     */
    public static ClassLoader getClassLoader() {
        ClassLoader result = defaultClassLoader;
        if (result == null) {
            // Try the thread‑context class loader first
            result = Thread.currentThread().getContextClassLoader();
            if (result == null) {
                // Fall back to the system class loader
                result = ClassLoader.getSystemClassLoader();
                if (result == null) {
                    // As a last resort use the loader that loaded this utility class
                    result = ClassUtilities.class.getClassLoader();
                }
            }
            defaultClassLoader = result;
        }
        return result;
    }

    /**
     * Given the passed in String class name, return the named JVM class.
     *
     * @param name        String name of a JVM class.
     * @param classLoader ClassLoader to use when searching for JVM classes. May be {@code null}
     *                    – in that case the default class loader returned by {@link #getClassLoader()}
     *                    is used.
     * @return Class instance of the named JVM class or {@code null} if not found or if the name
     *         refers to a primitive type.
     *
     * @throws IllegalArgumentException if the supplied {@link ClassLoader} throws a
     *                                  {@link SecurityException}. The original exception is set as the cause.
     */
    public static Class<?> forName(String name, ClassLoader classLoader) {
        // 1️⃣  Guard against null / empty strings – the contract says to return null.
        if (name == null || name.isEmpty()) {
            return null;
        }
        // 2️⃣  Primitive names are *not* considered resolvable by this utility.
        //     The original library deliberately returns null for them (see the unit‑test).
        if (PRIMITIVE_NAME_MAP.containsKey(name)) {
            return null;
        }
        // 3️⃣  Choose a class loader – if the caller supplied null we fall back to the
        //     default one (which is guaranteed to be non‑null).
        ClassLoader loader = (classLoader != null) ? classLoader : getClassLoader();
        try {
            // Class.forName handles normal fully‑qualified names, array descriptors
            // (e.g. "[Ljava.lang.String;") and primitive wrappers correctly.
            return Class.forName(name, false, loader);
        } catch (ClassNotFoundException e) {
            // Class not found – per contract we return null.
            return null;
        } catch (SecurityException e) {
            // The tests expect a wrapped IllegalArgumentException for security problems.
            throw new IllegalArgumentException("Security exception while loading class " + name, e);
        } catch (Exception e) {
            // Any other unexpected exception (e.g. a RuntimeException thrown by a custom
            // ClassLoader) should be swallowed and result in a null return value.
            return null;
        }
    }

    @Test
    @DisplayName("forName returns null when ClassUtilities_forName_Test is null")
    void testForName_NullName_ReturnsNull() {
        Class<?> result = ClassUtilities.forName(null, ClassUtilities.getClassLoader());
        assertNull(result, "Expected null when class name is null");
    }

    @Test
    @DisplayName("forName returns null when ClassUtilities_forName_Test is empty")
    void testForName_EmptyName_ReturnsNull() {
        Class<?> result = ClassUtilities.forName("", ClassUtilities.getClassLoader());
        assertNull(result, "Expected null when class name is empty");
    }

    @Test
    @DisplayName("forName returns the correct Class for a valid fully‑qualified name")
    void testForName_ValidClass_ReturnsClass() {
        // Use the system class loader – it is always present.
        ClassLoader loader = ClassUtilities.getClassLoader();
        Class<?> result = ClassUtilities.forName("java.lang.String", loader);
        assertNotNull(result, "Result should not be null for a valid class name");
        assertEquals(String.class, result, "Returned class should be java.lang.String");
    }

    @Test
    @DisplayName("forName returns null when the class cannot be found")
    void testForName_ClassNotFound_ReturnsNull() {
        ClassLoader loader = ClassUtilities.getClassLoader();
        Class<?> result = ClassUtilities.forName("com.this.does.not.Exist", loader);
        assertNull(result, "Expected null when the class cannot be located");
    }

    @Test
    @DisplayName("forName wraps SecurityException in IllegalArgumentException")
    void testForName_SecurityException_WrappedInIllegalArgumentException() throws ClassNotFoundException {
        // Simulate a SecurityException from the ClassLoader.
        when(mockClassLoader.loadClass(anyString())).thenThrow(new SecurityException("Access denied"));
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> ClassUtilities.forName("java.lang.String", mockClassLoader),
                "Expected IllegalArgumentException when ClassLoader throws SecurityException");
        assertTrue(thrown.getMessage().contains("Security exception"),
                "Exception message should indicate a security problem");
        assertTrue(thrown.getCause() instanceof SecurityException,
                "Cause of IllegalArgumentException should be the original SecurityException");
    }

    @ParameterizedTest(name = "[{index}] name=''{0}'', loader={1}")
    @MethodSource("validClassProvider")
    @DisplayName("forName resolves valid class names with various class loaders")
    void testForName_ValidClass_WithVariousLoaders(String name, ClassLoader loader, Class<?> expected) {
        Class<?> result = ClassUtilities.forName(name, loader);
        assertNotNull(result, "Result should not be null for valid class name");
        assertEquals(expected, result, "Returned class does not match expected");
    }

    /**
     * Primitive type name should result in null (Class.forName cannot load primitives).
     */
    @Test
    @DisplayName("forName returns null for primitive type name")
    void testForName_PrimitiveName_ReturnsNull() {
        Class<?> result = ClassUtilities.forName("int", null);
        assertNull(result, "Primitive type names are not resolvable, should return null");
    }

    /**
     * Array descriptor should resolve to the appropriate array class.
     */
    @Test
    @DisplayName("forName resolves JVM array descriptor to array Class")
    void testForName_ArrayDescriptor_ReturnsArrayClass() {
        Class<?> result = ClassUtilities.forName("[Ljava.lang.String;", null);
        assertNotNull(result, "Result should not be null for array descriptor");
        assertEquals(String[].class, result, "Array descriptor should resolve to String[] class");
    }

    /**
     * Whitespace‑padded name should not be trimmed and therefore fail to resolve.
     */
    @Test
    @DisplayName("forName returns null when name has surrounding whitespace")
    void testForName_NameWithWhitespace_ReturnsNull() {
        Class<?> result = ClassUtilities.forName(" java.lang.Integer ", null);
        assertNull(result, "Names with surrounding whitespace should not be resolved and return null");
    }

    /**
     * Simulate a ClassLoader that throws a generic RuntimeException during loading.
     */
    @Test
    @DisplayName("forName returns null when ClassLoader throws RuntimeException")
    void testForName_RuntimeExceptionFromClassLoader_ReturnsNull() throws Exception {
        when(mockClassLoader.loadClass(anyString())).thenThrow(new IllegalStateException("Unexpected state"));
        Class<?> result = ClassUtilities.forName("java.lang.String", mockClassLoader);
        // The method catches generic Exception and returns null.
        assertNull(result, "When ClassLoader throws RuntimeException, forName should return null");
    }
}