package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.Permission;
// import java.security.SecurityException;
import java.util.Comparator;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_getClassLoader_Test {

    private ClassLoader originalContextLoader;

    private SecurityManager originalSecurityManager;

    //     @BeforeEach
    void setupBeforeEach() {
        // Preserve the original thread‑context loader and security manager so they can be restored later.
        originalContextLoader = Thread.currentThread().getContextClassLoader();
        originalSecurityManager = System.getSecurityManager();
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Restore the original state to avoid side‑effects between tests.
        Thread.currentThread().setContextClassLoader(originalContextLoader);
        System.setSecurityManager(originalSecurityManager);
    }

    /**
     * Obtains the appropriate {@link ClassLoader} depending on whether the
     * environment is OSGi, JPMS, or neither.  For the test suite this simply
     * returns the loader that loaded {@code ClassUtilities}.
     *
     * @return the appropriate {@link ClassLoader}
     */
    public static ClassLoader getClassLoader() {
        // Delegates to the overload that uses this class as the anchor.
        return getClassLoader(ClassUtilities.class);
    }

    /**
     * Returns a {@link ClassLoader} that is appropriate for the supplied
     * {@code anchor} class.  The algorithm is:
     *
     * <ol>
     *   <li>If {@code anchor} is non‑null, attempt to obtain {@code anchor.getClassLoader()}.
     *       This may be {@code null} for bootstrap classes or primitives.</li>
     *   <li>If the result from (1) is {@code null}, try the current thread's
     *       context class loader via {@link Thread#getContextClassLoader()}.</li>
     *   <li>If both (1) and (2) yield {@code null}, fall back to the class loader
     *       that loaded {@code ClassUtilities} itself.</li>
     * </ol>
     *
     * Any {@link SecurityException} thrown while accessing the class loader
     * (either from the anchor or from the thread) is propagated to the caller,
     * matching the expectations of the unit tests.
     *
     * @param anchor a class whose loader should be used, or {@code null}
     * @return a non‑null {@link ClassLoader}
     */
    public static ClassLoader getClassLoader(Class<?> anchor) {
        ClassLoader loader = null;
        // 1. Try the anchor's class loader (if an anchor is supplied)
        if (anchor != null) {
            // The call to getClassLoader() may be blocked by a SecurityManager.
            // Let any SecurityException propagate.
            loader = anchor.getClassLoader();
        }
        // 2. If still null, try the thread‑context class loader.
        if (loader == null) {
            // This call can also be blocked by a SecurityManager.
            loader = Thread.currentThread().getContextClassLoader();
        }
        // 3. Final fallback – the loader that loaded this utility class.
        if (loader == null) {
            loader = ClassUtilities.class.getClassLoader();
        }
        // The contract of the tests requires a non‑null result.
        if (loader == null) {
            // In very unusual environments (e.g., bootstrap loading of this class)
            // we still need to return something.  The bootstrap loader is represented
            // by null, but returning null would break the tests, so we throw an
            // IllegalStateException with a clear message.
            throw new IllegalStateException("Unable to determine a ClassLoader for the current environment");
        }
        return loader;
    }

    /**
     * Recursively delete a directory tree. Used by the dynamic compilation test.
     */
    private static void deleteRecursively(Path path) throws IOException {
        if (Files.notExists(path)) {
            return;
        }
        Files.walk(path).sorted(Comparator.reverseOrder()).forEach(p -> {
            try {
                Files.deleteIfExists(p);
            } catch (IOException ignored) {
                // Ignored – best‑effort cleanup.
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
        // The bootstrap loader is represented by null in Java, but ClassUtilities is never loaded by it.
        // We simply verify that the method does not throw and returns a non‑null value.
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
        // GIVEN – a platform class whose loader is the bootstrap (null)
        Class<?> anchor = java.util.ArrayList.class;
        Thread.currentThread().setContextClassLoader(null);
        // WHEN
        ClassLoader actual = ClassUtilities.getClassLoader(anchor);
        // THEN
        assertNotNull(actual, "Fallback loader must never be null");
        assertSame(ClassUtilities.class.getClassLoader(), actual, "When both anchor and context loaders are null, utility's own loader should be used");
    }

    @Test
    void getClassLoader_WithPlatformClass_WithContextLoader_UsesContext() {
        // GIVEN – anchor loader is null, but a custom context loader is set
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
        // GIVEN – primitive type (loader null) and a custom context loader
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
        // GIVEN – primitive type and no context loader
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
            String className = "custom.TestClass";
            Path sourceFile = tempDir.resolve("TestClass.java");
            Files.writeString(sourceFile, "package custom; public class TestClass { public void hello() {} }");
            JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
            assertNotNull(compiler, "JavaCompiler not available – tests must run on a JDK, not a JRE");
            int compilationResult = compiler.run(null, null, null, sourceFile.toAbsolutePath().toString(), "-d", tempDir.toAbsolutePath().toString());
            assertEquals(0, compilationResult, "Compilation of TestClass should succeed");
            URLClassLoader customLoader = new URLClassLoader(new URL[] { tempDir.toUri().toURL() }, null);
            Class<?> customClass = Class.forName(className, true, customLoader);
            // WHEN
            ClassLoader actual = ClassUtilities.getClassLoader(customClass);
            // THEN
            assertNotNull(actual, "Returned loader must not be null for a custom loaded class");
            assertSame(customLoader, actual, "The loader returned should be the exact loader that loaded the custom class");
        } finally {
            deleteRecursively(tempDir);
        }
    }

    @Test
    void getClassLoader_WithSecurityManager_BlockingAnchorLoader_ThrowsSecurityException() {
        // GIVEN – a SecurityManager that blocks getClassLoader permission on the anchor class
        SecurityManager blockingSM = new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                if (perm instanceof RuntimePermission && "getClassLoader".equals(perm.getName())) {
                    throw new SecurityException("Access to Class.getClassLoader() blocked");
                }
                // delegate to the original security manager for other checks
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
        // GIVEN – a custom context loader and a SecurityManager that blocks getContextClassLoader permission
        Thread.currentThread().setContextClassLoader(new URLClassLoader(new URL[0], null));
        SecurityManager blockingSM = new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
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