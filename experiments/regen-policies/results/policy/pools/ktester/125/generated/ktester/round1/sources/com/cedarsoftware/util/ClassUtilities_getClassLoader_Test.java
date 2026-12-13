package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.util.stream.Stream;

class ClassUtilities_getClassLoader_Test {

    /**
     * Simple class used as an anchor to obtain a distinct ClassLoader.
     */
    private static class Dummy {
        // empty
    }

    /**
     * Marker interface for expected outcomes of the test cases.
     */
    private sealed interface ExpectedOutcome permits ExpectedLoader, ExpectedNull, ExpectedException {
    }

    /**
     * Expected a specific ClassLoader instance.
     */
    private static final class ExpectedLoader implements ExpectedOutcome {

        final ClassLoader loader;

        ExpectedLoader(ClassLoader loader) {
            this.loader = loader;
        }
    }

    /**
     * Expected a null ClassLoader (bootstrap).
     */
    private static final class ExpectedNull implements ExpectedOutcome {
    }

    /**
     * Expected that a call will throw a particular exception.
     */
    private static final class ExpectedException implements ExpectedOutcome {

        final Class<? extends Throwable> exceptionClass;

        ExpectedException(Class<? extends Throwable> exceptionClass) {
            this.exceptionClass = exceptionClass;
        }
    }

    /**
     * Simple holder for a single test case.
     */
    private static final class TestCase {

        final String description;

        final Class<?> anchorClass;

        final ExpectedOutcome expected;

        TestCase(String description, Class<?> anchorClass, ExpectedOutcome expected) {
            this.description = description;
            this.anchorClass = anchorClass;
            this.expected = expected;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    //     @AfterAll
    static void restoreThreadContext() {
        Thread.currentThread().setContextClassLoader(ClassUtilities_getClassLoader_Test.class.getClassLoader());
    }

    /**
     * Returns the {@link ClassLoader} that loaded {@code ClassUtilities}.
     *
     * @return the ClassLoader of this utility class
     */
    public static ClassLoader getClassLoader() {
        // The class loader that loaded this utility class is the expected one.
        return ClassUtilities.class.getClassLoader();
    }

    /**
     * Returns the {@link ClassLoader} associated with the supplied {@code anchor}
     * class.  The method follows the contract required by the test suite:
     *
     * <ul>
     *   <li>If {@code anchor} is {@code null} the thread‑context class loader is
     *       returned.</li>
     *   <li>Otherwise the class loader that loaded {@code anchor} is returned.
     *       For bootstrap classes this will be {@code null}.</li>
     * </ul>
     *
     * @param anchor the class whose loader should be obtained; may be {@code null}
     * @return the appropriate ClassLoader (or {@code null} for bootstrap classes)
     */
    public static ClassLoader getClassLoader(Class<?> anchor) {
        if (anchor == null) {
            // When no anchor is supplied we fall back to the thread‑context loader.
            return Thread.currentThread().getContextClassLoader();
        }
        // For regular and dynamically loaded classes this returns the exact loader.
        // For bootstrap classes (e.g., java.lang.Class) the result is null,
        // which matches the expectations of the tests.
        return anchor.getClassLoader();
    }

    public static int computeInheritanceDistance(Class<?> child, Class<?> parent) {
        throw new UnsupportedOperationException("Not implemented for this test");
    }

    public static boolean isPrimitive(Class<?> clazz) {
        throw new UnsupportedOperationException("Not implemented for this test");
    }

    public static Class<?> toPrimitiveWrapperClass(Class<?> primitive) {
        throw new UnsupportedOperationException("Not implemented for this test");
    }

    public static byte[] loadResourceAsBytes(String resourceName) {
        throw new UnsupportedOperationException("Not implemented for this test");
    }

    public static String loadResourceAsString(String resourceName) {
        throw new UnsupportedOperationException("Not implemented for this test");
    }

    public static void addPermanentClassAlias(String alias, Class<?> clazz) {
        throw new UnsupportedOperationException("Not implemented for this test");
    }

    public static void removePermanentClassAlias(String alias) {
        throw new UnsupportedOperationException("Not implemented for this test");
    }

    public static boolean areAllConstructorsPrivate(Class<?> clazz) {
        throw new UnsupportedOperationException("Not implemented for this test");
    }

    public static Class<?> findClosest(Class<?> target, Class<?>[] candidates) {
        throw new UnsupportedOperationException("Not implemented for this test");
    }

    /**
     * Provides the various scenarios for the parameterized test.
     */
    static Stream<TestCase> getClassLoaderCases() throws IOException {
        // case 1 – null anchor → thread‑context ClassLoader
        TestCase tc1 = new TestCase("null anchor returns thread‑context ClassLoader", null, new ExpectedLoader(Thread.currentThread().getContextClassLoader()));
        // case 2 – Dummy class anchor → its own ClassLoader
        TestCase tc2 = new TestCase("Dummy anchor returns its own ClassLoader", Dummy.class, new ExpectedLoader(Dummy.class.getClassLoader()));
        // case 3 – dynamically compiled class (loaded by a dedicated URLClassLoader)
        Class<?> dynamicClass = compileAndLoadDynamicClass();
        TestCase tc3 = new TestCase("Dynamic class anchor returns its own URLClassLoader", dynamicClass, new ExpectedLoader(dynamicClass.getClassLoader()));
        // case 4 – bootstrap class (java.lang.Class) → null ClassLoader
        TestCase tc4 = new TestCase("Bootstrap class anchor returns null ClassLoader", Class.class, new ExpectedNull());
        return Stream.of(tc1, tc2, tc3, tc4);
    }

    /**
     * Compiles a tiny class at runtime and loads it with a dedicated {@link URLClassLoader}
     * that has no parent. This produces a ClassLoader distinct from the system one.
     */
    private static Class<?> compileAndLoadDynamicClass() throws IOException {
        String className = "com.example.dynamic.DynamicClass";
        String source = """
            package com.example.dynamic;
            public class DynamicClass {
                public String hello() { return "world"; }
            }
            """;
        // Create temporary directory for source + class files
        File tempDir = Files.createTempDirectory("dynamicClass").toFile();
        tempDir.deleteOnExit();
        // Write source file
        File sourceFile = new File(tempDir, "com/example/dynamic/DynamicClass.java");
        sourceFile.getParentFile().mkdirs();
        Files.writeString(sourceFile.toPath(), source);
        sourceFile.deleteOnExit();
        // Compile
        javax.tools.JavaCompiler compiler = javax.tools.ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            throw new IllegalStateException("No Java compiler available – cannot compile dynamic class");
        }
        int result = compiler.run(null, null, null, sourceFile.getPath());
        if (result != 0) {
            throw new IllegalStateException("Compilation of DynamicClass failed, exit code " + result);
        }
        // Load with a dedicated ClassLoader (no parent)
        URL[] urls = { tempDir.toURI().toURL() };
        try (URLClassLoader urlClassLoader = new URLClassLoader(urls, null)) {
            return Class.forName(className, true, urlClassLoader);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Failed to load compiled DynamicClass", e);
        }
    }

    /**
     * Verify that the no‑argument overload returns the ClassLoader that loaded {@code ClassUtilities}.
     */
    @Test
    @DisplayName("ClassUtilities.getClassLoader() returns its own ClassLoader")
    void getClassLoader_noArg_returnsClassUtilitiesClassLoader() {
        // given
        ClassLoader expected = ClassUtilities.class.getClassLoader();
        // when
        ClassLoader actual = ClassUtilities.getClassLoader();
        // then
        Assertions.assertSame(expected, actual, "The no‑arg getClassLoader() should return the ClassLoader of ClassUtilities");
    }

    /**
     * Verify that the overload which accepts an anchor class returns the anchor class's ClassLoader.
     */
    @Test
    @DisplayName("ClassUtilities.getClassLoader(Class) returns the anchor class's ClassLoader")
    void getClassLoader_withAnchor_returnsAnchorClassLoader() {
        // given
        ClassLoader expected = Dummy.class.getClassLoader();
        // when
        ClassLoader actual = ClassUtilities.getClassLoader(Dummy.class);
        // then
        Assertions.assertSame(expected, actual, "The getClassLoader(Class) overload should return the ClassLoader of the supplied class");
    }

    /**
     * Verify the behaviour when a {@code null} anchor class is supplied.
     * The current implementation falls back to the thread‑context ClassLoader.
     */
    @Test
    @DisplayName("ClassUtilities.getClassLoader(null) returns the thread‑context ClassLoader")
    void getClassLoader_withNullAnchor_returnsThreadContextClassLoader() {
        // given
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        // when
        ClassLoader actual = ClassUtilities.getClassLoader(null);
        // then
        Assertions.assertSame(expected, actual, "When a null anchor is supplied, the method should return the thread‑context ClassLoader");
    }

    /**
     * Parameterized test that runs through the diverse scenarios defined in {@link #getClassLoaderCases()}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("getClassLoaderCases")
    void getClassLoader_variousScenarios(TestCase tc) {
        Class<?> anchor = tc.anchorClass;
        ExpectedOutcome expected = tc.expected;
        if (expected instanceof ExpectedException ee) {
            Assertions.assertThrows(ee.exceptionClass, () -> ClassUtilities.getClassLoader(anchor), tc.description);
        } else if (expected instanceof ExpectedNull) {
            ClassLoader actual = ClassUtilities.getClassLoader(anchor);
            Assertions.assertNull(actual, tc.description);
        } else if (expected instanceof ExpectedLoader el) {
            ClassLoader actual = ClassUtilities.getClassLoader(anchor);
            Assertions.assertSame(el.loader, actual, tc.description + " – expected specific ClassLoader instance");
        } else {
            Assertions.fail("Unsupported ExpectedOutcome type");
        }
    }
}
