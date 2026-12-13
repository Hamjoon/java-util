package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.lang.reflect.InvocationTargetException;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_isJavaCompilerAvailable_Test {

    /**
     * Holds the original value of the system property so it can be restored after the tests.
     */
    private static String originalForceJreProperty;

    /* --------------------------------------------------------------------- */
    public static class ToolProviderStub {

        public static Object getSystemJavaCompiler() {
            // non‑null signals compiler presence
            return new Object();
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Remember the original value (may be {@code null}).
        originalForceJreProperty = System.getProperty("java.util.force.jre");
        originalForceJreProperty = System.getProperty("java.util.force.jre");
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the property is cleared before each test unless a test explicitly sets it.
        System.clearProperty("java.util.force.jre");
        System.clearProperty("java.util.force.jre");
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the property to its original state after each test.
        if (originalForceJreProperty != null) {
            System.setProperty("java.util.force.jre", originalForceJreProperty);
        } else {
            System.clearProperty("java.util.force.jre");
        }
        if (originalForceJreProperty != null) {
            System.setProperty("java.util.force.jre", originalForceJreProperty);
        } else {
            System.clearProperty("java.util.force.jre");
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Final clean‑up – make sure the property does not leak outside the test suite.
        if (originalForceJreProperty != null) {
            System.setProperty("java.util.force.jre", originalForceJreProperty);
        } else {
            System.clearProperty("java.util.force.jre");
        }
        if (originalForceJreProperty != null) {
            System.setProperty("java.util.force.jre", originalForceJreProperty);
        } else {
            System.clearProperty("java.util.force.jre");
        }
    }

    /**
     * When the system property {@code java.util.force.jre} is set to {@code true},
     * {@code isJavaCompilerAvailable()} must return {@code false} regardless of the
     * actual JDK/JRE environment.
     */
    @Test
    void returnsFalseWhenForceJrePropertyIsTrue() {
        System.setProperty("java.util.force.jre", "true");
        assertFalse(ReflectionUtils.isJavaCompilerAvailable(), "Expected false when java.util.force.jre system property is true");
    }

    /**
     * When the system property is not set, the method should behave like a direct
     * reflective call to {@code javax.tools.ToolProvider.getSystemJavaCompiler()}.
     * This test computes the expected result using the same reflective steps and
     * asserts that the utility method returns the identical value.
     */
    @Test
    void returnsCorrectValueWhenForceJrePropertyIsAbsent() {
        // Ensure the property ReflectionUtils_isJavaCompilerAvailable_Test.
        System.clearProperty("java.util.force.jre");
        boolean expected;
        try {
            Class<?> toolProvider = Class.forName("javax.tools.ToolProvider");
            Method getCompiler = toolProvider.getMethod("getSystemJavaCompiler");
            Object compiler = getCompiler.invoke(null);
            expected = compiler != null;
        } catch (Throwable ignored) {
            // Class not found, method missing, or any other reflection problem → compiler unavailable.
            expected = false;
        }
        boolean actual = ReflectionUtils.isJavaCompilerAvailable();
        assertEquals(expected, actual, "isJavaCompilerAvailable() should return the same result as a direct reflective check");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void returnsTrueWhenCompilerIsAvailable() {
        try (MockedStatic<Class> classMock = Mockito.mockStatic(Class.class)) {
            // Class.forName returns the stub class.
            classMock.when(() -> Class.forName("javax.tools.ToolProvider")).thenReturn(ToolProviderStub.class);
            // No further mocking needed – the stub's static method will be invoked.
            assertTrue(ReflectionUtils.isJavaCompilerAvailable(), "Expected true when the stub reports a non‑null compiler");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void returnsFalseWhenToolProviderClassNotFound() {
        try (MockedStatic<Class> classMock = Mockito.mockStatic(Class.class)) {
            classMock.when(() -> Class.forName("javax.tools.ToolProvider")).thenThrow(new ClassNotFoundException("simulated missing class"));
            assertFalse(ReflectionUtils.isJavaCompilerAvailable(), "Expected false when Class.forName throws ClassNotFoundException");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void returnsFalseWhenCompilerIsNull() throws Exception {
        // Mock a Class object whose getMethod returns a Method mock that yields null.
        Class<?> mockClass = Mockito.mock(Class.class);
        Method mockMethod = Mockito.mock(Method.class);
        try (MockedStatic<Class> classMock = Mockito.mockStatic(Class.class)) {
            classMock.when(() -> Class.forName("javax.tools.ToolProvider")).thenReturn(mockClass);
            Mockito.when(mockClass.getMethod("getSystemJavaCompiler")).thenReturn(mockMethod);
            Mockito.when(mockMethod.invoke(null)).thenReturn(// simulate null compiler
            null);
            assertFalse(ReflectionUtils.isJavaCompilerAvailable(), "Expected false when getSystemJavaCompiler() returns null");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void returnsTrueWhenForceJrePropertyIsFalseAndCompilerAvailable() {
        // Boolean.getBoolean returns false
        System.setProperty("java.util.force.jre", "false");
        try (MockedStatic<Class> classMock = Mockito.mockStatic(Class.class)) {
            classMock.when(() -> Class.forName("javax.tools.ToolProvider")).thenReturn(ToolProviderStub.class);
            assertTrue(ReflectionUtils.isJavaCompilerAvailable(), "Expected true when property is false and compiler is present");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void returnsFalseWhenGetSystemJavaCompilerMethodMissing() throws Exception {
        Class<?> mockClass = Mockito.mock(Class.class);
        try (MockedStatic<Class> classMock = Mockito.mockStatic(Class.class)) {
            classMock.when(() -> Class.forName("javax.tools.ToolProvider")).thenReturn(mockClass);
            // Simulate NoSuchMethodException when the method is looked up.
            Mockito.when(mockClass.getMethod("getSystemJavaCompiler")).thenThrow(new NoSuchMethodException("method missing"));
            assertFalse(ReflectionUtils.isJavaCompilerAvailable(), "Expected false when getSystemJavaCompiler method is absent");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void returnsFalseWhenInvocationThrowsException() throws Exception {
        Class<?> mockClass = Mockito.mock(Class.class);
        Method mockMethod = Mockito.mock(Method.class);
        InvocationTargetException wrapped = new InvocationTargetException(new RuntimeException("simulated failure"));
        try (MockedStatic<Class> classMock = Mockito.mockStatic(Class.class)) {
            classMock.when(() -> Class.forName("javax.tools.ToolProvider")).thenReturn(mockClass);
            Mockito.when(mockClass.getMethod("getSystemJavaCompiler")).thenReturn(mockMethod);
            Mockito.when(mockMethod.invoke(null)).thenThrow(wrapped);
            assertFalse(ReflectionUtils.isJavaCompilerAvailable(), "Expected false when invoking getSystemJavaCompiler throws an exception");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void returnsFalseWhenSecurityExceptionDuringClassLoading() {
        try (MockedStatic<Class> classMock = Mockito.mockStatic(Class.class)) {
            classMock.when(() -> Class.forName("javax.tools.ToolProvider")).thenThrow(new SecurityException("access denied"));
            assertFalse(ReflectionUtils.isJavaCompilerAvailable(), "Expected false when a SecurityException is thrown during class loading");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void returnsFalseWhenLinkageErrorDuringClassLoading() {
        try (MockedStatic<Class> classMock = Mockito.mockStatic(Class.class)) {
            classMock.when(() -> Class.forName("javax.tools.ToolProvider")).thenThrow(new LinkageError("simulated linkage error"));
            assertFalse(ReflectionUtils.isJavaCompilerAvailable(), "Expected false when a LinkageError occurs while loading the class");
        }
    }
}
