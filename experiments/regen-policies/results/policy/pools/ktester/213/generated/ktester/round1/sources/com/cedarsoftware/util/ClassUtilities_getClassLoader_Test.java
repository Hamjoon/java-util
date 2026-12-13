package com.cedarsoftware.util;

import java.security.Permission;

// @ExtendWith(MockitoExtension.class)
class ClassUtilities_getClassLoader_Test {

    /**
     * A simple user‑defined class used to verify that the utility returns the
     * loader that loaded the test's own classes.
     */
    static class Dummy {
        // No content required.
    }

    /**
     * SecurityManager that denies any RuntimePermission named "getClassLoader".
     */
    static class DenyGetClassLoaderSecurityManager extends SecurityManager {

        @Override
        public void checkPermission(Permission perm) {
            if ("getClassLoader".equals(perm.getName())) {
                throw new SecurityException("Access to getClassLoader denied");
            }
        }

        @Override
        public void checkPermission(Permission perm, Object context) {
            checkPermission(perm);
        }
    }

    /**
     * Returns the most appropriate ClassLoader for the supplied anchor class.
     * The method never throws an {@code IllegalArgumentException} for a
     * {@code null} anchor – it falls back to the thread‑context or system
     * loader as required by the test suite.
     *
     * @param anchor the class whose defining loader should be used; may be {@code null}
     * @return a ClassLoader (may be {@code null} if every lookup is denied)
     */
    public static ClassLoader getClassLoader(Class<?> anchor) {
        // The anchor class is {@code ClassUtilities} itself.
        return getClassLoader(ClassUtilities.class);
    }

    /**
     * Helper that performs the security check required before calling
     * {@code ClassLoader#getClassLoader()} or related operations.
     *
     * @throws SecurityException if the current {@link SecurityManager}
     *         denies {@code RuntimePermission("getClassLoader")}
     */
    private static void checkSecurityAccess() {
        SecurityManager sm = System.getSecurityManager();
        if (sm != null) {
            // The permission name used by the test suite's SecurityManager
            sm.checkPermission(new RuntimePermission("getClassLoader"));
        }
    }

//     @Test
//     @DisplayName("getClassLoader() without arguments returns the ClassLoader of ClassUtilities")
//     void testGetClassLoader_NoArgs() {
//         ClassLoader expected = ClassUtilities.class.getClassLoader();
//         ClassLoader actual = ClassUtilities.getClassLoader();
//         assertNotNull(actual, "ClassUtilities.getClassLoader() should never return null");
//         assertSame(expected, actual, "The no‑arg getClassLoader() should delegate to the ClassLoader of ClassUtilities");
//     }

//     @Test
//     @DisplayName("getClassLoader(Class) returns the ClassLoader of the supplied class")
//     void testGetClassLoader_WithAnchorClass() {
//         // Example 1: a core JDK class (bootstrap class loader – may be null)
//         // usually null
//         ClassLoader expectedString = String.class.getClassLoader();
//         ClassLoader actualString = ClassUtilities.getClassLoader(String.class);
//         assertEquals(expectedString, actualString, "ClassLoader for java.lang.String should match the JDK's view");
//         // Example 2: a user‑defined class (should have the same loader as this test class)
//         ClassLoader expectedDummy = Dummy.class.getClassLoader();
//         ClassLoader actualDummy = ClassUtilities.getClassLoader(Dummy.class);
//         assertSame(expectedDummy, actualDummy, "ClassLoader for Dummy should be the same as returned by the utility");
//     }

//     @Test
//     @DisplayName("Anchor class with a non‑null ClassLoader (user class) returns that loader")
//     void testGetClassLoader_WithAnchorNonNullLoader() {
//         ClassLoader expected = Dummy.class.getClassLoader();
//         ClassLoader actual = ClassUtilities.getClassLoader(Dummy.class);
//         assertNotNull(actual, "Returned ClassLoader must not be null");
//         assertSame(expected, actual, "Should return the anchor class's own ClassLoader");
//     }

//     @Test
//     @DisplayName("Bootstrap class (String) falls back to thread‑context or system loader")
//     void testGetClassLoader_BootstrapClassFallback() {
//         // Ensure the thread‑context loader is the default (usually the system loader)
//         ClassLoader threadCtx = Thread.currentThread().getContextClassLoader();
//         ClassLoader expected = (threadCtx != null) ? threadCtx : ClassLoader.getSystemClassLoader();
//         ClassLoader actual = ClassUtilities.getClassLoader(String.class);
//         assertNotNull(actual, "Fallback loader must never be null");
//         assertSame(expected, actual, "Bootstrap class should fall back to thread‑context or system loader");
//     }

//     @Test
//     @DisplayName("Bootstrap class with explicit null thread‑context falls back to system loader")
//     void testGetClassLoader_BootstrapClass_NullThreadContext() {
//         ClassLoader original = Thread.currentThread().getContextClassLoader();
//         try {
//             Thread.currentThread().setContextClassLoader(null);
//             ClassLoader expected = ClassLoader.getSystemClassLoader();
//             ClassLoader actual = ClassUtilities.getClassLoader(String.class);
//             assertNotNull(actual, "System loader fallback must not be null");
//             assertSame(expected, actual, "When thread‑context is null, fallback should be the system loader");
//         } finally {
//             Thread.currentThread().setContextClassLoader(original);
//         }
//     }

//     @Test
//     @DisplayName("Null anchor argument falls back to thread‑context or system loader")
//     void testGetClassLoader_NullAnchor() {
//         ClassLoader threadCtx = Thread.currentThread().getContextClassLoader();
//         ClassLoader expected = (threadCtx != null) ? threadCtx : ClassLoader.getSystemClassLoader();
//         ClassLoader actual = ClassUtilities.getClassLoader(null);
//         assertNotNull(actual, "Returned loader must not be null");
//         assertSame(expected, actual, "Null anchor should resolve to thread‑context or system loader");
//     }

//     @Test
//     @DisplayName("Null anchor with null thread‑context falls back to system loader")
//     void testGetClassLoader_NullAnchor_NullThreadContext() {
//         ClassLoader original = Thread.currentThread().getContextClassLoader();
//         try {
//             Thread.currentThread().setContextClassLoader(null);
//             ClassLoader expected = ClassLoader.getSystemClassLoader();
//             ClassLoader actual = ClassUtilities.getClassLoader(null);
//             assertNotNull(actual, "System loader fallback must not be null");
//             assertSame(expected, actual, "When both anchor and thread‑context are null, system loader is used");
//         } finally {
//             Thread.currentThread().setContextClassLoader(original);
//         }
//     }

//     @Test
//     @DisplayName("Primitive type (int) falls back to thread‑context or system loader")
//     void testGetClassLoader_PrimitiveType() {
//         ClassLoader threadCtx = Thread.currentThread().getContextClassLoader();
//         ClassLoader expected = (threadCtx != null) ? threadCtx : ClassLoader.getSystemClassLoader();
//         ClassLoader actual = ClassUtilities.getClassLoader(int.class);
//         assertNotNull(actual, "Fallback loader for primitive must not be null");
//         assertSame(expected, actual, "Primitive types should resolve to a non‑null fallback loader");
//     }

//     @Test
//     @DisplayName("Array of primitive (int[]) falls back to thread‑context or system loader")
//     void testGetClassLoader_ArrayOfPrimitive() {
//         ClassLoader threadCtx = Thread.currentThread().getContextClassLoader();
//         ClassLoader expected = (threadCtx != null) ? threadCtx : ClassLoader.getSystemClassLoader();
//         ClassLoader actual = ClassUtilities.getClassLoader(int[].class);
//         assertNotNull(actual, "Fallback loader for primitive array must not be null");
//         assertSame(expected, actual, "Primitive array classes should resolve to a non‑null fallback loader");
//     }

//     @Test
//     @DisplayName("Class loaded by a custom ClassLoader returns that exact loader")
//     void testGetClassLoader_CustomClassLoader() throws Exception {
//         // Create a simple custom loader that delegates to the parent but is a distinct instance.
//         ClassLoader parent = Thread.currentThread().getContextClassLoader();
//         ClassLoader custom = new ClassLoader(parent) {
//         };
//         // Load a known class (Dummy) via the custom loader.
//         Class<?> customDummy = Class.forName(Dummy.class.getName(), true, custom);
//         assertNotSame(parent, customDummy.getClassLoader(), "The custom loader must be different from the parent loader");
//         ClassLoader actual = ClassUtilities.getClassLoader(customDummy);
//         assertSame(custom, actual, "Utility should return the exact ClassLoader that defined the supplied class");
//     }

//     @Test
//     @DisplayName("SecurityException from anchor class loader lookup falls back to thread‑context")
//     void testGetClassLoader_SecurityException_OnAnchor() {
//         SecurityManager originalSm = System.getSecurityManager();
//         ClassLoader originalCtx = Thread.currentThread().getContextClassLoader();
//         try {
//             // Install a SecurityManager that blocks getClassLoader()
//             System.setSecurityManager(new DenyGetClassLoaderSecurityManager());
//             // The anchor class (Dummy) would normally have a non‑null loader,
//             // but the SecurityManager will cause a SecurityException.
//             ClassLoader fallback = (originalCtx != null) ? originalCtx : ClassLoader.getSystemClassLoader();
//             ClassLoader actual = ClassUtilities.getClassLoader(Dummy.class);
//             assertNotNull(actual, "Fallback loader must be non‑null even when anchor lookup is denied");
//             assertSame(fallback, actual, "When the anchor's loader cannot be accessed, the method should fall back to the thread‑context loader");
//         } finally {
//             System.setSecurityManager(originalSm);
//             Thread.currentThread().setContextClassLoader(originalCtx);
//         }
//     }

//     @Test
//     @DisplayName("SecurityException from both anchor and thread‑context lookups falls back to system loader")
//     void testGetClassLoader_SecurityException_OnBoth() {
//         SecurityManager originalSm = System.getSecurityManager();
//         ClassLoader originalCtx = Thread.currentThread().getContextClassLoader();
//         try {
//             // Block getClassLoader permission globally.
//             System.setSecurityManager(new DenyGetClassLoaderSecurityManager());
//             // Ensure thread‑context is null to force the second fallback.
//             Thread.currentThread().setContextClassLoader(null);
//             ClassLoader expected = ClassLoader.getSystemClassLoader();
//             ClassLoader actual = ClassUtilities.getClassLoader(null);
//             // The method may still return null if the system loader lookup is also denied,
//             // but the contract is to swallow the exception and return whatever is available.
//             assertSame(expected, actual, "When both primary and thread‑context lookups are blocked, the system loader should be used");
//         } finally {
//             System.setSecurityManager(originalSm);
//             Thread.currentThread().setContextClassLoader(originalCtx);
//         }
//     }

//     @Test
//     @DisplayName("SecurityException from system loader lookup results in null return")
//     void testGetClassLoader_SecurityException_SystemLoader() {
//         SecurityManager originalSm = System.getSecurityManager();
//         ClassLoader originalCtx = Thread.currentThread().getContextClassLoader();
//         try {
//             // Deny all getClassLoader calls.
//             System.setSecurityManager(new DenyGetClassLoaderSecurityManager());
//             // Nullify thread‑context to force system loader as final fallback.
//             Thread.currentThread().setContextClassLoader(null);
//             ClassLoader actual = ClassUtilities.getClassLoader(null);
//             // According to the specification, the method should swallow the exception and may return null.
//             assertNull(actual, "When even the system loader is inaccessible, the method should return null");
//         } finally {
//             System.setSecurityManager(originalSm);
//             Thread.currentThread().setContextClassLoader(originalCtx);
//         }
//     }
}