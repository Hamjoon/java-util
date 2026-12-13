package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.io.*;
import java.lang.reflect.*;
import java.net.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_getClassLoader_Test {

    private ClassLoader originalContextLoader;

    private SecurityManager originalSecurityManager;

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the original thread‑context loader so we can restore it after each test.
        originalContextLoader = Thread.currentThread().getContextClassLoader();
        originalSecurityManager = System.getSecurityManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original context loader and security manager to avoid side‑effects.
        Thread.currentThread().setContextClassLoader(originalContextLoader);
        System.setSecurityManager(originalSecurityManager);
    }

    private static void deleteRecursively(Path path) throws IOException {
        if (Files.notExists(path))
            return;
        Files.walk(path).sorted(Comparator.reverseOrder()).forEach(p -> {
            try {
                Files.deleteIfExists(p);
            } catch (IOException ignored) {
            }
        });
    }

    @Test
    void getClassLoader_ShouldReturnClassLoaderOfClassUtilities() {
        // GIVEN – the expected class loader is the one that loaded ClassUtilities
        ClassLoader expected = ClassUtilities.class.getClassLoader();
        // WHEN – we invoke the no‑arg convenience method
        ClassLoader actual = ClassUtilities.getClassLoader();
        // THEN – the returned loader matches the expected loader and is not null
        assertNotNull(actual, "ClassUtilities.getClassLoader() must not return null");
        assertSame(expected, actual, "The class loader returned should be the loader of ClassUtilities");
    }

    @Test
    void getClassLoader_ShouldBeConsistentAcrossMultipleCalls() {
        // GIVEN – nothing special, just invoking the method multiple times
        ClassLoader firstCall = ClassUtilities.getClassLoader();
        ClassLoader secondCall = ClassUtilities.getClassLoader();
        // THEN – both calls should return the identical instance
        assertSame(firstCall, secondCall, "Multiple invocations of ClassUtilities.getClassLoader() must return the same ClassLoader instance");
    }

    @Test
    void getClassLoader_ShouldHandleBootstrapClassLoaderGracefully() {
        // This test ensures that the method works even when the class is loaded by the bootstrap loader.
        // The bootstrap loader is represented by null in Java, but ClassUtilities is never loaded by it
        // in normal environments. We therefore only verify that the method does not throw and returns
        // a non‑null value.
        assertDoesNotThrow(() -> {
            ClassLoader cl = ClassUtilities.getClassLoader();
            assertNotNull(cl, "Class loader should not be null even if the underlying loader is the bootstrap one");
        });
    }

    @Test
    void getClassLoader_NoArg_ShouldDelegateToOverload() {
        // GIVEN
        ClassLoader expected = ClassUtilities.getClassLoader(ClassUtilities.class);
        // WHEN
        ClassLoader actual = ClassUtilities.getClassLoader();
        // THEN
        assertNotNull(actual, "The returned ClassLoader must not be null");
        assertSame(expected, actual, "No‑arg overload must delegate to the overload with ClassUtilities.class");
    }

    @Test
    void getClassLoader_WithRegularClass_ShouldReturnItsLoader() {
        // GIVEN
        Class<?> anchor = ClassUtilities.class;
        ClassLoader expected = anchor.getClassLoader();
        // WHEN
        ClassLoader actual = ClassUtilities.getClassLoader(anchor);
        // THEN
        assertNotNull(actual, "ClassLoader must not be null for a regular class");
        assertSame(expected, actual, "Returned loader must be the one that loaded the anchor class");
    }

    @Test
    void getClassLoader_WithPlatformClass_NoContextLoader_FallbackToUtility() {
        // GIVEN
        // bootstrap loader → null
        Class<?> anchor = java.util.ArrayList.class;
        // ensure no context loader
        Thread.currentThread().setContextClassLoader(null);
        // WHEN
        ClassLoader actual = ClassUtilities.getClassLoader(anchor);
        // THEN
        assertNotNull(actual, "Fallback loader must never be null");
        assertSame(ClassUtilities.class.getClassLoader(), actual, "When both anchor and context loaders are null, utility's own loader should be used");
    }

    @Test
    void getClassLoader_WithPlatformClass_WithContextLoader_UsesContext() {
        // GIVEN
        // anchor.getClassLoader() == null
        Class<?> anchor = java.util.ArrayList.class;
        ClassLoader customContext = new URLClassLoader(new URL[0], null);
        Thread.currentThread().setContextClassLoader(customContext);
        // WHEN
        ClassLoader actual = ClassUtilities.getClassLoader(anchor);
        // THEN
        assertNotNull(actual, "Returned loader must not be null");
        assertSame(customContext, actual, "When anchor loader is null, the thread‑context loader should be returned");
    }

    @Test
    void getClassLoader_WithPrimitiveType_UsesContextOrUtility() {
        // GIVEN
        // primitive → null loader
        Class<?> anchor = int.class;
        ClassLoader customContext = new URLClassLoader(new URL[0], null);
        Thread.currentThread().setContextClassLoader(customContext);
        // WHEN
        ClassLoader actual = ClassUtilities.getClassLoader(anchor);
        // THEN
        assertNotNull(actual, "Returned loader must not be null for primitive types");
        assertSame(customContext, actual, "Primitive types should cause fallback to the thread‑context loader if present");
    }

    @Test
    void getClassLoader_WithPrimitiveType_NoContextLoader_FallbackToUtility() {
        // GIVEN
        Class<?> anchor = boolean.class;
        Thread.currentThread().setContextClassLoader(null);
        // WHEN
        ClassLoader actual = ClassUtilities.getClassLoader(anchor);
        // THEN
        assertNotNull(actual, "Returned loader must not be null for primitive types");
        assertSame(ClassUtilities.class.getClassLoader(), actual, "When no context loader is set, utility's own loader must be used");
    }

    @Test
    void getClassLoader_WithNullAnchor_NoContextLoader_FallbackToUtility() {
        // GIVEN
        Thread.currentThread().setContextClassLoader(null);
        // WHEN
        ClassLoader actual = ClassUtilities.getClassLoader((Class<?>) null);
        // THEN
        assertNotNull(actual, "Returned loader must never be null");
        assertSame(ClassUtilities.class.getClassLoader(), actual, "When both anchor and context loaders are null, utility's own loader should be used");
    }

    @Test
    void getClassLoader_WithNullAnchor_WithCustomContextLoader() {
        // GIVEN
        ClassLoader customContext = new URLClassLoader(new URL[0], null);
        Thread.currentThread().setContextClassLoader(customContext);
        // WHEN
        ClassLoader actual = ClassUtilities.getClassLoader((Class<?>) null);
        // THEN
        assertNotNull(actual, "Returned loader must not be null");
        assertSame(customContext, actual, "Null anchor should cause the thread‑context loader to be returned");
    }

    @Test
    void getClassLoader_WithCustomLoadedClass_ReturnsItsLoader() throws Exception {
        // GIVEN – compile a tiny class at runtime and load it with a dedicated URLClassLoader
        Path tempDir = Files.createTempDirectory("custom-loader-test");
        try {
            // source code for a simple class
            String className = "custom.TestClass";
            Path sourceFile = tempDir.resolve("TestClass.java");
            Files.writeString(sourceFile, "package custom; public class TestClass { public void hello() {} }");
            // compile the source file
            JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
            assertNotNull(compiler, "JavaCompiler not available – tests must run on a JDK, not a JRE");
            int compilationResult = compiler.run(null, null, null, sourceFile.toAbsolutePath().toString(), "-d", tempDir.toAbsolutePath().toString());
            assertEquals(0, compilationResult, "Compilation of TestClass should succeed");
            // create a URLClassLoader that points to the compiled class directory
            URLClassLoader customLoader = new URLClassLoader(new URL[] { tempDir.toUri().toURL() }, null);
            // load the class via the custom loader
            Class<?> customClass = Class.forName(className, true, customLoader);
            // WHEN
            ClassLoader actual = ClassUtilities.getClassLoader(customClass);
            // THEN
            assertNotNull(actual, "Returned loader must not be null for a custom loaded class");
            assertSame(customLoader, actual, "The loader returned should be the exact loader that loaded the custom class");
        } finally {
            // cleanup temporary files
            deleteRecursively(tempDir);
        }
    }

    @Test
    void getClassLoader_WithSecurityManager_BlockingAnchorLoader_ThrowsSecurityException() {
        // GIVEN
        SecurityManager blockingSM = new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Allow everything except getClassLoader permission
                if (perm instanceof RuntimePermission && "getClassLoader".equals(perm.getName())) {
                    throw new SecurityException("Access to Class.getClassLoader() blocked");
                }
                // delegate to parent for other checks
                if (originalSecurityManager != null) {
                    originalSecurityManager.checkPermission(perm);
                }
            }
        };
        System.setSecurityManager(blockingSM);
        // WHEN / THEN
        SecurityException ex = assertThrows(SecurityException.class, () -> ClassUtilities.getClassLoader(ClassUtilities.class), "Expected SecurityException when anchor class loader access is blocked");
        assertTrue(ex.getMessage().contains("blocked"));
    }

    @Test
    void getClassLoader_WithSecurityManager_BlockingContextLoader_ThrowsSecurityException() {
        // GIVEN
        Thread.currentThread().setContextClassLoader(new URLClassLoader(new URL[0], null));
        SecurityManager blockingSM = new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Block only getContextClassLoader permission
                if (perm instanceof RuntimePermission && "getContextClassLoader".equals(perm.getName())) {
                    throw new SecurityException("Access to Thread.getContextClassLoader() blocked");
                }
                if (originalSecurityManager != null) {
                    originalSecurityManager.checkPermission(perm);
                }
            }
        };
        System.setSecurityManager(blockingSM);
        // WHEN / THEN
        SecurityException ex = assertThrows(SecurityException.class, () -> ClassUtilities.getClassLoader((Class<?>) null), "Expected SecurityException when context class loader access is blocked");
        assertTrue(ex.getMessage().contains("blocked"));
    }
}
