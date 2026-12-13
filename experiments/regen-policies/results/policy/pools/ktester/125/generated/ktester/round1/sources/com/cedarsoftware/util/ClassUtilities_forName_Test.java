package com.cedarsoftware.util;

import java.util.HashMap;
import java.util.Map;
import java.util.Collections;

// @ExtendWith(MockitoExtension.class)
class ClassUtilities_forName_Test {

    /**
     * A mock ClassLoader used for the SecurityException test case.
     */
//     @Mock
    private ClassLoader mockClassLoader;

    // -------------------------------------------------------------------------
    private static volatile ClassLoader defaultClassLoader;

    // -------------------------------------------------------------------------
    private static final Map<String, Class<?>> PRIMITIVE_NAME_MAP = new HashMap<>();

//     @BeforeEach
    void setupBeforeEach() {
        // Reset the mock before each test to avoid interference.
//         reset(mockClassLoader);
    }

    /**
     * Provides arguments for valid‑class‑loader tests (default & custom).
     */
//     private static Stream<Arguments> validClassProvider() {
//         return Stream.of(Arguments.of("java.lang.String", null, String.class), Arguments.of("java.util.ArrayList", Thread.currentThread().getContextClassLoader(), java.util.ArrayList.class));
//     }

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
            // 1. Thread‑context class loader
            result = Thread.currentThread().getContextClassLoader();
            // 2. System class loader
            if (result == null)
                result = ClassLoader.getSystemClassLoader();
            // 3. Loader that loaded this utility class
            if (result == null)
                result = ClassUtilities.class.getClassLoader();
            // cache for future calls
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
        // 1️⃣ Guard against null / empty strings – contract says to return null.
        if (name == null || name.isEmpty())
            return null;
        // 2️⃣ Primitive names are not resolvable by this utility.
        if (PRIMITIVE_NAME_MAP.containsKey(name))
            return null;
        // 3️⃣ Choose a class loader – fall back to the default one if null.
        ClassLoader loader = (classLoader != null) ? classLoader : getClassLoader();
        try {
            // Array descriptors (e.g. "[Ljava.lang.String;") must be handled by
            // Class.forName because ClassLoader.loadClass cannot resolve them.
            if (name.charAt(0) == '[')
                return Class.forName(name, false, loader);
            // Normal fully‑qualified class name – delegate to the supplied loader.
            return loader.loadClass(name);
        } catch (ClassNotFoundException e) {
            // Class not found – per contract we return null.
            return null;
        } catch (SecurityException e) {
            // Wrap the security problem as required by the tests.
            throw new IllegalArgumentException("Security exception while loading class " + name, e);
        } catch (Exception e) {
            // Any other unexpected exception results in a null return.
            return null;
        }
    }

//     @Test
//     @DisplayName("forName returns null when ClassUtilities_forName_Test is null")
//     void testForName_NullName_ReturnsNull() {
//         Class<?> result = ClassUtilities.forName(null, ClassUtilities.getClassLoader());
//         assertNull(result, "Expected null when class name is null");
//     }

//     @Test
//     @DisplayName("forName returns null when ClassUtilities_forName_Test is empty")
//     void testForName_EmptyName_ReturnsNull() {
//         Class<?> result = ClassUtilities.forName("", ClassUtilities.getClassLoader());
//         assertNull(result, "Expected null when class name is empty");
//     }

//     @Test
//     @DisplayName("forName returns the correct Class for a valid fully‑qualified name")
//     void testForName_ValidClass_ReturnsClass() {
//         // Use the system class loader – it is always present.
//         ClassLoader loader = ClassUtilities.getClassLoader();
//         Class<?> result = ClassUtilities.forName("java.lang.String", loader);
//         assertNotNull(result, "Result should not be null for a valid class name");
//         assertEquals(String.class, result, "Returned class should be java.lang.String");
//     }

//     @Test
//     @DisplayName("forName returns null when the class cannot be found")
//     void testForName_ClassNotFound_ReturnsNull() {
//         ClassLoader loader = ClassUtilities.getClassLoader();
//         Class<?> result = ClassUtilities.forName("com.this.does.not.Exist", loader);
//         assertNull(result, "Expected null when the class cannot be located");
//     }

//     @Test
//     @DisplayName("forName wraps SecurityException in IllegalArgumentException")
//     void testForName_SecurityException_WrappedInIllegalArgumentException() throws ClassNotFoundException {
//         // Simulate a SecurityException from the ClassLoader.
//         when(mockClassLoader.loadClass(anyString())).thenThrow(new SecurityException("Access denied"));
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.forName("java.lang.String", mockClassLoader), "Expected IllegalArgumentException when ClassLoader throws SecurityException");
//         assertTrue(thrown.getMessage().contains("Security exception"), "Exception message should indicate a security problem");
//         assertTrue(thrown.getCause() instanceof SecurityException, "Cause of IllegalArgumentException should be the original SecurityException");
//     }

//     @ParameterizedTest(name = "[{index}] name=''{0}'', loader={1}")
//     @MethodSource("validClassProvider")
//     @DisplayName("forName resolves valid class names with various class loaders")
//     void testForName_ValidClass_WithVariousLoaders(String name, ClassLoader loader, Class<?> expected) {
//         Class<?> result = ClassUtilities.forName(name, loader);
//         assertNotNull(result, "Result should not be null for valid class name");
//         assertEquals(expected, result, "Returned class does not match expected");
//     }

    /**
     * Primitive type name should result in null (Class.forName cannot load primitives).
     */
//     @Test
//     @DisplayName("forName returns null for primitive type name")
//     void testForName_PrimitiveName_ReturnsNull() {
//         Class<?> result = ClassUtilities.forName("int", null);
//         assertNull(result, "Primitive type names are not resolvable, should return null");
//     }

    /**
     * Array descriptor should resolve to the appropriate array class.
     */
//     @Test
//     @DisplayName("forName resolves JVM array descriptor to array Class")
//     void testForName_ArrayDescriptor_ReturnsArrayClass() {
//         Class<?> result = ClassUtilities.forName("[Ljava.lang.String;", null);
//         assertNotNull(result, "Result should not be null for array descriptor");
//         assertEquals(String[].class, result, "Array descriptor should resolve to String[] class");
//     }

    /**
     * Whitespace‑padded name should not be trimmed and therefore fail to resolve.
     */
//     @Test
//     @DisplayName("forName returns null when name has surrounding whitespace")
//     void testForName_NameWithWhitespace_ReturnsNull() {
//         Class<?> result = ClassUtilities.forName(" java.lang.Integer ", null);
//         assertNull(result, "Names with surrounding whitespace should not be resolved and return null");
//     }

    /**
     * Simulate a ClassLoader that throws a generic RuntimeException during loading.
     */
//     @Test
//     @DisplayName("forName returns null when ClassLoader throws RuntimeException")
//     void testForName_RuntimeExceptionFromClassLoader_ReturnsNull() throws Exception {
//         when(mockClassLoader.loadClass(anyString())).thenThrow(new IllegalStateException("Unexpected state"));
//         Class<?> result = ClassUtilities.forName("java.lang.String", mockClassLoader);
//         // The method catches generic Exception and returns null.
//         assertNull(result, "When ClassLoader throws RuntimeException, forName should return null");
//     }
}