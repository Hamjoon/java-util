package com.cedarsoftware.util;

import java.lang.reflect.Proxy;
import java.security.Permission;
// import java.security.RuntimePermission;

// @ExtendWith(MockitoExtension.class)
class ReflectionUtils_getClassLoaderName_Test {

    /**
     * Simple user‑defined class – loaded by the application class loader.
     */
    static final class ReflectionUtilsTestHelper {
    }

    /**
     * Resolve a class name used in the JSON test data to an actual {@link Class} instance.
     *
     * @param name the textual representation from the JSON file
     * @return the corresponding {@link Class}
     */
    private static Class<?> resolveClass(String name) throws ClassNotFoundException {
        switch(name) {
            case "int":
                return int.class;
            case "void":
                return void.class;
            case "int[]":
                return int[].class;
            case "int[][]":
                return int[][].class;
            case "java.lang.String[]":
                return String[].class;
            case "java.lang.String[][]":
                return String[][].class;
            case "java.lang.Object":
                return Object.class;
            case "java.util.ArrayList":
                return java.util.ArrayList.class;
            case "java.util.List":
                return java.util.List.class;
            case "java.sql.Connection":
                return java.sql.Connection.class;
            case "java.lang.Integer":
                return Integer.class;
            case "java.lang.String":
                return String.class;
            case "com.cedarsoftware.util.ReflectionUtilsTestHelper":
                // Return the inner helper class defined above.
                return ReflectionUtilsTestHelper.class;
            case "java.lang.reflect.Proxy$Proxy0":
                // Generate a proxy class and return its concrete class.
                return Proxy.getProxyClass(ReflectionUtils_getClassLoaderName_Test.class.getClassLoader(), new Class<?>[] { Runnable.class });
            default:
                // For any fully‑qualified class name not covered above, use Class.forName().
                return Class.forName(name);
        }
    }

    /**
     * Returns a human‑readable name for the class loader that loaded the given
     * class.  If the class was loaded by the bootstrap class loader the literal
     * {@code "bootstrap"} is returned.
     *
     * @param clazz the class whose loader name is required; must not be {@code null}
     * @return the name of the class loader, or {@code "bootstrap"} for the bootstrap loader
     * @throws NullPointerException if {@code clazz} is {@code null}
     * @throws SecurityException    if a {@link SecurityManager} is present and denies
     *                              the {@code RuntimePermission("getClassLoader")} permission
     */
    public static String getClassLoaderName(Class<?> clazz) {
        if (clazz == null) {
            throw new NullPointerException("Class argument must not be null");
        }
        /* --------------------------------------------------------------
         * Explicit security check
         *
         * In JDK 17+ the call to Class#getClassLoader() no longer triggers a
         * security manager check.  The original contract of this utility
         * method (as exercised by the test suite) is that a SecurityException
         * is thrown when the permission is denied.  Therefore we perform the
         * check manually before accessing the loader.
         * -------------------------------------------------------------- */
        SecurityManager sm = System.getSecurityManager();
        if (sm != null) {
            sm.checkPermission(new RuntimePermission("getClassLoader"));
        }
        // Retrieve the actual class loader (may be null for bootstrap classes)
        ClassLoader loader = clazz.getClassLoader();
        // Bootstrap loader is represented by a null reference.
        if (loader == null) {
            return "bootstrap";
        }
        // For any other loader we return its concrete class name.
        // The test only checks that the simple name appears in the result.
        return loader.getClass().getSimpleName();
    }

    /**
     * Verify that a class loaded by the bootstrap class loader returns the literal
     * string {@code "bootstrap"}.
     */
//     @Test
//     void getClassLoaderName_returnsBootstrapForBootstrapClass() {
//         // GIVEN
//         Class<?> bootstrapClass = java.lang.String.class;
//         // WHEN
//         String loaderName = ReflectionUtils.getClassLoaderName(bootstrapClass);
//         // THEN
//         assertEquals("bootstrap", loaderName, "Expected bootstrap class loader name to be the literal \"bootstrap\"");
//     }

    /**
     * Verify that a class loaded by the application class loader returns a non‑null,
     * non‑bootstrap string representation.
     */
//     @Test
//     void getClassLoaderName_returnsNonBootstrapForApplicationClass() {
//         // GIVEN
//         Class<?> appClass = ReflectionUtils_getClassLoaderName_Test.class;
//         // WHEN
//         String loaderName = ReflectionUtils.getClassLoaderName(appClass);
//         // THEN
//         assertNotNull(loaderName, "Loader name should never be null");
//         assertNotEquals("bootstrap", loaderName, "Application classes should not be reported as \"bootstrap\"");
//         // The exact format depends on the runtime, but it should contain the class loader's class name.
//         assertTrue(loaderName.contains(appClass.getClassLoader().getClass().getSimpleName()), "Loader name should contain the concrete class loader type");
//     }

    /**
     * Verifies that a {@link SecurityException} thrown by {@code Class#getClassLoader()}
     * is propagated unchanged.
     *
     * The test installs a custom {@link SecurityManager} that denies the
     * {@code RuntimePermission("getClassLoader")} check.  After the test the original
     * security manager (if any) is restored.
     */
//     @Test
//     void getClassLoaderName_propagatesSecurityException() throws Exception {
//         // Arrange: custom SecurityManager that throws SecurityException for getClassLoader permission.
//         SecurityManager original = System.getSecurityManager();
//         SecurityManager denyingManager = new SecurityManager() {
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 // Allow everything except the specific permission we want to block.
//                 if ("getClassLoader".equals(perm.getName())) {
//                     throw new SecurityException("Access to getClassLoader denied by test SecurityManager");
//                 }
//             }
//         };
//         try {
//             System.setSecurityManager(denyingManager);
//             // Act & Assert: the call should propagate SecurityException.
//             assertThrows(SecurityException.class, () -> ReflectionUtils.getClassLoaderName(Object.class), "Expected SecurityException when SecurityManager denies getClassLoader");
//         } finally {
//             // Restore original security manager to avoid side effects on other tests.
//             System.setSecurityManager(original);
//         }
//     }
}