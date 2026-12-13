package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.lang.reflect.Modifier;
import java.lang.reflect.ReflectPermission;
import java.security.Permission;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

class ReflectionUtils_getMethod_2_Test {

    /* --------------------------------------------------------------------- */
    static class SimpleClass {

        public void noArgs() {
        }

        public String twoArgs(Object a, Object b) {
            return "ok";
        }

        private void privateMethod() {
        }
    }

    /* --------------------------------------------------------------------- */
    static class SampleClass {

        public void publicTwoArgs(Object a, Object b) {
        }

        private void privateOneArg(Object a) {
        }

        static void staticNoArgs() {
        }

        public void primitiveOneArg(int i) {
        }

        public void packagePrivateMethod() {
        }

        public void varArgsMethod(String... args) {
        }

        public void methodA() {
        }

        public void methodB() {
        }

        public void methodC() {
        }
    }

    static class SuperClass {

        public void superMethod() {
        }
    }

    static class SubClass extends SuperClass {
        // inherits superMethod()
    }

    static class OverloadSuper {

        public void overload(Object o) {
        }
    }

    static class OverloadSub extends OverloadSuper {

        public void overload(String s) {
        }
    }

    static class AmbiguousClass {

        public void overload(String s) {
        }

        public void overload(Integer i) {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset the cache to a fresh, thread‑safe map before each test.
        ReflectionUtils.setMethodCache(new ConcurrentHashMap<>());
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore default security manager (used in one test).
        System.setSecurityManager(null);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getMethod_nullInstance_throws() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getMethod(null, "any", 0));
        assertTrue(ex.getMessage().contains("Object instance cannot be null"));
    }

    @Test
    void getMethod_nullMethodName_throws() {
        SimpleClass obj = new SimpleClass();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getMethod(obj, null, 0));
        assertTrue(ex.getMessage().contains("Method name cannot be null"));
    }

    @Test
    void getMethod_negativeArgCount_throws() {
        SampleClass obj = new SampleClass();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getMethod(obj, "publicTwoArgs", -1));
        assertEquals("Argument count cannot be negative", ex.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getMethod_methodDoesNotExist_throws() {
        SimpleClass obj = new SimpleClass();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getMethod(obj, "missingMethod", 0));
        assertTrue(ex.getMessage().contains("Method 'missingMethod' with 0 parameters not found"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getMethod_existingPublicMethod_returnsMethod() {
        SampleClass obj = new SampleClass();
        Method m = ReflectionUtils.getMethod(obj, "publicTwoArgs", 2);
        assertNotNull(m);
        assertEquals("publicTwoArgs", m.getName());
        assertEquals(2, m.getParameterCount());
        assertEquals(SampleClass.class, m.getDeclaringClass());
        assertTrue(m.canAccess(obj));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getMethod_privateMethod_isMadeAccessible() {
        SampleClass obj = new SampleClass();
        Method m = ReflectionUtils.getMethod(obj, "privateOneArg", 1);
        assertNotNull(m);
        assertEquals("privateOneArg", m.getName());
        // After processing the utility should have called setAccessible(true)
        assertTrue(m.canAccess(obj), "Method should be accessible after ReflectionUtils processing");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getMethod_cachedResult_isSameInstance() {
        SimpleClass obj = new SimpleClass();
        // First call – populates the cache.
        Method first = ReflectionUtils.getMethod(obj, "noArgs", 0);
        assertNotNull(first);
        // Second call – should retrieve the cached Method.
        Method second = ReflectionUtils.getMethod(obj, "noArgs", 0);
        assertNotNull(second);
        // The two references must be identical (==) because of caching.
        assertSame(first, second, "Method instances should be identical due to caching");
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getMethod_cacheContainsNullValue_returnsNull() {
//         // Create a mock cache that pretends to contain the key but returns null.
//         @SuppressWarnings("unchecked")
//         Map<Object, Method> mockCache = (Map<Object, Method>) mock(Map.class);
//         // The key is built exactly as ReflectionUtils does.
//         SampleClass obj = new SampleClass();
//         Class<?> beanClass = obj.getClass();
//         Class<?>[] types = new Class<?>[0];
//         // Use reflection to instantiate the private MethodCacheKey class.
//         Object key;
//         try {
//             Class<?> keyClass = Class.forName("com.cedarsoftware.util.ReflectionUtils$MethodCacheKey");
//             java.lang.reflect.Constructor<?> ctor = keyClass.getDeclaredConstructor(Class.class, String.class, Class[].class);
//             ctor.setAccessible(true);
//             key = ctor.newInstance(beanClass, "publicTwoArgs", types);
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//         when(mockCache.get(key)).thenReturn(null);
//         when(mockCache.containsKey(key)).thenReturn(true);
//         ReflectionUtils.setMethodCache(mockCache);
//         Method result = ReflectionUtils.getMethod(obj, "publicTwoArgs", 0);
//         assertNull(result, "When cache contains a null value the method should be returned as null");
//         verify(mockCache).get(key);
//         verify(mockCache).containsKey(key);
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void getMethod_privateMethod_setAccessibleThrows_ignored() {
        // Install a SecurityManager that denies suppressAccessChecks.
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                if (perm instanceof ReflectPermission && "suppressAccessChecks".equals(perm.getName())) {
                    throw new SecurityException("Access denied by test SecurityManager");
                }
            }
        });
        SampleClass obj = new SampleClass();
        Method m = ReflectionUtils.getMethod(obj, "privateOneArg", 1);
        assertNotNull(m);
        assertEquals("privateOneArg", m.getName());
        // The method may still be inaccessible because setAccessible failed.
        // The contract is that the exception is ignored and the method is returned.
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getMethod_inheritedMethod_isFound() {
        SubClass obj = new SubClass();
        Method m = ReflectionUtils.getMethod(obj, "superMethod", 0);
        assertNotNull(m);
        assertEquals("superMethod", m.getName());
        assertEquals(SuperClass.class, m.getDeclaringClass());
        assertTrue(m.canAccess(obj));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getMethod_staticMethod_isFound() {
        SampleClass obj = new SampleClass();
        Method m = ReflectionUtils.getMethod(obj, "staticNoArgs", 0);
        assertNotNull(m);
        assertEquals("staticNoArgs", m.getName());
        assertTrue(Modifier.isStatic(m.getModifiers()));
        assertTrue(m.canAccess(obj));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getMethod_primitiveParameterMethod_isFound() {
        SampleClass obj = new SampleClass();
        Method m = ReflectionUtils.getMethod(obj, "primitiveOneArg", 1);
        assertNotNull(m);
        assertEquals("primitiveOneArg", m.getName());
        assertEquals(1, m.getParameterCount());
        assertEquals(int.class, m.getParameterTypes()[0]);
        assertTrue(m.canAccess(obj));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getMethod_overloadedMethod_subclassPreferred() {
        OverloadSub obj = new OverloadSub();
        Method m = ReflectionUtils.getMethod(obj, "overload", 1);
        assertNotNull(m);
        assertEquals("overload", m.getName());
        assertEquals(OverloadSub.class, m.getDeclaringClass(), "The overload defined in the subclass should be selected");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getMethod_packagePrivateMethod_isMadeAccessible() {
        SampleClass obj = new SampleClass();
        Method m = ReflectionUtils.getMethod(obj, "packagePrivateMethod", 0);
        assertNotNull(m);
        assertEquals("packagePrivateMethod", m.getName());
        // Package‑private methods are not accessible from a different package,
        // so ReflectionUtils must call setAccessible(true).
        assertTrue(m.canAccess(obj));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getMethod_varArgsMethod_isFound() {
        SampleClass obj = new SampleClass();
        Method m = ReflectionUtils.getMethod(obj, "varArgsMethod", 1);
        assertNotNull(m);
        assertEquals("varArgsMethod", m.getName());
        assertEquals(1, m.getParameterCount());
        assertTrue(m.isVarArgs());
        assertTrue(m.canAccess(obj));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getMethod_cacheEviction_LRUEviction() {
        // Create a simple LRU cache with capacity = 2.
        final int capacity = 2;
        LinkedHashMap<Object, Method> lruCache = new LinkedHashMap<Object, Method>(capacity, 0.75f, true) {

            @Override
            protected boolean removeEldestEntry(Map.Entry<Object, Method> eldest) {
                return size() > capacity;
            }
        };
        ReflectionUtils.setMethodCache(lruCache);
        SampleClass obj = new SampleClass();
        // Populate cache with two distinct lookups.
        Method mA1 = ReflectionUtils.getMethod(obj, "methodA", 0);
        Method mB1 = ReflectionUtils.getMethod(obj, "methodB", 0);
        assertSame(mA1, lruCache.values().stream().filter(m -> m.equals(mA1)).findFirst().orElse(null));
        assertSame(mB1, lruCache.values().stream().filter(m -> m.equals(mB1)).findFirst().orElse(null));
        // Access methodA again to make it most‑recently used.
        Method mA2 = ReflectionUtils.getMethod(obj, "methodA", 0);
        assertSame(mA1, mA2);
        // Add a third distinct method – this should evict the least‑recently used (methodB).
        Method mC1 = ReflectionUtils.getMethod(obj, "methodC", 0);
        assertNotNull(mC1);
        assertTrue(lruCache.containsValue(mC1));
        assertTrue(lruCache.containsValue(mA1));
        assertFalse(lruCache.containsValue(mB1), "methodB should have been evicted");
        // Request methodB again – a new Method instance must be created (not the same as the first one).
        Method mB2 = ReflectionUtils.getMethod(obj, "methodB", 0);
        assertNotNull(mB2);
        assertNotSame(mB1, mB2, "Evicted entry should be recomputed, yielding a different Method instance");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getMethod_ambiguousOverload_throwsException() {
        AmbiguousClass obj = new AmbiguousClass();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getMethod(obj, "overload", 1));
        // The exact message is implementation‑dependent; we only verify the type.
        assertTrue(ex.getMessage().toLowerCase().contains("ambiguous") || ex.getMessage().toLowerCase().contains("cannot determine"));
    }
}