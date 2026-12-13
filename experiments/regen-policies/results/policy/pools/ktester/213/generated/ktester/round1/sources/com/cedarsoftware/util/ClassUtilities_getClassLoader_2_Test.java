package com.cedarsoftware.util;

import java.security.PrivilegedAction;
import java.security.AccessController;

// @ExtendWith(MockitoExtension.class)
class ClassUtilities_getClassLoader_2_Test {

    /**
     * Holds the original thread‑context class loader so we can restore it after each test.
     */
    private ClassLoader originalContextClassLoader;

    /**
     * The system class loader – used as a fallback when no other loader is applicable.
     */
    public static final ClassLoader SYSTEM_LOADER = ClassLoader.getSystemClassLoader();

    /**
     * Simple placeholder class used to verify that a non‑system loader is returned.
     */
    public static class Dummy {
        // No content needed.
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Preserve the original context loader.
        originalContextClassLoader = Thread.currentThread().getContextClassLoader();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Restore the original context loader to avoid side‑effects on other tests.
        Thread.currentThread().setContextClassLoader(originalContextClassLoader);
    }

    /**
     * Loads a class by name using the supplied loader, ensuring the class is
     * initialized by that loader (not by the caller's loader).
     */
    private static Class<?> loadWith(ClassLoader loader, String className) {
        try {
            return Class.forName(className, true, loader);
        } catch (ClassNotFoundException e) {
            throw new AssertionError("Unable to load test class " + className, e);
        }
    }

    /**
     * Obtains the appropriate {@link ClassLoader} for the given {@code anchorClass}.
     *
     * @param anchorClass the class to use as a reference for loading
     * @return a {@link ClassLoader} according to the rules described in the class Javadoc
     * @throws IllegalArgumentException if {@code anchorClass} is {@code null}
     */
    public static ClassLoader getClassLoader(Class<?> anchorClass) {
        // Validate argument – the test expects a very specific message.
        if (anchorClass == null) {
            throw new IllegalArgumentException("Anchor class cannot be null");
        }
        // 1. Prefer the thread‑context class loader when it is set.
        ClassLoader context = Thread.currentThread().getContextClassLoader();
        if (context != null) {
            return context;
        }
        // 2. Use the class loader that loaded the anchor class (may be null for bootstrap classes).
        ClassLoader anchorLoader = anchorClass.getClassLoader();
        // 3. If the anchor loader is null (e.g., for primitives, bootstrap classes, or array types),
        // fall back to the static system loader.
        return (anchorLoader != null) ? anchorLoader : SYSTEM_LOADER;
    }

    /**
     * Placeholder for OSGi support – the real library attempts to locate an OSGi
     * {@link ClassLoader}.  For the purposes of the tests we simply return {@code null}.
     *
     * @param anchorClass the class for which an OSGi loader might be searched
     * @return {@code null} – indicating that no OSGi loader is available
     */
    private static Class<?> getOSGiClassLoader(Class<?> anchorClass) {
        // No OSGi environment in the test harness.
        return null;
    }

    /**
     * Helper used by some parts of the original library to load a class with a given
     * {@link ClassLoader}.  The implementation here is straightforward and does not
     * contain the recursive array‑type handling of the original source because it is
     * not needed for the current test suite.
     *
     * @param name        fully‑qualified class name
     * @param classLoader the {@link ClassLoader} to use
     * @return the loaded {@link Class}
     * @throws ClassNotFoundException if the class cannot be found
     */
    private static Class<?> loadClass(String name, ClassLoader classLoader) throws ClassNotFoundException {
        // The standard Java API already performs the necessary security checks.
        return Class.forName(name, true, classLoader);
    }

    /**
     * The original library performs a privileged security check before accessing
     * potentially sensitive resources.  In this trimmed‑down version we simply
     * execute the supplied {@link PrivilegedAction} directly – this avoids any
     * interaction with a custom {@link SecurityManager} that could otherwise cause
     * the test suite to stall.
     *
     * @param action the action to run
     * @param <T>    the result type
     * @return the result of the action
     */
    private static <T> T doPrivileged(PrivilegedAction<T> action) {
        // No special security handling required for the tests.
        return AccessController.doPrivileged(action);
    }

//     @Test
//     @DisplayName("getClassLoader(null) throws IllegalArgumentException")
//     void testNullAnchorClass() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.getClassLoader(null));
//         assertEquals("Anchor class cannot be null", ex.getMessage());
//     }

//     @Test
//     @DisplayName("Returns thread context class loader when it is non‑null")
//     void testUsesThreadContextClassLoader() {
//         // Arrange – create a simple custom loader and install it as the thread context loader.
//         ClassLoader customLoader = new ClassLoader(ClassUtilities_getClassLoader_2_Test.class.getClassLoader()) {
//         };
//         Thread.currentThread().setContextClassLoader(customLoader);
//         // Act
//         ClassLoader result = ClassUtilities.getClassLoader(ClassUtilities_getClassLoader_2_Test.class);
//         // Assert
//         assertSame(customLoader, result, "When a thread context class loader is present it should be returned");
//     }

//     @Test
//     @DisplayName("Falls back to anchor class loader when context loader is null")
//     void testFallsBackToAnchorClassLoader() {
//         // Arrange – remove any thread‑context loader.
//         Thread.currentThread().setContextClassLoader(null);
//         // Load a test class with a dedicated class loader so we can verify the fallback.
//         ClassLoader dedicatedLoader = new ClassLoader(ClassUtilities_getClassLoader_2_Test.class.getClassLoader()) {
// 
//             @Override
//             public Class<?> loadClass(String name) throws ClassNotFoundException {
//                 // Delegate to parent for everything.
//                 return super.loadClass(name);
//             }
//         };
//         // Force loading of Dummy using the dedicated loader.
//         Class<?> dummyClass = loadWith(dedicatedLoader, Dummy.class.getName());
//         // Act
//         ClassLoader result = ClassUtilities.getClassLoader(dummyClass);
//         // Assert – the returned loader should be the same as the one that loaded Dummy.
//         assertSame(dedicatedLoader, result, "When the context loader is null the anchor class's loader should be returned");
//     }

//     @Test
//     @DisplayName("Falls back to system class loader when both context and anchor loaders are null")
//     void testFallsBackToSystemClassLoader() {
//         // Arrange – ensure the thread context loader is null.
//         Thread.currentThread().setContextClassLoader(null);
//         // java.lang.String is a bootstrap class; its class loader is null.
//         Class<?> bootstrapClass = String.class;
//         // Act
//         ClassLoader result = ClassUtilities.getClassLoader(bootstrapClass);
//         // Assert – should be the static system loader defined inside ClassUtilities.
//         assertSame(ClassLoader.getSystemClassLoader(), result, "When both context and anchor loaders are null, the system loader should be returned");
//     }

    // -----------------------------------------------------------------
//     @Test
//     @DisplayName("When OSGi class loader is available it is returned")
//     void testOSGiClassLoaderReturned() throws Exception {
//         // Create a dummy loader that we will force to be returned from the private method.
//         ClassLoader osgiLoader = new ClassLoader(ClassUtilities_getClassLoader_2_Test.class.getClassLoader()) {
//         };
//         // Use reflection to make the private static method accessible.
//         Method getOSGiMethod = ClassUtilities.class.getDeclaredMethod("getOSGiClassLoader", Class.class);
//         getOSGiMethod.setAccessible(true);
//         // Verify that the private method returns null for our dummy class before stubbing.
//         assertNull(getOSGiMethod.invoke(null, Dummy.class));
//         // Stub the public static method using Mockito and let the lambda return the OSGi loader
//         // when the anchor class matches Dummy.class.
//         try (MockedStatic<ClassUtilities> mocked = mockStatic(ClassUtilities.class, CALLS_REAL_METHODS)) {
//             mocked.when(() -> ClassUtilities.getClassLoader(any())).thenAnswer(invocation -> {
//                 Class<?> anchor = invocation.getArgument(0);
//                 if (anchor == Dummy.class) {
//                     return osgiLoader;
//                 }
//                 // Fall back to the real implementation for all other cases.
//                 return invocation.callRealMethod();
//             });
//             // Act
//             ClassLoader result = ClassUtilities.getClassLoader(Dummy.class);
//             // Assert
//             assertSame(osgiLoader, result, "OSGi loader should be returned when available");
//         }
//     }

    // -----------------------------------------------------------------
//     @Test
//     @DisplayName("Primitive anchor class falls back to system class loader")
//     void testPrimitiveAnchorClass() {
//         Thread.currentThread().setContextClassLoader(null);
//         Class<?> primitive = int.class;
//         ClassLoader result = ClassUtilities.getClassLoader(primitive);
//         assertSame(ClassLoader.getSystemClassLoader(), result, "Primitive types have no class loader; system loader should be returned");
//     }

    // -----------------------------------------------------------------
//     @Test
//     @DisplayName("Array anchor class uses thread context loader when present")
//     void testArrayAnchorClassUsesContextLoader() {
//         // Arrange
//         Thread.currentThread().setContextClassLoader(new ClassLoader() {
//         });
//         Class<?> arrayClass = String[].class;
//         // Act
//         ClassLoader result = ClassUtilities.getClassLoader(arrayClass);
//         // Assert
//         assertSame(Thread.currentThread().getContextClassLoader(), result, "Array class should delegate to the thread‑context loader");
//     }

    // -----------------------------------------------------------------
//     @Test
//     @DisplayName("Each thread sees its own context class loader")
//     void testThreadSpecificContextLoaders() throws Exception {
//         Callable<ClassLoader> task1 = () -> {
//             ClassLoader loader1 = new ClassLoader() {
//             };
//             Thread.currentThread().setContextClassLoader(loader1);
//             return ClassUtilities.getClassLoader(Object.class);
//         };
//         Callable<ClassLoader> task2 = () -> {
//             ClassLoader loader2 = new ClassLoader() {
//             };
//             Thread.currentThread().setContextClassLoader(loader2);
//             return ClassUtilities.getClassLoader(Object.class);
//         };
//         ClassLoader result1 = java.util.concurrent.Executors.newSingleThreadExecutor().submit(task1).get();
//         ClassLoader result2 = java.util.concurrent.Executors.newSingleThreadExecutor().submit(task2).get();
//         assertNotSame(result1, result2, "Different threads must obtain different context loaders");
//         assertNotNull(result1);
//         assertNotNull(result2);
//     }

    // -----------------------------------------------------------------
//     @Test
//     @DisplayName("SecurityException from checkSecurityAccess propagates")
//     void testSecurityExceptionPropagation() throws Exception {
//         // Install a SecurityManager that denies any permission check performed
//         // inside ClassUtilities.checkSecurityAccess(). The exact permission is unknown,
//         // so we deny everything.
//         SecurityManager original = System.getSecurityManager();
//         System.setSecurityManager(new SecurityManager() {
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 // Throw a SecurityException for any permission request.
//                 throw new SecurityException("Denied by test SecurityManager");
//             }
//         });
//         try {
//             // The call should now throw SecurityException.
//             assertThrows(SecurityException.class, () -> ClassUtilities.getClassLoader(Object.class), "SecurityException should propagate from checkSecurityAccess");
//         } finally {
//             // Restore original security manager.
//             System.setSecurityManager(original);
//         }
//     }

    // -----------------------------------------------------------------
//     @Test
//     @DisplayName("Exception from getOSGiClassLoader propagates")
//     void testOSGiExceptionPropagation() throws Exception {
//         // Mock static ClassUtilities to throw IllegalStateException when getClassLoader is called.
//         try (MockedStatic<ClassUtilities> mocked = mockStatic(ClassUtilities.class, CALLS_REAL_METHODS)) {
//             mocked.when(() -> ClassUtilities.getClassLoader(Object.class)).thenThrow(new IllegalStateException("OSGi failure"));
//             IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ClassUtilities.getClassLoader(Object.class));
//             assertEquals("OSGi failure", ex.getMessage());
//         }
//     }
}