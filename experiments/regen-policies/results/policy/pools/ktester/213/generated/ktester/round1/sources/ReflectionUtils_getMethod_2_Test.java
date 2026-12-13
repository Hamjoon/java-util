package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getMethod_2_Test {

    static class SuperClass {

        public void superMethod() {
        }

        protected void protectedSuperMethod(Object o) {
        }

        public void overridden() {
        }
    }

    static class SubClass extends SuperClass {

        public void subMethod() {
        }

        public void overloaded() {
        }

        public void overloaded(String a) {
        }

        public void overloaded(String a, int b) {
        }

        // overrides SuperClass.overridden()
        public void overridden() {
        }
    }

    /**
     * Simple class with a private method
     */
    static class PrivateMethodClass {

        private void privateMethod() {
        }
    }

    /**
     * Class containing primitive‑typed parameters
     */
    static class PrimitiveClass {

        public void primitiveMethod(int i, double d) {
        }
    }

    /**
     * Class with a var‑args method
     */
    static class VarargsClass {

        public void varargsMethod(String... args) {
        }
    }

    /**
     * Class with a static method
     */
    static class StaticMethodClass {

        public static void staticMethod() {
        }
    }

    /**
     * Class with a generic parameter (erased to List)
     */
    static class GenericClass {

        public void genericMethod(List<String> list) {
        }
    }

    /**
     * Class with overloaded process() methods
     */
    static class OverloadClass {

        public void process() {
        }

        public void process(Object a) {
        }

        public void process(Object a, Object b) {
        }
    }

    /**
     * Sample class used for simple cache tests
     */
    static class SampleClass {

        public void noArgMethod() {
        }
    }

    /**
     * Class with two overloads that cause ambiguity for the placeholder‑type algorithm
     */
    static class AmbiguousClass {

        public void duplicate(String s) {
        }

        public void duplicate(Integer i) {
        }
    }

    /**
     * Interface with a default method (should not be found by class‑only search)
     */
    interface DefaultInterface {

        default void interfaceMethod() {
        }
    }

    /**
     * Implements the interface but does not override the default method
     */
    static class InterfaceImplClass implements DefaultInterface {
    }

    /**
     * Class with a protected method in the superclass
     */
    static class SubProtectedClass extends SuperClass {
    }

    /**
     * Class that overrides a method from its superclass
     */
    static class SubOverrideClass extends SuperClass {

        @Override
        public void overridden() {
        }
    }

    /**
     * Simple class with a method that returns void and takes no arguments
     */
    static class NoArgClass {

        public void noArgMethod() {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the static method cache is empty before each test so that caching
        // does not interfere with test isolation.
        ReflectionUtils.setMethodCache(new HashMap<>());
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up after each test – reset the cache again just in case.
        ReflectionUtils.setMethodCache(new HashMap<>());
    }

    /* --------------------------------------------------------------------- */
    private static Object createMethodCacheKey(Class<?> beanClass, String methodName, Class<?>[] types) {
        try {
            // MethodCacheKey is a static inner class of ReflectionUtils.
            Class<?>[] inner = ReflectionUtils.class.getDeclaredClasses();
            Class<?> keyClass = null;
            for (Class<?> c : inner) {
                if ("MethodCacheKey".equals(c.getSimpleName())) {
                    keyClass = c;
                    break;
                }
            }
            if (keyClass == null) {
                throw new IllegalStateException("MethodCacheKey class not found");
            }
            // The constructor signature is (Class, String, Class[])
            java.lang.reflect.Constructor<?> ctor = keyClass.getDeclaredConstructor(Class.class, String.class, Class[].class);
            ctor.setAccessible(true);
            return ctor.newInstance(beanClass, methodName, types);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create MethodCacheKey", e);
        }
    }

    @Test
    void getMethod_validMethod_noArgs() {
        SubClass instance = new SubClass();
        Method m = ReflectionUtils.getMethod(instance, "subMethod", 0);
        assertNotNull(m);
        assertEquals("subMethod", m.getName());
        assertEquals(0, m.getParameterCount());
    }

    @Test
    void getMethod_validMethod_oneArg() {
        SubClass instance = new SubClass();
        Method m = ReflectionUtils.getMethod(instance, "overloaded", 1);
        assertNotNull(m);
        assertEquals("overloaded", m.getName());
        assertEquals(1, m.getParameterCount());
    }

    @Test
    void getMethod_validMethod_twoArgs() {
        SubClass instance = new SubClass();
        Method m = ReflectionUtils.getMethod(instance, "overloaded", 2);
        assertNotNull(m);
        assertEquals("overloaded", m.getName());
        assertEquals(2, m.getParameterCount());
    }

    @Test
    void getMethod_inheritedMethod() {
        SubClass instance = new SubClass();
        Method m = ReflectionUtils.getMethod(instance, "superMethod", 0);
        assertNotNull(m);
        assertEquals("superMethod", m.getName());
        assertEquals(SuperClass.class, m.getDeclaringClass());
    }

    @Test
    void getMethod_methodNotFound_throwsException() {
        SampleClass instance = new SampleClass();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getMethod(instance, "nonExistent", 2));
        assertTrue(ex.getMessage().contains("Method 'nonExistent' with 2 parameters not found"));
    }

    @Test
    void getMethod_nullInstance_throwsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getMethod(null, "anyMethod", 0));
        assertTrue(ex.getMessage().contains("Object instance cannot be null"));
    }

    @Test
    void getMethod_nullMethodName_throwsException() {
        SubClass instance = new SubClass();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getMethod(instance, null, 0));
        assertTrue(ex.getMessage().contains("cannot be null"));
    }

    @Test
    void getMethod_negativeArgCount_throwsException() {
        SubClass instance = new SubClass();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getMethod(instance, "subMethod", -1));
        assertTrue(ex.getMessage().contains("cannot be negative"));
    }

    @Test
    void getMethod_cachesResult() {
        SubClass instance = new SubClass();
        // First call – cache is empty
        Method first = ReflectionUtils.getMethod(instance, "subMethod", 0);
        assertNotNull(first);
        // Second call – should retrieve the same Method object from the cache
        Method second = ReflectionUtils.getMethod(instance, "subMethod", 0);
        assertSame(first, second, "Method should be cached and the same instance returned");
    }

    @Test
    void getMethod_emptyMethodName_throwsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getMethod(new SampleClass(), "", 0));
        assertTrue(ex.getMessage().contains("not found"));
    }

    @Test
    void getMethod_protectedSuperMethod() {
        SubProtectedClass instance = new SubProtectedClass();
        Method m = ReflectionUtils.getMethod(instance, "protectedSuperMethod", 1);
        assertNotNull(m);
        assertEquals("protectedSuperMethod", m.getName());
        assertEquals(1, m.getParameterCount());
        assertEquals(SuperClass.class, m.getDeclaringClass());
    }

    @Test
    void getMethod_staticMethod() {
        StaticMethodClass instance = new StaticMethodClass();
        Method m = ReflectionUtils.getMethod(instance, "staticMethod", 0);
        assertNotNull(m);
        assertTrue(java.lang.reflect.Modifier.isStatic(m.getModifiers()));
    }

    @Test
    void getMethod_privateMethod_accessibleFlagSet() {
        PrivateMethodClass instance = new PrivateMethodClass();
        Method m = ReflectionUtils.getMethod(instance, "privateMethod", 0);
        assertNotNull(m);
        assertTrue(m.isAccessible() || m.canAccess(instance));
    }

    @Test
    void getMethod_primitiveParameters() {
        PrimitiveClass instance = new PrimitiveClass();
        Method m = ReflectionUtils.getMethod(instance, "primitiveMethod", 2);
        assertNotNull(m);
        Class<?>[] params = m.getParameterTypes();
        assertArrayEquals(new Class<?>[] { int.class, double.class }, params);
    }

    @Test
    void getMethod_varargsMethod() {
        VarargsClass instance = new VarargsClass();
        Method m = ReflectionUtils.getMethod(instance, "varargsMethod", 1);
        assertNotNull(m);
        assertTrue(m.isVarArgs());
        assertEquals(String[].class, m.getParameterTypes()[0]);
    }

    @Test
    void getMethod_genericParameter() {
        GenericClass instance = new GenericClass();
        Method m = ReflectionUtils.getMethod(instance, "genericMethod", 1);
        assertNotNull(m);
        // type erasure
        assertEquals(List.class, m.getParameterTypes()[0]);
    }

    @Test
    void getMethod_overriddenMethodSelection() {
        SubOverrideClass instance = new SubOverrideClass();
        Method m = ReflectionUtils.getMethod(instance, "overridden", 0);
        assertNotNull(m);
        assertEquals(SubOverrideClass.class, m.getDeclaringClass());
    }

    @Test
    void getMethod_overloadedCorrectSelection() {
        OverloadClass instance = new OverloadClass();
        Method m = ReflectionUtils.getMethod(instance, "process", 2);
        assertNotNull(m);
        assertEquals(2, m.getParameterCount());
    }

    @Test
    void getMethod_interfaceMethod_notFound() {
        InterfaceImplClass instance = new InterfaceImplClass();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getMethod(instance, "interfaceMethod", 0));
        assertTrue(ex.getMessage().contains("not found"));
    }

    @Test
    void getMethod_cacheHitWithNullValue_returnsNull() throws Exception {
        SampleClass instance = new SampleClass();
        // Build the cache key that getMethod will look for.
        Class<?> beanClass = instance.getClass();
        Class<?>[] placeholder = new Class<?>[0];
        Object key = createMethodCacheKey(beanClass, "missingMethod", placeholder);
        // Insert a key with a null value.
        Map<Object, Method> cache = new HashMap<>();
        cache.put(key, null);
        ReflectionUtils.setMethodCache(cache);
        Method result = ReflectionUtils.getMethod(instance, "missingMethod", 0);
        assertNull(result);
    }

    @Test
    void getMethod_cacheIsolationByArgumentCount() {
        OverloadClass instance = new OverloadClass();
        Method zeroArg = ReflectionUtils.getMethod(instance, "process", 0);
        assertNotNull(zeroArg);
        assertEquals(0, zeroArg.getParameterCount());
        Method oneArg = ReflectionUtils.getMethod(instance, "process", 1);
        assertNotNull(oneArg);
        assertEquals(1, oneArg.getParameterCount());
        // Ensure the two cached entries are distinct.
        assertNotSame(zeroArg, oneArg);
    }

    @Test
    void getMethod_cacheKeyCollisionWithDifferentArgCounts() {
        OverloadClass instance = new OverloadClass();
        // Populate cache for argCount=0
        Method zero = ReflectionUtils.getMethod(instance, "process", 0);
        assertNotNull(zero);
        // Now request argCount=2 – should not return the 0‑arg method.
        Method two = ReflectionUtils.getMethod(instance, "process", 2);
        assertNotNull(two);
        assertEquals(2, two.getParameterCount());
        assertNotSame(zero, two);
    }

    @Test
    void getMethod_cacheContainsUnrelatedKey_ignoresIt() {
        SampleClass instance = new SampleClass();
        // Unrelated cache entry (different class)
        Map<Object, Method> cache = new HashMap<>();
        Class<?> otherClass = OverloadClass.class;
        Object unrelatedKey = createMethodCacheKey(otherClass, "process", new Class<?>[0]);
        cache.put(unrelatedKey, null);
        ReflectionUtils.setMethodCache(cache);
        // The lookup for SampleClass.noArgMethod must still succeed and be cached.
        Method m = ReflectionUtils.getMethod(instance, "noArgMethod", 0);
        assertNotNull(m);
        assertEquals("noArgMethod", m.getName());
    }

    @Test
    void getMethod_ambiguousOverload_throwsException() {
        AmbiguousClass instance = new AmbiguousClass();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getMethod(instance, "duplicate", 1));
        String msg = ex.getMessage().toLowerCase();
        assertTrue(msg.contains("ambiguous") || msg.contains("multiple matching"));
    }

    @Test
    void getMethod_accessibilityException_propagates() {
        PrivateMethodClass instance = new PrivateMethodClass();
        // Mock ClassUtilities.trySetAccessible to throw a SecurityException.
        try (MockedStatic<ClassUtilities> mocked = Mockito.mockStatic(ClassUtilities.class)) {
            mocked.when(() -> ClassUtilities.trySetAccessible(any(Method.class))).thenThrow(new SecurityException("access denied"));
            SecurityException ex = assertThrows(SecurityException.class, () -> ReflectionUtils.getMethod(instance, "privateMethod", 0));
            assertEquals("access denied", ex.getMessage());
        }
    }
}