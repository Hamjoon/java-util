package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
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
    private static sealed interface ExpectedOutcome permits ExpectedLoader, ExpectedNull, ExpectedException {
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

    @AfterAll
    static void restoreThreadContext() {
        Thread.currentThread().setContextClassLoader(ClassUtilities_getClassLoader_Test.class.getClassLoader());
    }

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
     * Verify that the no‑argument overload returns the class loader that loaded {@code ClassUtilities}.
     */
    @Test
    @DisplayName("ClassUtilities.getClassLoader() returns its own ClassLoader")
    void getClassLoader_noArg_returnsClassUtilitiesClassLoader() {
        // given
        ClassLoader expected = ClassUtilities.class.getClassLoader();
        // when
        ClassLoader actual = ClassUtilities.getClassLoader();
        // then
        assertSame(expected, actual, "The no‑arg getClassLoader() should return the ClassLoader of ClassUtilities");
    }

    /**
     * Verify that the overload which accepts an anchor class returns the class ClassUtilities_getClassLoader_Testthat class.
     */
    @Test
    @DisplayName("ClassUtilities.getClassLoader(Class) returns the anchor class's ClassLoader")
    void getClassLoader_withAnchor_returnsAnchorClassLoader() {
        // given
        ClassLoader expected = Dummy.class.getClassLoader();
        // when
        ClassLoader actual = ClassUtilities.getClassLoader(Dummy.class);
        // then
        assertSame(expected, actual, "The getClassLoader(Class) overload should return the ClassLoader of the supplied class");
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
        assertSame(expected, actual, "When a null anchor is supplied, the method should return the thread‑context ClassLoader");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("getClassLoaderCases")
    void getClassLoader_variousScenarios(TestCase tc) {
        Class<?> anchor = tc.anchorClass;
        ExpectedOutcome expected = tc.expected;
        if (expected instanceof ExpectedException ee) {
            assertThrows(ee.exceptionClass, () -> ClassUtilities.getClassLoader(anchor), tc.description);
        } else if (expected instanceof ExpectedNull) {
            ClassLoader actual = ClassUtilities.getClassLoader(anchor);
            assertNull(actual, tc.description);
        } else if (expected instanceof ExpectedLoader el) {
            ClassLoader actual = ClassUtilities.getClassLoader(anchor);
            assertSame(el.loader, actual, tc.description + " – expected specific ClassLoader instance");
        } else {
            fail("Unsupported ExpectedOutcome type");
        }
    }
}
