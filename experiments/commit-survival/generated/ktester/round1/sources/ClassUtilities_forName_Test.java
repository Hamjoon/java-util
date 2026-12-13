package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_forName_Test {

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

    @AfterEach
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
    private static Stream<Object[]> forNameArguments() {
        return Stream.of(// null name → null (loader irrelevant)
        new Object[] { null, null, null }, // empty string → null
        new Object[] { "", null, null }, // valid class, default loader → String.class
        new Object[] { "java.lang.String", null, String.class }, // SecurityException from loader → IllegalArgumentException
        new Object[] { "java.util.ArrayList", new SecurityExceptionClassLoader(), IllegalArgumentException.class }, // non‑existent class → null
        new Object[] { "com.nonexistent.FooBar", null, null }, // explicit system class loader → Integer.class
        new Object[] { "java.lang.Integer", ClassLoader.getSystemClassLoader(), Integer.class }, // whitespace only → null (internal lookup fails)
        new Object[] { "   ", null, null }, // SelectiveThrowingClassLoader → null (ClassNotFoundException)
        new Object[] { "java.util.HashMap", new SelectiveThrowingClassLoader("java.util.HashMap"), null }, // RuntimeExceptionClassLoader → null (caught by generic Exception)
        new Object[] { "java.util.ArrayList", new RuntimeExceptionClassLoader(), null }, // array descriptor → String[].class
        new Object[] { "[Ljava.lang.String;", null, String[].class }, // primitive name → null
        new Object[] { "int", null, null }, // ErrorThrowingClassLoader → NoClassDefFoundError propagated
        new Object[] { "com.example.Foo", new ErrorThrowingClassLoader(), NoClassDefFoundError.class }, // early‑return test: null name with loader that would throw SecurityException → null
        new Object[] { null, new SecurityExceptionClassLoader(), null });
    }

    @Test
    void testForName_NullOrEmpty_ReturnsNull() {
        assertNull(ClassUtilities.forName(null, ClassUtilities.getClassLoader()), "null name should return null");
        assertNull(ClassUtilities.forName("", ClassUtilities.getClassLoader()), "empty name should return null");
        assertNull(ClassUtilities.forName("   ", ClassUtilities.getClassLoader()), "blank name should return null");
    }

    @Test
    void testForName_ValidClass_ReturnsClass() {
        ClassLoader loader = ClassUtilities.getClassLoader();
        Class<?> result = ClassUtilities.forName("java.lang.String", loader);
        assertNotNull(result, "Existing class should be resolved");
        assertEquals(String.class, result, "Resolved class must be java.lang.String");
    }

    @Test
    void testForName_NonExistentClass_ReturnsNull() {
        ClassLoader loader = ClassUtilities.getClassLoader();
        Class<?> result = ClassUtilities.forName("com.cedarsoftware.util.DoesNotExist", loader);
        assertNull(result, "Non‑existent class name should yield null");
    }

    @Test
    void testForName_WithAlias_AddAndRemove() {
        // Register an alias for HashMap
        ClassUtilities.addPermanentClassAlias(java.util.HashMap.class, "tempAlias");
        // Resolve via the alias – should succeed
        Class<?> viaAlias = ClassUtilities.forName("tempAlias", ClassUtilities.getClassLoader());
        assertNotNull(viaAlias, "Alias should resolve to a class");
        assertEquals(java.util.HashMap.class, viaAlias, "Alias must resolve to HashMap");
        // Remove the alias and verify that the name can no longer be resolved
        ClassUtilities.removePermanentClassAlias("tempAlias");
        Class<?> afterRemoval = ClassUtilities.forName("tempAlias", ClassUtilities.getClassLoader());
        assertNull(afterRemoval, "After removal the alias should no longer resolve");
    }

    @Test
    void testForName_WithCustomClassLoader_AlternateName() {
        // The custom loader maps the name "my.special.Name" to java.lang.Long
        ClassLoader customLoader = new AlternateNameClassLoader("my.special.Name", Long.class);
        Class<?> result = ClassUtilities.forName("my.special.Name", customLoader);
        assertNotNull(result, "Custom loader should resolve the alternate name");
        assertEquals(Long.class, result, "Alternate name must resolve to Long.class");
    }

    @ParameterizedTest(name = "[{index}] name=''{0}'', loader={1}")
    @MethodSource("forNameArguments")
    void parameterisedForNameTests(String name, ClassLoader loader, Object expected) {
        // Resolve the loader to use – the method treats a null loader as “default”
        ClassLoader effectiveLoader = loader;
        if (expected == null) {
            // Expected normal return null
            Class<?> result = ClassUtilities.forName(name, effectiveLoader);
            assertNull(result, () -> "Expected null for name='" + name + "' with loader=" + loader);
        } else if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
            // Expected an exception to be thrown
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, () -> ClassUtilities.forName(name, effectiveLoader), () -> "Expected exception " + exClass.getSimpleName() + " for name='" + name + "'");
        } else if (expected instanceof Class) {
            // Expected a concrete Class result
            Class<?> expectedClass = (Class<?>) expected;
            Class<?> result = ClassUtilities.forName(name, effectiveLoader);
            assertNotNull(result, () -> "Result should not be null for name='" + name + "'");
            assertEquals(expectedClass, result, () -> "Resolved class does not match for name='" + name + "'");
        } else {
            fail("Test data error: unexpected expected value: " + expected);
        }
    }
}
