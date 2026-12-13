package com.cedarsoftware.util;

import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

class ReflectionUtils_getNonOverloadedMethod_Test {

    /**
     * Simple class with a single public method – used for the happy‑path test.
     */
    static class SimpleClass {

        @Override
        public String toString() {
            return "SimpleClass";
        }
    }

    /**
     * Class that defines two overloads of the same method name – used to trigger the overload check.
     */
    static class OverloadedClass {

        public void foo() {
        }

        public void foo(int i) {
        }
    }

    /**
     * Class that does not declare the requested method – used to trigger the "not found" case.
     */
    static class NoSuchMethodClass {
    }

    /**
     * Class with a unique public no‑arg method.
     */
    static class UniqueMethodClass {

        public void uniqueMethod() {
        }
    }

    /**
     * Class with a public static no‑arg method.
     */
    static class StaticMethodClass {

        public static void staticMethod() {
        }
    }

    /**
     * Superclass defining a public method that will be inherited.
     */
    static class SuperClass {

        public void inheritedMethod() {
        }
    }

    /**
     * Subclass that inherits {@code inheritedMethod} from {@link SuperClass}.
     */
    static class SubClass extends SuperClass {
    }

    /**
     * Simple interface with a single method.
     */
    interface InterfaceType {

        void interfaceMethod();
    }

    /**
     * Class implementing the interface – the method is public by default.
     */
    static class ImplementationClass implements InterfaceType {

        @Override
        public void interfaceMethod() {
        }
    }

    /**
     * Class with two overloads of the same name – used for overload detection test.
     */
    static class OverloadedMethodClass {

        public void overloaded() {
        }

        public void overloaded(int i) {
        }
    }

    /**
     * Class that only has a private method – should be invisible to getMethods().
     */
    static class PrivateOnlyMethodClass {

        @SuppressWarnings("unused")
        private void privateMethod() {
        }
    }

    /**
     * Class used to test caching – contains a single method.
     */
    static class CacheTestClass {

        public void cachedMethod() {
        }
    }

    /**
     * Superclass with a public method that will be overridden.
     */
    static class OverridingSuperClass {

        public void overriddenMethod() {
        }
    }

    /**
     * Subclass that overrides the method from the superclass.
     */
    static class OverridingSubClass extends OverridingSuperClass {

        @Override
        public void overriddenMethod() {
        }
    }

    @BeforeEach
    void beforeEach() throws Exception {
        // Replace the internal cache with a fresh, thread‑safe map to avoid cross‑test contamination.
        // ReflectionUtils provides a public setter for the cache.
        ReflectionUtils.setMethodCache(new ConcurrentHashMap<>());
    }

    /**
     * Invalid‑argument scenarios (null class, null/blank method name).
     */
    static Stream<Arguments> invalidArgumentProvider() {
        return Stream.of(// null class
        Arguments.of(null, "anyMethod", "Attempted to call getMethod() [anyMethod]() on a null class."), // null method name
        Arguments.of(SimpleClass.class, null, "Attempted to call getMethod() with a null or blank method name"), // blank method name (empty string)
        Arguments.of(SimpleClass.class, "", "Attempted to call getMethod() with a null or blank method name"), // blank method name (whitespace only)
        Arguments.of(SimpleClass.class, "   ", "Attempted to call getMethod() with a null or blank method name"));
    }

    /**
     * Successful retrieval scenarios (unique, static, inherited, interface, overridden).
     */
    static Stream<Arguments> successfulRetrievalProvider() {
        return Stream.of(// unique method
        Arguments.of(UniqueMethodClass.class, "uniqueMethod", UniqueMethodClass.class, "uniqueMethod"), // static method
        Arguments.of(StaticMethodClass.class, "staticMethod", StaticMethodClass.class, "staticMethod"), // inherited method
        Arguments.of(SubClass.class, "inheritedMethod", SuperClass.class, "inheritedMethod"), // interface method
        Arguments.of(ImplementationClass.class, "interfaceMethod", InterfaceType.class, "interfaceMethod"), // overridden method – the subclass version should be returned
        Arguments.of(OverridingSubClass.class, "overriddenMethod", OverridingSubClass.class, "overriddenMethod"));
    }

    /**
     * Overload detection scenarios.
     */
    static Stream<Arguments> overloadProvider() {
        return Stream.of(Arguments.of(OverloadedClass.class, "foo", "Method: foo() called on a class with overloaded methods"), Arguments.of(OverloadedMethodClass.class, "overloaded", "Method: overloaded() called on a class with overloaded methods"));
    }

    /**
     * Method‑not‑found scenarios (non‑existent, private‑only, primitive).
     */
    static Stream<Arguments> notFoundProvider() {
        return Stream.of(Arguments.of(NoSuchMethodClass.class, "nonExistent", "Method: nonExistent() is not found on class"), Arguments.of(PrivateOnlyMethodClass.class, "privateMethod", "Method: privateMethod() is not found on class"), Arguments.of(int.class, "intValue", "Method: intValue() is not not found on class"));
    }

    @Test
    void shouldReturnMethodWhenExactlyOneMatchExists() {
        Method m = ReflectionUtils.getNonOverloadedMethod(SimpleClass.class, "toString");
        assertNotNull(m, "Method should be found");
        assertEquals("toString", m.getName());
        // Verify that the method belongs to the expected class (or a superclass)
        assertTrue(m.getDeclaringClass().isAssignableFrom(SimpleClass.class) || SimpleClass.class.isAssignableFrom(m.getDeclaringClass()));
    }

    @Test
    void shouldCacheMethodAndReturnSameInstanceOnSubsequentCalls() {
        Method first = ReflectionUtils.getNonOverloadedMethod(SimpleClass.class, "toString");
        Method second = ReflectionUtils.getNonOverloadedMethod(SimpleClass.class, "toString");
        assertSame(first, second, "Subsequent calls should return the cached Method instance");
    }

    @Test
    void shouldThrowWhenClassIsNull() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getNonOverloadedMethod(null, "anyMethod"));
        assertTrue(ex.getMessage().contains("null class"));
    }

    @Test
    void shouldThrowWhenMethodNameIsNullOrBlank() {
        IllegalArgumentException ex1 = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getNonOverloadedMethod(SimpleClass.class, null));
        assertTrue(ex1.getMessage().contains("null or blank method name"));
        IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getNonOverloadedMethod(SimpleClass.class, ""));
        assertTrue(ex2.getMessage().contains("null or blank method name"));
        IllegalArgumentException ex3 = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getNonOverloadedMethod(SimpleClass.class, "   "));
        assertTrue(ex3.getMessage().contains("null or blank method name"));
    }

//     @Test
//     void shouldThrowWhenMethodIsNotFound() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getNonOverloadedMethod(clazz, methodName));
//         assertTrue(ex.getMessage().contains(expectedMessageFragment), () -> "Exception message should contain not‑found hint: \"" + expectedMessageFragment + "\"");
//     }

    @Test
    void shouldThrowWhenMethodIsOverloaded() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getNonOverloadedMethod(OverloadedClass.class, "foo"));
        assertTrue(ex.getMessage().contains("overloaded methods"));
    }

    @ParameterizedTest(name = "[{index}] clazz={0}, methodName={1}")
    @MethodSource("invalidArgumentProvider")
    void shouldThrowIllegalArgumentExceptionForInvalidArguments(Class<?> clazz, String methodName, String expectedMessageFragment) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getNonOverloadedMethod(clazz, methodName));
        assertTrue(ex.getMessage().contains(expectedMessageFragment), () -> "Exception message should contain: \"" + expectedMessageFragment + "\" but was: \"" + ex.getMessage() + "\"");
    }

    @ParameterizedTest(name = "[{index}] clazz={0}, method={1}")
    @MethodSource("successfulRetrievalProvider")
    void shouldReturnCorrectMethodForValidScenarios(Class<?> clazz, String methodName, Class<?> expectedDeclaringClass, String expectedMethodName) {
        Method m = ReflectionUtils.getNonOverloadedMethod(clazz, methodName);
        assertNotNull(m, "Method should be found");
        assertEquals(expectedMethodName, m.getName(), "Method name should match");
        // The declaring class may be a superclass or the class itself.
        assertTrue(expectedDeclaringClass.isAssignableFrom(m.getDeclaringClass()) || m.getDeclaringClass().isAssignableFrom(expectedDeclaringClass), () -> "Declaring class should be compatible with expected: " + expectedDeclaringClass.getName() + " but was: " + m.getDeclaringClass().getName());
    }

    @ParameterizedTest(name = "[{index}] clazz={0}, method={1}")
    @MethodSource("overloadProvider")
    void shouldDetectOverloadedMethodsAndThrow(Class<?> clazz, String methodName, String expectedMessageFragment) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getNonOverloadedMethod(clazz, methodName));
        assertTrue(ex.getMessage().contains(expectedMessageFragment), () -> "Exception message should contain overload hint: \"" + expectedMessageFragment + "\"");
    }

    @Test
    void cacheBehaviorShouldReturnIdenticalMethodInstanceAcrossMultipleCalls() {
        // First call – populates the cache
        Method first = ReflectionUtils.getNonOverloadedMethod(CacheTestClass.class, "cachedMethod");
        // Second call – should retrieve from cache
        Method second = ReflectionUtils.getNonOverloadedMethod(CacheTestClass.class, "cachedMethod");
        assertSame(first, second, "Method instances must be identical due to caching");
    }
}