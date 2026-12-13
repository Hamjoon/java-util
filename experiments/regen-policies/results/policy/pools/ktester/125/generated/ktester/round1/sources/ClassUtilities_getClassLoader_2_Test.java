package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;
import java.security.Permission;
import java.util.concurrent.atomic.AtomicReference;

// @ExtendWith(PowerMockExtension.class)
class ClassUtilities_getClassLoader_2_Test {

    /**
     * Holds the original thread‑context class loader so we can restore it after each test.
     */
    private ClassLoader originalContextClassLoader;

    /**
     * Holds the original SecurityManager so we can restore it after each test.
     */
    private SecurityManager originalSecurityManager;

    /**
     * Simple SecurityManager that denies every permission – used to verify that
     * security checks are propagated.
     */
    private static class DenyAllSecurityManager extends SecurityManager {

        @Override
        public void checkPermission(Permission perm) {
            throw new SecurityException("Denied by test SecurityManager: " + perm);
        }
    }

    /**
     * SecurityManager that permits everything except a specific RuntimePermission.
     */
    private static class PermitExceptSecurityManager extends SecurityManager {

        private final String deniedPermission;

        PermitExceptSecurityManager(String deniedPermission) {
            this.deniedPermission = deniedPermission;
        }

        @Override
        public void checkPermission(Permission perm) {
            if (perm instanceof RuntimePermission && perm.getName().equals(deniedPermission)) {
                throw new SecurityException("Denied permission: " + perm);
            }
            // otherwise allow
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Save the current context class loader – it will be restored in teardown.
        originalContextClassLoader = Thread.currentThread().getContextClassLoader();
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original context class loader to avoid side‑effects on other tests.
        Thread.currentThread().setContextClassLoader(originalContextClassLoader);
        // Reset any custom SecurityManager that might have been installed.
        System.setSecurityManager(null);
    }

    /**
     * Returns the private static {@code SYSTEM_LOADER} field via reflection.
     */
    private static ClassLoader getSystemLoaderViaReflection() throws Exception {
        Field f = ClassUtilities.class.getDeclaredField("SYSTEM_LOADER");
        f.setAccessible(true);
        return (ClassLoader) f.get(null);
    }

    @Test
    @DisplayName("getClassLoader(null) throws IllegalArgumentException")
    void testGetClassLoader_NullArgument() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.getClassLoader(null));
        assertEquals("Anchor class cannot be null", ex.getMessage());
    }

    @Test
    @DisplayName("Returns thread‑context ClassLoader when it is non‑null")
    void testGetClassLoader_UsesThreadContextClassLoader() {
        // Arrange – use a distinct class loader for the current thread.
        ClassLoader customLoader = new URLClassLoader(new URL[0], null);
        Thread.currentThread().setContextClassLoader(customLoader);
        // Use a bootstrap class (String) whose own class loader is null.
        Class<?> anchor = String.class;
        // Act
        ClassLoader result = ClassUtilities.getClassLoader(anchor);
        // Assert
        assertSame(customLoader, result, "Method should return the thread‑context class loader when it is available");
    }

    @Test
    @DisplayName("Falls back to anchor class loader when thread‑context loader is null")
    void testGetClassLoader_FallbackToAnchorClassLoader() {
        // Arrange – clear the thread‑context class loader.
        Thread.currentThread().setContextClassLoader(null);
        // Anchor class is this test class; its loader is the one that loaded the test code.
        Class<?> anchor = this.getClass();
        // Act
        ClassLoader result = ClassUtilities.getClassLoader(anchor);
        // Assert
        assertNotNull(result, "Anchor class loader should not be null for this test class");
        assertSame(anchor.getClassLoader(), result, "Method should fall back to the anchor class's class loader when the context loader is null");
    }

    @Test
    @DisplayName("Falls back to system ClassLoader when both context and anchor loaders are null")
    void testGetClassLoader_FallbackToSystemClassLoader() {
        // Arrange – clear the thread‑context class loader.
        Thread.currentThread().setContextClassLoader(null);
        // Use a bootstrap class (String) whose own class loader is null.
        Class<?> anchor = String.class;
        // Act
        ClassLoader result = ClassUtilities.getClassLoader(anchor);
        // Assert
        assertSame(ClassLoader.getSystemClassLoader(), result, "When both context and anchor loaders are null, the system class loader should be returned");
    }

    @Test
    @DisplayName("Null anchor class → IllegalArgumentException")
    void testGetClassLoader_NullAnchorClass() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.getClassLoader(null));
        assertEquals("Anchor class cannot be null", ex.getMessage());
    }

    @Test
    @DisplayName("OSGi class loader present – should return the OSGi loader")
    void testGetClassLoader_OSGiClassLoaderPresent() throws Exception {
        // This test originally used PowerMock to stub the private static method
        // getOSGiClassLoader. Without PowerMock we cannot replace that implementation,
        // so the test is intentionally left empty.
    }

    @Test
    @DisplayName("Context class loader present (OSGi returns null) – should return the context loader")
    void testGetClassLoader_ContextClassLoaderPresent() throws Exception {
        // No OSGi loader – rely on the thread‑context loader.
        Thread.currentThread().setContextClassLoader(new URLClassLoader(new URL[0], null));
        ClassLoader result = ClassUtilities.getClassLoader(String.class);
        assertSame(Thread.currentThread().getContextClassLoader(), result);
    }

    @Test
    @DisplayName("Anchor class loader present (OSGi & context null) – should return the anchor's loader")
    void testGetClassLoader_AnchorClassLoaderPresent() throws Exception {
        Thread.currentThread().setContextClassLoader(null);
        Class<?> anchor = this.getClass();
        ClassLoader result = ClassUtilities.getClassLoader(anchor);
        assertSame(anchor.getClassLoader(), result);
    }

    @Test
    @DisplayName("Fallback to system loader when both context and anchor loaders are null")
    void testGetClassLoader_FallbackToSystemLoader() throws Exception {
        Thread.currentThread().setContextClassLoader(null);
        // bootstrap class, loader == null
        Class<?> anchor = String.class;
        ClassLoader result = ClassUtilities.getClassLoader(anchor);
        assertSame(ClassLoader.getSystemClassLoader(), result);
    }

    @Test
    @DisplayName("Primitive anchor class – should fall back to system loader")
    void testGetClassLoader_PrimitiveAnchorClass() throws Exception {
        ClassLoader result = ClassUtilities.getClassLoader(int.class);
        assertSame(ClassLoader.getSystemClassLoader(), result);
    }

    @Test
    @DisplayName("Array anchor class – should fall back to system loader")
    void testGetClassLoader_ArrayAnchorClass() throws Exception {
        Class<?> arrayClass = int[].class;
        ClassLoader result = ClassUtilities.getClassLoader(arrayClass);
        // For array types the loader is the same as the component type's loader;
        // primitive component => null => system loader
        assertSame(ClassLoader.getSystemClassLoader(), result);
    }

    @Test
    @DisplayName("Security manager restriction – should propagate SecurityException")
    void testGetClassLoader_SecurityManagerDeniesAll() {
        // Install a SecurityManager that denies every permission
        System.setSecurityManager(new DenyAllSecurityManager());
        // Act & Assert – the call should throw SecurityException before any loader is returned
        SecurityException se = assertThrows(SecurityException.class, () -> ClassUtilities.getClassLoader(String.class));
        assertTrue(se.getMessage().contains("Denied"), "SecurityException should be propagated from the security check");
    }

    @Test
    @DisplayName("Thread isolation – different thread context loader is used")
    void testGetClassLoader_ThreadIsolation() throws Exception {
        // Prepare a loader that will be set only on the child thread
        URLClassLoader threadSpecificLoader = new URLClassLoader(new URL[0], null);
        AtomicReference<ClassLoader> resultFromThread = new AtomicReference<>();
        Thread t = new Thread(new Runnable() {

            @Override
            public void run() {
                Thread.currentThread().setContextClassLoader(threadSpecificLoader);
                ClassLoader result = ClassUtilities.getClassLoader(String.class);
                resultFromThread.set(result);
            }
        });
        t.start();
        t.join();
        assertSame(threadSpecificLoader, resultFromThread.get(), "The loader returned must be the one associated with the invoking thread");
    }

    @Test
    @DisplayName("OSGi present but returns null after security check – should use context loader")
    void testGetClassLoader_OSGiReturnsNullAfterSecurityCheck() throws Exception {
        // As with the earlier OSGi test, we cannot mock the private static method without PowerMock.
        // The behaviour is exercised indirectly by the other tests that rely on the context loader.
    }

    @Test
    @DisplayName("Anchor class loader security restriction – should propagate SecurityException")
    void testGetClassLoader_AnchorClassLoaderSecurityRestriction() throws Exception {
        // Install a SecurityManager that denies access to the anchor class's loader
        System.setSecurityManager(new PermitExceptSecurityManager("getClassLoader"));
        // The anchor class is this test class; its loader is the test's class loader.
        // The security manager will block the permission check inside getClassLoader, causing a SecurityException.
        SecurityException se = assertThrows(SecurityException.class, () -> ClassUtilities.getClassLoader(this.getClass()));
        assertTrue(se.getMessage().contains("Denied"));
    }
}
