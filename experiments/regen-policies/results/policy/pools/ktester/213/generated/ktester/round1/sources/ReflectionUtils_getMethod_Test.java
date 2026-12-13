package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.lang.reflect.Constructor;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getMethod_Test {

    /**
     * Simple class with a variety of methods for testing.
     */
    static class TestClass {

        public void noArg() {
        }

        public String withArg(String s) {
            return s;
        }

        // overloaded methods
        public void overloaded() {
        }

        public void overloaded(String s) {
        }

        public void overloaded(int i) {
        }

        // method declared in superclass
        public String toString() {
            return "TestClass";
        }
    }

    /**
     * Subclass that does not override any method but inherits from TestClass.
     */
    static class SubClass extends TestClass {
    }

    /* -------------------------------------------------------------
     *  Test helper classes – a small hierarchy that mimics the JSON
     *  test data (Base / Sub) with a variety of method signatures.
     * ------------------------------------------------------------- */
    static class Base {

        protected String baseMethod() {
            return "base";
        }

        private void privateBaseMethod() {
        }

        public static void staticBaseMethod() {
        }

        public void overloadedMethod(String s) {
        }

        public void overloadedMethod(Integer i) {
        }

        public void primitiveMethod(int i) {
        }

        public void varArgsMethod(String... args) {
        }
    }

    static class Sub extends Base {

        public void subMethod() {
        }

        private void privateSubMethod() {
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Ensure a clean cache before the suite runs.
        ReflectionUtils.setMethodCache(new ConcurrentHashMap<>());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clear the cache after all tests to avoid side effects for other test suites.
        ReflectionUtils.setMethodCache(new ConcurrentHashMap<>());
    }

    /**
     * Utility to read a private static field via reflection for test verification only.
     */
    private static Object getStaticField(Class<?> clazz, String fieldName) {
        try {
            java.lang.reflect.Field f = clazz.getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> nullArgumentProvider() {
        return Stream.of(Arguments.of("null class argument", null, "anyMethod", new Class<?>[0], IllegalArgumentException.class, "class cannot be null"), Arguments.of("null method name argument", String.class, null, new Class<?>[0], IllegalArgumentException.class, "methodName cannot be null"));
    }

    /**
     * Helper that creates an instance of the private {@code MethodCacheKey} class
     * via reflection. This allows the test to query the cache without needing
     * direct access to the private inner class.
     */
    private static Object createCacheKey(Class<?> c, String methodName, Class<?>[] types) {
        try {
            Class<?> keyClass = Class.forName("com.cedarsoftware.util.ReflectionUtils$MethodCacheKey");
            Constructor<?> ctor = keyClass.getDeclaredConstructor(Class.class, String.class, Class[].class);
            ctor.setAccessible(true);
            return ctor.newInstance(c, methodName, types);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testGetMethodFoundInClass_NoParameters() {
        Method m = ReflectionUtils.getMethod(TestClass.class, "noArg");
        assertNotNull(m, "Method should be found");
        assertEquals("noArg", m.getName());
        assertEquals(0, m.getParameterCount());
    }

    @Test
    void testGetMethodFoundInClass_WithParameters() throws NoSuchMethodException {
        Method expected = TestClass.class.getDeclaredMethod("withArg", String.class);
        Method actual = ReflectionUtils.getMethod(TestClass.class, "withArg", String.class);
        assertNotNull(actual, "Method should be found");
        assertEquals(expected, actual, "Returned method must match the declared method");
    }

    @Test
    void testGetMethodOverloaded_WithStringParameter() throws NoSuchMethodException {
        Method expected = TestClass.class.getDeclaredMethod("overloaded", String.class);
        Method actual = ReflectionUtils.getMethod(TestClass.class, "overloaded", String.class);
        assertNotNull(actual);
        assertEquals(expected, actual);
    }

    @Test
    void testGetMethodOverloaded_WithIntParameter() throws NoSuchMethodException {
        Method expected = TestClass.class.getDeclaredMethod("overloaded", int.class);
        Method actual = ReflectionUtils.getMethod(TestClass.class, "overloaded", int.class);
        assertNotNull(actual);
        assertEquals(expected, actual);
    }

    @Test
    void testGetMethodFoundInSuperclass() {
        // SubClass does not declare toString(), but inherits it from TestClass.
        Method m = ReflectionUtils.getMethod(SubClass.class, "toString");
        assertNotNull(m, "Inherited method should be found");
        assertEquals("toString", m.getName());
    }

    @Test
    void testGetMethodNotFoundReturnsNull() {
        Method m = ReflectionUtils.getMethod(TestClass.class, "nonExistentMethod");
        assertNull(m, "Non‑existent method should return null");
    }

    @Test
    void testGetMethodNullClassThrows() {
        assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getMethod(null, "anyMethod"), "Null class argument should cause IllegalArgumentException");
    }

    @Test
    void testGetMethodNullNameThrows() {
        assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getMethod(TestClass.class, null), "Null method name argument should cause IllegalArgumentException");
    }

    @Test
    void testGetMethodCacheIsUsed() {
        // First call populates the cache.
        Method first = ReflectionUtils.getMethod(TestClass.class, "noArg");
        // Directly retrieve the cache map to verify the entry exists.
        @SuppressWarnings("unchecked")
        Map<Object, Method> cache = (Map<Object, Method>) getStaticField(ReflectionUtils.class, "METHOD_CACHE");
        Object key = createCacheKey(TestClass.class, "noArg", new Class<?>[0]);
        assertTrue(cache.containsKey(key), "Cache should contain the key after first lookup");
        // Second call should hit the cache (no exception, same instance expected).
        Method second = ReflectionUtils.getMethod(TestClass.class, "noArg");
        assertSame(first, second, "Subsequent lookups should return the cached Method instance");
    }

    /* -------------------------------------------------------------
     *  Null‑argument validation – parameterized for brevity.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullArgumentProvider")
    void testNullArguments(String description, Class<?> c, String methodName, Class<?>[] types, Class<? extends Throwable> expectedException, String expectedMessage) {
        Throwable ex = assertThrows(expectedException, () -> ReflectionUtils.getMethod(c, methodName, types));
        assertTrue(ex.getMessage().contains(expectedMessage), "Exception message should contain expected text");
    }

    /* -------------------------------------------------------------
     *  Direct declaration tests (public, private, static inherited).
     * ------------------------------------------------------------- */
    @Test
    void testPublicMethodDeclaredInClass() {
        Method m = ReflectionUtils.getMethod(Sub.class, "subMethod");
        assertNotNull(m, "Public method declared in Sub should be found");
        assertEquals("subMethod", m.getName());
        assertEquals(Sub.class, m.getDeclaringClass());
    }

    @Test
    void testPrivateMethodDeclaredInClassIsMadeAccessible() {
        Method m = ReflectionUtils.getMethod(Sub.class, "privateSubMethod");
        assertNotNull(m, "Private method declared in Sub should be found");
        assertEquals("privateSubMethod", m.getName());
        assertEquals(Sub.class, m.getDeclaringClass());
        // Since ReflectionUtils tries to make the method accessible, the flag should be true.
        assertTrue(m.canAccess(null) || m.isAccessible(), "Method should be accessible after retrieval");
    }

    @Test
    void testStaticMethodInheritedFromSuperclass() {
        Method m = ReflectionUtils.getMethod(Sub.class, "staticBaseMethod");
        assertNotNull(m, "Static method inherited from Base should be found");
        assertEquals("staticBaseMethod", m.getName());
        assertEquals(Base.class, m.getDeclaringClass());
    }

    /* -------------------------------------------------------------
     *  Inheritance tests (protected & private superclass methods).
     * ------------------------------------------------------------- */
    @Test
    void testProtectedMethodInheritedFromSuperclass() {
        Method m = ReflectionUtils.getMethod(Sub.class, "baseMethod");
        assertNotNull(m, "Protected method from Base should be found via Sub");
        assertEquals("baseMethod", m.getName());
        assertEquals(Base.class, m.getDeclaringClass());
    }

    @Test
    void testPrivateMethodInSuperclassIsFoundAndMadeAccessible() {
        Method m = ReflectionUtils.getMethod(Sub.class, "privateBaseMethod");
        assertNotNull(m, "Private method in Base should be reachable via traversal");
        assertEquals("privateBaseMethod", m.getName());
        assertEquals(Base.class, m.getDeclaringClass());
        assertTrue(m.canAccess(null) || m.isAccessible(), "Private superclass method should be made accessible");
    }

    /* -------------------------------------------------------------
     *  Parameter‑type matching tests (primitive vs wrapper, overloads).
     * ------------------------------------------------------------- */
    @Test
    void testPrimitiveParameterExactMatch() {
        Method m = ReflectionUtils.getMethod(Sub.class, "primitiveMethod", int.class);
        assertNotNull(m, "Method with primitive int parameter should be found");
        assertEquals("primitiveMethod", m.getName());
        assertArrayEquals(new Class<?>[] { int.class }, m.getParameterTypes());
    }

    @Test
    void testWrapperParameterDoesNotMatchPrimitive() {
        Method m = ReflectionUtils.getMethod(Sub.class, "primitiveMethod", Integer.class);
        assertNull(m, "Integer.class should not match method expecting primitive int");
    }

    @Test
    void testOverloadedMethodStringParameter() throws NoSuchMethodException {
        Method expected = Sub.class.getDeclaredMethod("overloadedMethod", String.class);
        Method actual = ReflectionUtils.getMethod(Sub.class, "overloadedMethod", String.class);
        assertNotNull(actual);
        assertEquals(expected, actual);
    }

    @Test
    void testOverloadedMethodIntegerParameter() throws NoSuchMethodException {
        Method expected = Sub.class.getDeclaredMethod("overloadedMethod", Integer.class);
        Method actual = ReflectionUtils.getMethod(Sub.class, "overloadedMethod", Integer.class);
        assertNotNull(actual);
        assertEquals(expected, actual);
    }

    /* -------------------------------------------------------------
     *  Var‑args handling – supplied as an array type.
     * ------------------------------------------------------------- */
    @Test
    void testVarArgsMethodLookup() throws NoSuchMethodException {
        Method expected = Sub.class.getDeclaredMethod("varArgsMethod", String[].class);
        Method actual = ReflectionUtils.getMethod(Sub.class, "varArgsMethod", String[].class);
        assertNotNull(actual);
        assertEquals(expected, actual);
    }

    /* -------------------------------------------------------------
     *  Non‑existent method & signature mismatch.
     * ------------------------------------------------------------- */
    @Test
    void testMethodDoesNotExistReturnsNull() {
        Method m = ReflectionUtils.getMethod(Sub.class, "doesNotExist");
        assertNull(m, "Lookup of a non‑existent method should return null");
    }

    @Test
    void testExistingMethodWithWrongSignatureReturnsNull() {
        Method m = ReflectionUtils.getMethod(Sub.class, "subMethod", String.class);
        assertNull(m, "Method exists but with different signature – should return null");
    }

    /* -------------------------------------------------------------
     *  Cache reuse – verifies that subsequent identical lookups hit the cache.
     * ------------------------------------------------------------- */
    @Test
    void testMethodCacheReuse() {
        // First lookup populates the cache.
        Method first = ReflectionUtils.getMethod(Sub.class, "subMethod");
        assertNotNull(first, "First lookup must succeed");
        // Retrieve the underlying cache map via reflection.
        @SuppressWarnings("unchecked")
        Map<Object, Method> cache = (Map<Object, Method>) getStaticField(ReflectionUtils.class, "METHOD_CACHE");
        Object key = createCacheKey(Sub.class, "subMethod", new Class<?>[0]);
        assertTrue(cache.containsKey(key), "Cache should contain the key after first lookup");
        // Second lookup should return the exact same Method instance.
        Method second = ReflectionUtils.getMethod(Sub.class, "subMethod");
        assertSame(first, second, "Subsequent lookup must return the cached Method instance");
    }
}
