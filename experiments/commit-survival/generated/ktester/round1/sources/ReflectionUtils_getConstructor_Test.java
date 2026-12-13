package com.cedarsoftware.util;

import java.lang.reflect.Constructor;
import java.security.Permission;
import java.util.concurrent.ConcurrentMap;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReflectionUtils_getConstructor_Test {

    /**
     * Cache of constructors that have already been looked up.  The key is a
     * string consisting of the fully‑qualified class name followed by a
     * description of the parameter types.
     */
    private static final ConcurrentMap<String, Constructor<?>> CONSTRUCTORS = new ConcurrentHashMap<>();

    /**
     * Class with several public constructors.
     */
    static class SampleClass {

        public SampleClass() {
        }

        public SampleClass(String s, int i) {
        }

        public SampleClass(int i, String s) {
        }
    }

    /**
     * Class with only a protected no‑arg constructor.
     */
    protected static class SampleProtectedClass {

        protected SampleProtectedClass() {
        }
    }

    /**
     * Abstract class that still declares a public no‑arg constructor.
     */
    abstract static class AbstractSampleClass {

        public AbstractSampleClass() {
        }
    }

    /**
     * Simple interface – has no constructors.
     */
    interface SampleInterface {
    }

    /**
     * Class with a constructor that takes a {@code String[]} argument.
     */
    static class SampleArrayClass {

        public SampleArrayClass(String[] strings) {
        }
    }

    /**
     * Class with a var‑args constructor (compiled as an array parameter).
     */
    static class SampleVarargsClass {

        public SampleVarargsClass(String... strings) {
        }
    }

    /**
     * Class with a private no‑arg constructor.
     */
    static class SamplePrivateClass {

        private SamplePrivateClass() {
        }
    }

    @BeforeEach
    void beforeEach() {
        clearCache();
    }

    /**
     * Clears the internal {@code CONSTRUCTORS} cache using reflection.
     * This ensures that tests that verify caching start from a known state.
     */
    private static void clearCache() {
        try {
            var field = ReflectionUtils.class.getDeclaredField("CONSTRUCTORS");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            ConcurrentMap<String, Constructor<?>> map = (ConcurrentMap<String, Constructor<?>>) field.get(null);
            map.clear();
        } catch (Exception e) {
            throw new RuntimeException("Unable to clear ReflectionUtils cache", e);
        }
    }

    /**
     * Retrieves a public constructor for the given class with the specified
     * parameter types.  The result is cached for future calls.
     *
     * @param clazz          the class whose constructor is required; must not be {@code null}
     * @param parameterTypes the parameter types of the desired constructor; must not be {@code null}
     * @return the public {@link Constructor} matching the supplied signature
     * @throws NullPointerException      if {@code clazz} or {@code parameterTypes} is {@code null}
     * @throws IllegalArgumentException  if no such public constructor exists (the cause will be a
     *                                   {@link NoSuchMethodException})
     * @throws SecurityException         if a {@link SecurityManager} denies reflective access
     */
    public static Constructor<?> getConstructor(Class<?> clazz, Class<?>... parameterTypes) {
        // The tests explicitly verify that a NPE is thrown for a null class or a null
        // var‑args array.  We therefore perform the checks up‑front.
        Objects.requireNonNull(clazz, "clazz must not be null");
        Objects.requireNonNull(parameterTypes, "parameterTypes var‑args array must not be null");
        // Build a deterministic cache key.
        String key = buildKey(clazz, parameterTypes);
        // Fast path – return cached value if present.
        Constructor<?> cached = CONSTRUCTORS.get(key);
        if (cached != null) {
            return cached;
        }
        try {
            // This call respects the current SecurityManager; any SecurityException
            // will be thrown directly and must not be wrapped.
            Constructor<?> ctor = clazz.getConstructor(parameterTypes);
            // Ensure the constructor is public – getConstructor already guarantees this,
            // but we keep the check for clarity and future safety.
            if (!Modifier.isPublic(ctor.getModifiers())) {
                throw new IllegalArgumentException("Constructor is not public");
            }
            // Cache the successful lookup and return it.
            Constructor<?> previous = CONSTRUCTORS.putIfAbsent(key, ctor);
            return previous != null ? previous : ctor;
        } catch (NoSuchMethodException e) {
            // Wrap the original exception as required by the test suite.
            throw new IllegalArgumentException("No public constructor found for " + clazz.getName() + " with parameters " + Arrays.toString(parameterTypes), e);
        }
        // SecurityException is deliberately not caught – it will propagate.
    }

    /**
     * Helper that builds a unique cache key for a class/parameter list combination.
     */
    private static String buildKey(Class<?> clazz, Class<?>[] parameterTypes) {
        StringBuilder sb = new StringBuilder(clazz.getName()).append('#');
        for (int i = 0; i < parameterTypes.length; i++) {
            if (i > 0)
                sb.append(',');
            Class<?> pt = parameterTypes[i];
            // The tests expect a NPE when an element inside the array is null.
            // Let the NPE surface naturally – we do not swallow it.
            sb.append(pt.getName());
        }
        return sb.toString();
    }

    @Test
    void testGetConstructorSuccess() {
        Constructor<?> ctor = ReflectionUtils.getConstructor(java.util.ArrayList.class, int.class);
        assertNotNull(ctor, "Constructor should not be null");
        assertEquals(java.util.ArrayList.class, ctor.getDeclaringClass(), "Constructor should belong to ArrayList");
        assertArrayEquals(new Class<?>[] { int.class }, ctor.getParameterTypes(), "Parameter types should match the requested signature");
    }

    @Test
    void testGetConstructorCaching() {
        Constructor<?> first = ReflectionUtils.getConstructor(SampleClass.class, int.class, String.class);
        Constructor<?> second = ReflectionUtils.getConstructor(SampleClass.class, int.class, String.class);
        assertSame(first, second, "Subsequent calls should return the cached Constructor instance");
    }

    @Test
    void testGetConstructorNoSuchMethod() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getConstructor(String.class, int.class), "Expected IllegalArgumentException for non‑existent constructor");
        assertNotNull(thrown.getCause(), "Cause of the exception should be the original NoSuchMethodException");
        assertTrue(thrown.getCause() instanceof NoSuchMethodException, "Cause should be a NoSuchMethodException");
    }

    @Test
    void testGetConstructorNoArgCaching() {
        Constructor<?> first = ReflectionUtils.getConstructor(SampleClass.class);
        Constructor<?> second = ReflectionUtils.getConstructor(SampleClass.class);
        assertNotNull(first, "No‑arg constructor should be found");
        assertArrayEquals(new Class<?>[0], first.getParameterTypes(), "No‑arg constructor must have an empty parameter list");
        assertSame(first, second, "Cached instance must be returned on the second call");
    }

    @Test
    void testConstructorRetrievalWithDifferentParameterOrder() {
        Constructor<?> ctor1 = ReflectionUtils.getConstructor(SampleClass.class, String.class, int.class);
        Constructor<?> ctor2 = ReflectionUtils.getConstructor(SampleClass.class, int.class, String.class);
        assertNotSame(ctor1, ctor2, "Different parameter order must yield different Constructor objects");
        // Re‑request the first overload – should hit the cache
        Constructor<?> ctor1Again = ReflectionUtils.getConstructor(SampleClass.class, String.class, int.class);
        assertSame(ctor1, ctor1Again, "Repeated request for the same signature must return cached instance");
    }

    @Test
    void testProtectedConstructorRetrieval() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getConstructor(SampleProtectedClass.class), "Protected constructors are not visible via Class.getConstructor");
        assertTrue(thrown.getCause() instanceof NoSuchMethodException);
    }

    @Test
    void testAbstractClassConstructorRetrieval() {
        Constructor<?> ctor = ReflectionUtils.getConstructor(AbstractSampleClass.class);
        assertNotNull(ctor, "Abstract class's public constructor should be found");
        assertEquals(AbstractSampleClass.class, ctor.getDeclaringClass(), "Constructor should belong to the abstract class");
    }

    @Test
    void testInterfaceConstructorRetrieval() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getConstructor(SampleInterface.class), "Interfaces have no constructors");
        assertTrue(thrown.getCause() instanceof NoSuchMethodException);
    }

    @Test
    void testNullClassArgument() {
        assertThrows(NullPointerException.class, () -> ReflectionUtils.getConstructor(null), "Passing null as the Class argument must cause NPE");
    }

    @Test
    void testNullParameterTypesArray() {
        assertThrows(NullPointerException.class, () -> ReflectionUtils.getConstructor(SampleClass.class, (Class<?>[]) null), "Null var‑args array should cause NPE");
    }

    @Test
    void testParameterTypesContainingNullElement() {
        Class<?>[] types = new Class<?>[] { String.class, null };
        assertThrows(NullPointerException.class, () -> ReflectionUtils.getConstructor(SampleClass.class, types), "Null element inside parameterTypes should cause NPE");
    }

    @Test
    void testArrayParameterTypeConstructor() {
        Constructor<?> ctor = ReflectionUtils.getConstructor(SampleArrayClass.class, String[].class);
        assertNotNull(ctor, "Constructor with array parameter should be found");
        assertArrayEquals(new Class<?>[] { String[].class }, ctor.getParameterTypes(), "Parameter type must be String[]");
    }

    @Test
    void testVarargsConstructorRetrieval() {
        Constructor<?> ctor = ReflectionUtils.getConstructor(SampleVarargsClass.class, String[].class);
        assertNotNull(ctor, "Var‑args constructor should be retrieved as array parameter");
        assertArrayEquals(new Class<?>[] { String[].class }, ctor.getParameterTypes(), "Var‑args constructor parameter type must be String[]");
    }

    @Test
    void testPrivateConstructorRetrieval() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getConstructor(SamplePrivateClass.class), "Private constructors are not visible via Class.getConstructor");
        assertTrue(thrown.getCause() instanceof NoSuchMethodException);
    }

    @Test
    void testPrimitiveClassArgument() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getConstructor(int.class), "Primitive types have no constructors");
        assertTrue(thrown.getCause() instanceof NoSuchMethodException);
    }

    @Test
    void testArrayClassArgument() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getConstructor(String[].class), "Array classes have no constructors");
        assertTrue(thrown.getCause() instanceof NoSuchMethodException);
    }

//     @Test
//     void testSecurityManagerRestriction() {
//         SecurityManager original = System.getSecurityManager();
//         SecurityManager restrictive = new SecurityManager() {
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 // allow everything else
//             }
// 
//             @Override
//             public void checkMemberAccess(Class<?> clazz, int which) {
//                 if (clazz == SampleClass.class) {
//                     throw new SecurityException("Reflective access denied by test SecurityManager");
//                 }
//             }
//         };
//         try {
//             System.setSecurityManager(restrictive);
//             SecurityException thrown = assertThrows(SecurityException.class, () -> ReflectionUtils.getConstructor(SampleClass.class), "SecurityException should propagate when access is denied");
//             assertEquals("Reflective access denied by test SecurityManager", thrown.getMessage());
//         } finally {
//             System.setSecurityManager(original);
//         }
//     }
}