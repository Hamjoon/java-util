package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Proxy;
import java.security.Permission;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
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
     * Provides arguments for the {@link #getClassLoaderName_parameterisedTests} method.
     *
     * Each {@link Arguments} consists of:
     *   1. The {@link Class} under test,
     *   2. The {@link ExpectedResult} enum value,
     *   3. A textual description (used as the test display name).
     */
//     private static Stream<org.junit.jupiter.params.provider.Arguments> classLoaderNameProvider() throws Exception {
//         return Stream.of(// Bootstrap classes – should return "bootstrap"
//         Arguments.of(resolveClass("java.lang.Object"), ExpectedResult.BOOTSTRAP, "Bootstrap class java.lang.Object"), Arguments.of(resolveClass("int"), ExpectedResult.BOOTSTRAP, "Primitive type int"), Arguments.of(resolveClass("int[]"), ExpectedResult.BOOTSTRAP, "Array of primitive int[]"), Arguments.of(resolveClass("java.lang.Integer"), ExpectedResult.BOOTSTRAP, "Wrapper class java.lang.Integer (bootstrap)"), Arguments.of(resolveClass("java.util.List"), ExpectedResult.BOOTSTRAP, "Core JDK interface java.util.List"), Arguments.of(resolveClass("java.sql.Connection"), ExpectedResult.BOOTSTRAP, "JDK extension class java.sql.Connection"), Arguments.of(resolveClass("void"), ExpectedResult.BOOTSTRAP, "Void primitive type"), // Non‑bootstrap / application classes – should NOT return "bootstrap"
//         Arguments.of(resolveClass("java.util.ArrayList"), ExpectedResult.NON_BOOTSTRAP, "Standard library class java.util.ArrayList (application class loader)"), Arguments.of(resolveClass("com.cedarsoftware.util.ReflectionUtilsTestHelper"), ExpectedResult.NON_BOOTSTRAP, "User‑defined helper class"), Arguments.of(resolveClass("java.lang.String[]"), ExpectedResult.NON_BOOTSTRAP, "Array of non‑primitive java.lang.String[]"), Arguments.of(resolveClass("java.lang.String[][]"), ExpectedResult.NON_BOOTSTRAP, "Multi‑dimensional array java.lang.String[][]"), Arguments.of(resolveClass("int[][]"), ExpectedResult.BOOTSTRAP, "Multi‑dimensional array of primitive int[][]"), Arguments.of(resolveClass("java.lang.reflect.Proxy$Proxy0"), ExpectedResult.NON_BOOTSTRAP, "Dynamically generated proxy class"), // Null input – should throw NullPointerException
//         Arguments.of(null, ExpectedResult.NULL_POINTER, "Null reference should cause NPE"));
//     }

    /**
     * Verify that a class loaded by the bootstrap class loader returns the literal
     * string {@code "bootstrap"}.
     */
    @Test
    void getClassLoaderName_returnsBootstrapForBootstrapClass() {
        // GIVEN
        Class<?> bootstrapClass = java.lang.String.class;
        // WHEN
        String loaderName = ReflectionUtils.getClassLoaderName(bootstrapClass);
        // THEN
        assertEquals("bootstrap", loaderName, "Expected bootstrap class loader name to be the literal \"bootstrap\"");
    }

    /**
     * Verify that a class loaded by the application class loader returns a non‑null,
     * non‑bootstrap string representation.
     */
    @Test
    void getClassLoaderName_returnsNonBootstrapForApplicationClass() {
        // GIVEN
        Class<?> appClass = ReflectionUtils_getClassLoaderName_Test.class;
        // WHEN
        String loaderName = ReflectionUtils.getClassLoaderName(appClass);
        // THEN
        assertNotNull(loaderName, "Loader name should never be null");
        assertNotEquals("bootstrap", loaderName, "Application classes should not be reported as \"bootstrap\"");
        // The exact format depends on the runtime, but it should contain the class loader's class name.
        assertTrue(loaderName.contains(appClass.getClassLoader().getClass().getSimpleName()), "Loader name should contain the concrete class loader type");
    }

    /**
     * Parameterised test that validates {@link ReflectionUtils#getClassLoaderName(Class)} for
     * a wide range of class loader scenarios.
     *
     * @param clazz          the class to pass to the method under test (may be {@code null})
     * @param expectedResult the expected outcome defined in the JSON test data
     * @param description    a human‑readable description for the test case
     */
//     @ParameterizedTest(name = "{2}")
//     @MethodSource("classLoaderNameProvider")
//     void getClassLoaderName_parameterisedTests(Class<?> clazz, ExpectedResult expectedResult, String description) {
//         switch(expectedResult) {
//             case BOOTSTRAP:
//                 // The method must return the literal "bootstrap"
//                 assertEquals("bootstrap", ReflectionUtils.getClassLoaderName(clazz), "Expected bootstrap for: " + description);
//                 break;
//             case NON_BOOTSTRAP:
//                 // The method must return a non‑null string that is not "bootstrap"
//                 String result = ReflectionUtils.getClassLoaderName(clazz);
//                 assertNotNull(result, "Loader name must not be null for: " + description);
//                 assertNotEquals("bootstrap", result, "Expected non‑bootstrap loader name for: " + description);
//                 // The concrete loader class name should appear in the string representation.
//                 ClassLoader loader = clazz.getClassLoader();
//                 assertNotNull(loader, "Class loader should be non‑null for non‑bootstrap class");
//                 assertTrue(result.contains(loader.getClass().getSimpleName()), "Result should contain the concrete loader type for: " + description);
//                 break;
//             case NULL_POINTER:
//                 // Passing null should raise NPE
//                 assertThrows(NullPointerException.class, () -> ReflectionUtils.getClassLoaderName(clazz), "Expected NullPointerException for null input");
//                 break;
//             default:
//                 fail("Unhandled ExpectedResult: " + expectedResult);
//         }
//     }

    /**
     * Verifies that a {@link SecurityException} thrown by {@code Class#getClassLoader()}
     * is propagated unchanged.
     *
     * The test installs a custom {@link SecurityManager} that denies the
     * {@code RuntimePermission("getClassLoader")} check.  After the test the original
     * security manager (if any) is restored.
     */
    @Test
    void getClassLoaderName_propagatesSecurityException() throws Exception {
        // Arrange: custom SecurityManager that throws SecurityException for getClassLoader permission.
        SecurityManager original = System.getSecurityManager();
        SecurityManager denyingManager = new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Allow everything except the specific permission we want to block.
                if ("getClassLoader".equals(perm.getName())) {
                    throw new SecurityException("Access to getClassLoader denied by test SecurityManager");
                }
            }
        };
        try {
            System.setSecurityManager(denyingManager);
            // Act & Assert: the call should propagate SecurityException.
            assertThrows(SecurityException.class, () -> ReflectionUtils.getClassLoaderName(Object.class), "Expected SecurityException when SecurityManager denies getClassLoader");
        } finally {
            // Restore original security manager to avoid side effects on other tests.
            System.setSecurityManager(original);
        }
    }
}