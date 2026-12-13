package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getMethod_Test {

    /* -----------------------------------------------------------
     *  Helper class used as the reflection target for all tests.
     * ----------------------------------------------------------- */
    static class Sample {

        public void noArgs() {
        }

        public void withArgs(String s) {
        }

        public String concatStrings(String a, String b) {
            return a + b;
        }

        public void overloadedMethod(int i) {
        }

        public void overloadedMethod(String s) {
        }

        public void primitiveMethod(int i) {
        }

        public void varArgsMethod(String... parts) {
        }

        private void hidden() {
        }
    }

    /**
     * Simple holder for parameterised test arguments.
     */
    private static class ArgumentsHolder {

        final Class<?> c;

        final String methodName;

        final Class<?>[] types;

        // null means we expect a null return
        final String expectedMethodName;

        // not used currently but kept for future extensions
        final boolean cacheHitOnly;

        ArgumentsHolder(Class<?> c, String methodName, Class<?>[] types, String expectedMethodName, boolean cacheHitOnly) {
            this.c = c;
            this.methodName = methodName;
            this.types = types;
            this.expectedMethodName = expectedMethodName;
            this.cacheHitOnly = cacheHitOnly;
        }

        @Override
        public String toString() {
            return "c=" + (c == null ? "null" : c.getSimpleName()) + ", methodName=" + methodName + ", types=" + (types == null ? "null" : java.util.Arrays.toString(types));
        }
    }

    /**
     * Clears the internal cache before each test to avoid cross‑test contamination.
     */
    @BeforeEach
    void clearCache() throws Exception {
        // ReflectionUtils does not expose a clear method, so we access the private static field.
        var field = ReflectionUtils.class.getDeclaredField("METHOD_MAP");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentMap<String, Method> map = (ConcurrentMap<String, Method>) field.get(null);
        map.clear();
    }

    /**
     * Data for successful retrieval (including null & empty parameter arrays).
     */
    static Stream<ArgumentsHolder> successfulRetrievalProvider() {
        return Stream.of(// method not yet cached, normal overload with two parameters
        new ArgumentsHolder(Sample.class, "concatStrings", new Class<?>[] { String.class, String.class }, "concatStrings", false), // null var‑args array should be treated as no‑arg method
        new ArgumentsHolder(Sample.class, "noArgs", null, "noArgs", false), // explicit empty array – also a no‑arg method
        new ArgumentsHolder(Sample.class, "noArgs", new Class<?>[0], "noArgs", false));
    }

    /**
     * Data for cache‑hit verification.
     */
    static Stream<ArgumentsHolder> cacheHitProvider() {
        return Stream.of(new ArgumentsHolder(Sample.class, "concatStrings", new Class<?>[] { String.class, String.class }, "concatStrings", true));
    }

    /**
     * Data for cases that must return {@code null}.
     */
    static Stream<ArgumentsHolder> nullReturnProvider() {
        return Stream.of(// non‑existent method name
        new ArgumentsHolder(Sample.class, "nonExistingMethod", null, null, false), // existing name but wrong parameter types
        new ArgumentsHolder(Sample.class, "concatStrings", new Class<?>[] { Integer.class }, null, false), // null class argument
        new ArgumentsHolder(null, "anyMethod", null, null, false), // null method name
        new ArgumentsHolder(Sample.class, null, null, null, false), // wrapper type does not match primitive signature
        new ArgumentsHolder(Sample.class, "primitiveMethod", new Class<?>[] { Integer.class }, null, false), // null element inside the parameter array
        new ArgumentsHolder(Sample.class, "concatStrings", new Class<?>[] { String.class, null }, null, false));
    }

    /**
     * Data for overload selection tests.
     */
    static Stream<ArgumentsHolder> overloadSelectionProvider() {
        return Stream.of(new ArgumentsHolder(Sample.class, "overloadedMethod", new Class<?>[] { int.class }, "overloadedMethod", false), new ArgumentsHolder(Sample.class, "overloadedMethod", new Class<?>[] { String.class }, "overloadedMethod", false));
    }

    /**
     * Data for primitive‑vs‑wrapper handling.
     */
    static Stream<ArgumentsHolder> primitiveWrapperProvider() {
        return Stream.of(// exact primitive match – should succeed
        new ArgumentsHolder(Sample.class, "primitiveMethod", new Class<?>[] { int.class }, "primitiveMethod", false), // wrapper does NOT match – should fail
        new ArgumentsHolder(Sample.class, "primitiveMethod", new Class<?>[] { Integer.class }, null, false));
    }

    /**
     * Data for var‑args method handling.
     */
    static Stream<ArgumentsHolder> varArgsProvider() {
        return Stream.of(new ArgumentsHolder(Sample.class, "varArgsMethod", new Class<?>[] { String[].class }, "varArgsMethod", false));
    }

    /**
     * Recreates the cache key generation logic used inside ReflectionUtils.
     */
    private static String buildCacheKey(Class<?> c, String methodName, Class<?>[] types) {
        // The original implementation builds: <loaderName>.<className>.<methodName><paramKey>
        StringBuilder sb = new StringBuilder(ReflectionUtils.getClassLoaderName(c));
        sb.append('.').append(c.getName()).append('.').append(methodName);
        sb.append(makeParamKey(types));
        return sb.toString();
    }

    /**
     * Mirrors the private makeParamKey logic (simplified for test purposes).
     */
    private static String makeParamKey(Class<?>... parameterTypes) {
        if (parameterTypes == null || parameterTypes.length == 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        sb.append('(');
        for (Class<?> p : parameterTypes) {
            if (p == null) {
                // The real method would throw NPE; we mimic the same behaviour.
                throw new NullPointerException("Parameter type is null");
            }
            sb.append(p.getName()).append(',');
        }
        // Remove trailing comma and close parenthesis
        sb.setLength(sb.length() - 1);
        sb.append(')');
        return sb.toString();
    }

    @Test
    void getMethod_findsPublicNoArgMethod() {
        // given
        Class<?> targetClass = Sample.class;
        String methodName = "noArgs";
        // when
        Method method = ReflectionUtils.getMethod(targetClass, methodName);
        // then
        assertNotNull(method, "Method should be found");
        assertEquals(methodName, method.getName());
        assertArrayEquals(new Class<?>[0], method.getParameterTypes(), "Parameter list should be empty");
    }

    @Test
    void getMethod_findsPublicMethodWithParameters() {
        // given
        Class<?> targetClass = Sample.class;
        String methodName = "withArgs";
        Class<?>[] paramTypes = new Class<?>[] { String.class };
        // when
        Method method = ReflectionUtils.getMethod(targetClass, methodName, paramTypes);
        // then
        assertNotNull(method, "Method should be found");
        assertEquals(methodName, method.getName());
        assertArrayEquals(paramTypes, method.getParameterTypes(), "Parameter types should match the declared signature");
    }

    @Test
    void getMethod_returnsSameInstanceFromCache() {
        // given
        Class<?> targetClass = Sample.class;
        String methodName = "noArgs";
        // when
        Method firstCall = ReflectionUtils.getMethod(targetClass, methodName);
        Method secondCall = ReflectionUtils.getMethod(targetClass, methodName);
        // then
        assertNotNull(firstCall);
        assertNotNull(secondCall);
        assertSame(firstCall, secondCall, "Subsequent calls should return the cached Method instance");
    }

    @Test
    void getMethod_returnsNullWhenMethodDoesNotExist() {
        // given
        Class<?> targetClass = Sample.class;
        String nonExistentMethod = "doesNotExist";
        // when
        Method method = ReflectionUtils.getMethod(targetClass, nonExistentMethod);
        // then
        assertNull(method, "Non‑existent method should result in null");
    }

    @Test
    void getMethod_ignoresPrivateMethods() {
        // given
        Class<?> targetClass = Sample.class;
        String privateMethod = "hidden";
        // when
        Method method = ReflectionUtils.getMethod(targetClass, privateMethod);
        // then
        assertNull(method, "Private methods are not accessible via getMethod and should return null");
    }

    @ParameterizedTest(name = "[{index}] getMethod({0}, \"{1}\", {2}) – success")
    @MethodSource("successfulRetrievalProvider")
    void getMethod_successfulRetrieval(ArgumentsHolder args) {
        Method method = ReflectionUtils.getMethod(args.c, args.methodName, args.types);
        assertNotNull(method, "Method should be found");
        assertEquals(args.expectedMethodName, method.getName());
        // Verify that the method is cached
        var cache = getMethodCache();
        String key = buildCacheKey(args.c, args.methodName, args.types);
        assertTrue(cache.containsKey(key), "Method should be stored in the cache");
        assertSame(method, cache.get(key), "Cached instance must be the same as returned instance");
    }

    @ParameterizedTest(name = "[{index}] getMethod cache hit for {1}")
    @MethodSource("cacheHitProvider")
    void getMethod_cacheHit(ArgumentsHolder args) {
        // First call – populates cache
        Method first = ReflectionUtils.getMethod(args.c, args.methodName, args.types);
        assertNotNull(first, "First lookup must succeed");
        // Second call – should retrieve from cache
        Method second = ReflectionUtils.getMethod(args.c, args.methodName, args.types);
        assertSame(first, second, "Subsequent call must return the same cached Method instance");
    }

    @ParameterizedTest(name = "[{index}] getMethod returns null for invalid input")
    @MethodSource("nullReturnProvider")
    void getMethod_returnsNullWhenInvalid(ArgumentsHolder args) {
        Method method = ReflectionUtils.getMethod(args.c, args.methodName, args.types);
        assertNull(method, "Expected null for invalid lookup");
    }

    @ParameterizedTest(name = "[{index}] Overload selection – {1}")
    @MethodSource("overloadSelectionProvider")
    void getMethod_overloadSelection(ArgumentsHolder args) {
        Method method = ReflectionUtils.getMethod(args.c, args.methodName, args.types);
        assertNotNull(method, "Overloaded method should be found");
        assertEquals(args.expectedMethodName, method.getName());
        assertArrayEquals(args.types, method.getParameterTypes(), "Parameter types must match the requested overload");
    }

    @ParameterizedTest(name = "[{index}] Primitive vs wrapper handling – {1}")
    @MethodSource("primitiveWrapperProvider")
    void getMethod_primitiveWrapperHandling(ArgumentsHolder args) {
        Method method = ReflectionUtils.getMethod(args.c, args.methodName, args.types);
        if (args.expectedMethodName == null) {
            assertNull(method, "Wrapper type should not match primitive signature");
        } else {
            assertNotNull(method, "Primitive type should match");
            assertEquals(args.expectedMethodName, method.getName());
        }
    }

    @ParameterizedTest(name = "[{index}] Var‑args method handling – {1}")
    @MethodSource("varArgsProvider")
    void getMethod_varArgsHandling(ArgumentsHolder args) {
        Method method = ReflectionUtils.getMethod(args.c, args.methodName, args.types);
        assertNotNull(method, "Var‑args method should be resolved");
        assertEquals(args.expectedMethodName, method.getName());
        // Var‑args are represented as an array type in the Method signature
        assertEquals(1, method.getParameterCount());
        assertTrue(method.isVarArgs(), "Method should be marked as var‑args");
        assertEquals(String[].class, method.getParameterTypes()[0], "Var‑args parameter type must be the array class");
    }

    /**
     * Retrieves the private static METHOD_MAP via reflection.
     */
    @SuppressWarnings("unchecked")
    private static ConcurrentMap<String, Method> getMethodCache() {
        try {
            var field = ReflectionUtils.class.getDeclaredField("METHOD_MAP");
            field.setAccessible(true);
            return (ConcurrentMap<String, Method>) field.get(null);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access METHOD_MAP cache", e);
        }
    }
}
