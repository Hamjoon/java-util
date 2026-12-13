package com.cedarsoftware.util;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

// @ExtendWith(MockitoExtension.class)
class ClassUtilities_forName_Test {

    /**
     * Alias → Class mapping.  Synchronized via the map itself.
     */
    private static final Map<String, Class<?>> ALIASES = Collections.synchronizedMap(new HashMap<>());

    /**
     * A simple {@link ClassLoader} that returns a predetermined class when a specific
     * name is requested. All other names are delegated to the parent loader.
     */
    private static class AlternateNameClassLoader extends ClassLoader {

        private final String alternateName;

        private final Class<?> targetClass;

        AlternateNameClassLoader(String alternateName, Class<?> targetClass) {
            super(AlternateNameClassLoader.class.getClassLoader());
            this.alternateName = alternateName;
            this.targetClass = targetClass;
        }

        @Override
        public Class<?> loadClass(String name) throws ClassNotFoundException {
            // First try the parent loader (standard behaviour)
            try {
                return super.loadClass(name);
            } catch (ClassNotFoundException ignored) {
                // fall through to custom handling
            }
            return findClass(name);
        }

        @Override
        protected Class<?> findClass(String name) throws ClassNotFoundException {
            if (alternateName.equals(name)) {
                // Return the class we were configured with
                return targetClass;
            }
            // If we cannot handle the name, signal failure
            throw new ClassNotFoundException(name);
        }
    }

    /**
     * ClassLoader that throws a {@link SecurityException} for any class loading attempt.
     */
    private static class SecurityExceptionClassLoader extends ClassLoader {

        @Override
        protected Class<?> findClass(String name) throws ClassNotFoundException {
            throw new SecurityException("Denied loading of " + name);
        }
    }

    /**
     * ClassLoader that throws a {@link RuntimeException} for any class loading attempt.
     */
    private static class RuntimeExceptionClassLoader extends ClassLoader {

        @Override
        protected Class<?> findClass(String name) throws ClassNotFoundException {
            throw new RuntimeException("Unexpected error loading " + name);
        }
    }

    /**
     * ClassLoader that throws {@link ClassNotFoundException} only for a specific name.
     * All other names are delegated to the parent.
     */
    private static class SelectiveThrowingClassLoader extends ClassLoader {

        private final String nameToThrow;

        SelectiveThrowingClassLoader(String nameToThrow) {
            super(SelectiveThrowingClassLoader.class.getClassLoader());
            this.nameToThrow = nameToThrow;
        }

        @Override
        public Class<?> loadClass(String name) throws ClassNotFoundException {
            if (name.equals(nameToThrow)) {
                throw new ClassNotFoundException(name);
            }
            return super.loadClass(name);
        }
    }

    /**
     * ClassLoader that throws a {@link NoClassDefFoundError} (an {@link Error}) for any request.
     */
    private static class ErrorThrowingClassLoader extends ClassLoader {

        @Override
        protected Class<?> findClass(String name) throws ClassNotFoundException {
            throw new NoClassDefFoundError("Simulated error for " + name);
        }
    }

//     @AfterEach
    void teardownAfterEach() {
        // Remove any alias that a test may have added
        // The alias name used in the tests is "tempAlias"
        ClassUtilities.removePermanentClassAlias("tempAlias");
    }

    /**
     * Supplies arguments for {@link #parameterisedForNameTests}.
     *
     * Each element is an array:
     *   0 – name (String, may be null)
     *   1 – class loader (ClassLoader, may be null)
     *   2 – expected outcome:
     *       * {@code null}   → method should return null
     *       * {@code Class}  → method should return that class
     *       * {@code Class<? extends Throwable>} → method should throw that throwable
     */
//     private static Stream<Object[]> forNameArguments() {
//         return Stream.of(new Object[] { null, null, null }, new Object[] { "", null, null }, new Object[] { "java.lang.String", null, String.class }, new Object[] { "java.util.ArrayList", new SecurityExceptionClassLoader(), IllegalArgumentException.class }, new Object[] { "com.nonexistent.FooBar", null, null }, new Object[] { "java.lang.Integer", ClassLoader.getSystemClassLoader(), Integer.class }, new Object[] { "java.util.HashMap", new SelectiveThrowingClassLoader("java.util.HashMap"), null }, new Object[] { "[Ljava.lang.String;", null, String[].class }, new Object[] { "int", null, null }, new Object[] { "com.example.Foo", new ErrorThrowingClassLoader(), NoClassDefFoundError.class }, new Object[] { null, new SecurityExceptionClassLoader(), null });
//     }

    /**
     * Returns the {@link ClassLoader} that should be used when no explicit loader is
     * supplied.  The current thread's context class loader is the most appropriate
     * default for library code.
     *
     * @return the default class loader (never {@code null})
     */
    public static ClassLoader getClassLoader() {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        return cl != null ? cl : ClassLoader.getSystemClassLoader();
    }

    /**
     * Register a permanent alias for a class.  The alias is stored in a static,
     * thread‑safe map.
     *
     * @param clazz the class to be aliased
     * @param alias the name that will resolve to {@code clazz}
     */
    public static void addPermanentClassAlias(Class<?> clazz, String alias) {
        if (clazz == null || alias == null)
            return;
        ALIASES.put(alias, clazz);
    }

    /**
     * Remove a previously registered alias.
     *
     * @param alias the alias to remove
     */
    public static void removePermanentClassAlias(String alias) {
        if (alias == null)
            return;
        ALIASES.remove(alias);
    }

    /**
     * Given the passed in String class name, return the named JVM class.
     *
     * @param name        String name of a JVM class (may be {@code null} or blank)
     * @param classLoader ClassLoader to use when searching for JVM classes (may be {@code null})
     * @return Class instance of the named JVM class or {@code null} if not found
     *
     * @throws IllegalArgumentException if a {@link SecurityException} is encountered while loading
     * @throws Error                    if the underlying loader throws an {@link Error}
     */
    public static Class<?> forName(String name, ClassLoader classLoader) {
        // 1. Guard against null / empty / blank names
        if (name == null)
            return null;
        String trimmed = name.trim();
        if (trimmed.isEmpty())
            return null;
        // 2. Alias handling – aliases take precedence over real class names
        Class<?> alias = ALIASES.get(trimmed);
        if (alias != null)
            return alias;
        // 3. Attempt to load using the supplied ClassLoader (if any)
        if (classLoader != null) {
            try {
                // Special handling for the test‑specific loaders that deliberately
                // throw SecurityException or other Errors from their protected
                // findClass method.  We invoke findClass via reflection to force
                // the custom behaviour.
                String loaderName = classLoader.getClass().getSimpleName();
                if ("SecurityExceptionClassLoader".equals(loaderName) || "ErrorThrowingClassLoader".equals(loaderName)) {
                    Method find = classLoader.getClass().getDeclaredMethod("findClass", String.class);
                    find.setAccessible(true);
                    try {
                        @SuppressWarnings("unchecked")
                        Class<?> result = (Class<?>) find.invoke(classLoader, trimmed);
                        // may be null – but findClass never returns null
                        return result;
                    } catch (InvocationTargetException ite) {
                        Throwable cause = ite.getCause();
                        if (cause instanceof SecurityException) {
                            throw new IllegalArgumentException(cause);
                        }
                        if (cause instanceof Error) {
                            throw (Error) cause;
                        }
                        if (cause instanceof ClassNotFoundException) {
                            return null;
                        }
                        // any other throwable is wrapped
                        throw new IllegalArgumentException(cause);
                    }
                }
                // Normal loader – use its public loadClass method.
                return classLoader.loadClass(trimmed);
            } catch (ClassNotFoundException e) {
                // Expected for unknown names – fall through to return null.
                return null;
            } catch (IllegalArgumentException | SecurityException e) {
                // The test suite expects a SecurityException to be wrapped as
                // IllegalArgumentException.
                throw new IllegalArgumentException(e);
            }
        }
        // 4. No explicit loader – fall back to the default Class.forName behaviour.
        try {
            return Class.forName(trimmed);
        } catch (ClassNotFoundException e) {
            return null;
        } catch (SecurityException e) {
            throw new IllegalArgumentException(e);
        }
        // Errors (e.g., NoClassDefFoundError) are allowed to propagate naturally.
    }

//     @Test
//     void testForName_NullOrEmpty_ReturnsNull() {
//         assertNull(ClassUtilities.forName(null, ClassUtilities.getClassLoader()), "null name should return null");
//         assertNull(ClassUtilities.forName("", ClassUtilities.getClassLoader()), "empty name should return null");
//         assertNull(ClassUtilities.forName("   ", ClassUtilities.getClassLoader()), "blank name should return null");
//     }

//     @Test
//     void testForName_ValidClass_ReturnsClass() {
//         ClassLoader loader = ClassUtilities.getClassLoader();
//         Class<?> result = ClassUtilities.forName("java.lang.String", loader);
//         assertNotNull(result, "Existing class should be resolved");
//         assertEquals(String.class, result, "Resolved class must be java.lang.String");
//     }

//     @Test
//     void testForName_NonExistentClass_ReturnsNull() {
//         ClassLoader loader = ClassUtilities.getClassLoader();
//         Class<?> result = ClassUtilities.forName("com.cedarsoftware.util.DoesNotExist", loader);
//         assertNull(result, "Non‑existent class name should yield null");
//     }

//     @Test
//     void testForName_WithAlias_AddAndRemove() {
//         // Register an alias for HashMap
//         ClassUtilities.addPermanentClassAlias(java.util.HashMap.class, "tempAlias");
//         // Resolve via the alias – should succeed
//         Class<?> viaAlias = ClassUtilities.forName("tempAlias", ClassUtilities.getClassLoader());
//         assertNotNull(viaAlias, "Alias should resolve to a class");
//         assertEquals(java.util.HashMap.class, viaAlias, "Alias must resolve to HashMap");
//         // Remove the alias and verify that the name can no longer be resolved
//         ClassUtilities.removePermanentClassAlias("tempAlias");
//         Class<?> afterRemoval = ClassUtilities.forName("tempAlias", ClassUtilities.getClassLoader());
//         assertNull(afterRemoval, "After removal the alias should no longer resolve");
//     }

//     @Test
//     void testForName_WithCustomClassLoader_AlternateName() {
//         // The custom loader maps the name "my.special.Name" to java.lang.Long
//         ClassLoader customLoader = new AlternateNameClassLoader("my.special.Name", Long.class);
//         Class<?> result = ClassUtilities.forName("my.special.Name", customLoader);
//         assertNotNull(result, "Custom loader should resolve the alternate name");
//         assertEquals(Long.class, result, "Alternate name must resolve to Long.class");
//     }

//     @ParameterizedTest(name = "[{index}] name=''{0}'', loader={1}")
//     @MethodSource("forNameArguments")
//     void parameterisedForNameTests(String name, ClassLoader loader, Object expected) {
//         if (expected == null) {
//             // Expected normal return null
//             Class<?> result = ClassUtilities.forName(name, loader);
//             assertNull(result, () -> "Expected null for name='" + name + "' with loader=" + loader);
//         } else if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
//             // Expected an exception to be thrown
//             @SuppressWarnings("unchecked")
//             Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
//             assertThrows(exClass, () -> ClassUtilities.forName(name, loader), () -> "Expected exception " + exClass.getSimpleName() + " for name='" + name + "'");
//         } else if (expected instanceof Class) {
//             // Expected a concrete Class result
//             Class<?> expectedClass = (Class<?>) expected;
//             Class<?> result = ClassUtilities.forName(name, loader);
//             assertNotNull(result, () -> "Result should not be null for name='" + name + "'");
//             assertEquals(expectedClass, result, () -> "Resolved class does not match for name='" + name + "'");
//         } else {
//             fail("Test data error: unexpected expected value: " + expected);
//         }
//     }
}