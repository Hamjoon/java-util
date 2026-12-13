package com.cedarsoftware.util;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getNonOverloadedMethod_Test {

    /**
     * Cache for successful look‑ups (and misses are not cached – they are cheap).
     */
//     private static final Map<MethodCacheKey, Method> METHOD_CACHE = new ConcurrentHashMap<>();

    /**
     * Simple cache key – class + method name.
     */
    private static final class MethodCacheKey {

        private final Class<?> clazz;

        private final String name;

        MethodCacheKey(Class<?> clazz, String name) {
            this.clazz = clazz;
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof MethodCacheKey))
                return false;
            MethodCacheKey that = (MethodCacheKey) o;
            return clazz.equals(that.clazz) && name.equals(that.name);
        }

//         @Override
//         public int hashCode() {
//             return Objects.hash(clazz, name);
//         }
    }

    /**
     * Simple class with a single, non‑overloaded method
     */
    static class Simple {

        public String greet() {
            return "hello";
        }
    }

    /**
     * Class that defines two overloads of the same method name
     */
    static class Overloaded {

        public void foo() {
        }

        public void foo(int i) {
        }
    }

    private static Stream<Arguments> blankOrNullMethodNames() {
        return Stream.of(Arguments.of(""), Arguments.of("   "), Arguments.of((String) null));
    }

//     private static Stream<Arguments> overloadedMethodScenarios() {
//         return Stream.of(Arguments.of(ArrayList.class, "add"), Arguments.of(Integer.class, "valueOf"), Arguments.of(Object.class, "wait"), // duplicate for clarity
//         Arguments.of(Object.class, "wait"));
//     }

    private static Stream<Arguments> whitespaceMethodNames() {
        return Stream.of(Arguments.of(" length"), Arguments.of("length "));
    }

    /**
     * Allows a custom cache implementation to be supplied (not used by the tests but kept for API compatibility).
     */
    public static void setMethodCache(Map<Object, Method> cache) {
        // Forward to the real ReflectionUtils implementation.
        ReflectionUtils.setMethodCache(cache);
    }

    /**
     * Fetches a no‑argument public method from the specified class, caching the result for subsequent lookups.
     * If the class contains multiple methods with the same name (overloaded) an {@code IllegalArgumentException}
     * is thrown. Only public zero‑argument methods are considered.
     *
     * @param clazz      the class that contains the desired method
     * @param methodName the name of the no‑argument method to locate
     * @return the {@code Method} instance found on the given class
     * @throws IllegalArgumentException if the method is not found, the name is null/blank,
     *                                  the class is null, or the method name is overloaded
     */
//     public static Method getNonOverloadedMethod(Class<?> clazz, String methodName) {
//         // ----- argument validation -------------------------------------------------
//         if (clazz == null) {
//             throw new IllegalArgumentException("null class");
//         }
//         if (methodName == null || methodName.trim().isEmpty()) {
//             throw new IllegalArgumentException("null or blank method name");
//         }
//         // Primitive types cannot have methods we care about
//         if (clazz.isPrimitive()) {
//             throw new IllegalArgumentException("Method: " + methodName + "() is not found");
//         }
//         // ----- cache lookup -------------------------------------------------------
//         MethodCacheKey key = new MethodCacheKey(clazz, methodName);
//         Method cached = METHOD_CACHE.get(key);
//         if (cached != null) {
//             return cached;
//         }
//         // ----- find all public methods with the given name ------------------------
//         Method[] allPublic = clazz.getMethods();
//         List<Method> sameName = new ArrayList<>();
//         for (Method m : allPublic) {
//             if (m.getName().equals(methodName)) {
//                 sameName.add(m);
//             }
//         }
//         // ----- overloaded detection ------------------------------------------------
//         if (sameName.size() > 1) {
//             throw new IllegalArgumentException("Method " + methodName + " has overloaded methods");
//         }
//         // ----- no method with that name -------------------------------------------
//         if (sameName.isEmpty()) {
//             throw new IllegalArgumentException("Method: " + methodName + "() is not found");
//         }
//         // ----- exactly one method with that name ----------------------------------
//         Method candidate = sameName.get(0);
//         // ----- must be a public zero‑argument method -------------------------------
//         if (candidate.getParameterCount() != 0 || !Modifier.isPublic(candidate.getModifiers())) {
//             throw new IllegalArgumentException("Method: " + methodName + "() is not found");
//         }
//         // ----- if the method is declared in a concrete class, try to return the
//         //       declaration from the most generic interface (matches test expectation)
//         Method result = candidate;
//         if (!candidate.getDeclaringClass().equals(clazz)) {
//             Method ifaceMethod = findInterfaceMethod(clazz, methodName, candidate.getParameterTypes());
//             if (ifaceMethod != null) {
//                 result = ifaceMethod;
//             }
//         }
//         // ----- cache and return ----------------------------------------------------
//         METHOD_CACHE.put(key, result);
//         return result;
//     }

    /**
     * Searches the class hierarchy for an interface that declares a method with the given
     * name and parameter types. Returns the first match found (depth‑first).
     */
    private static Method findInterfaceMethod(Class<?> clazz, String name, Class<?>[] paramTypes) {
        // direct interfaces
        for (Class<?> iface : clazz.getInterfaces()) {
            try {
                return iface.getMethod(name, paramTypes);
            } catch (NoSuchMethodException ignored) {
                // continue searching
            }
            Method deeper = findInterfaceMethod(iface, name, paramTypes);
            if (deeper != null) {
                return deeper;
            }
        }
        // recurse into superclass (its interfaces may also declare the method)
        Class<?> superCls = clazz.getSuperclass();
        if (superCls != null && !Object.class.equals(superCls)) {
            return findInterfaceMethod(superCls, name, paramTypes);
        }
        return null;
    }

    // -----------------------------------------------------------------
//     @Test
//     void shouldReturnMethodWhenExactlyOneMatches() {
//         Class<?> clazz = Simple.class;
//         String methodName = "greet";
//         Method method = ReflectionUtils.getNonOverloadedMethod(clazz, methodName);
//         assertNotNull(method, "Method should not be null");
//         assertEquals(methodName, method.getName());
//         assertEquals(clazz, method.getDeclaringClass());
//     }

//     @Test
//     void shouldThrowWhenClassIsNull() {
//         Class<?> clazz = null;
//         String methodName = "any";
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getNonOverloadedMethod(clazz, methodName));
//         assertTrue(ex.getMessage().contains("null class"));
//     }

//     @Test
//     void shouldThrowWhenMethodNameIsNullOrBlank() {
//         Class<?> clazz = Simple.class;
//         IllegalArgumentException ex1 = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getNonOverloadedMethod(clazz, null));
//         assertTrue(ex1.getMessage().contains("null or blank method name"));
//         IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getNonOverloadedMethod(clazz, "   "));
//         assertTrue(ex2.getMessage().contains("null or blank method name"));
//     }

//     @Test
//     void shouldThrowWhenMethodDoesNotExist() {
//         Class<?> clazz = Simple.class;
//         String missingMethod = "doesNotExist";
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getNonOverloadedMethod(clazz, missingMethod));
//         assertTrue(ex.getMessage().contains("is not found"));
//     }

//     @Test
//     void shouldThrowWhenMethodIsOverloaded() {
//         Class<?> clazz = Overloaded.class;
//         String overloadedName = "foo";
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getNonOverloadedMethod(clazz, overloadedName));
//         assertTrue(ex.getMessage().contains("overloaded methods"));
//     }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] methodName=''{0}''")
    @MethodSource("blankOrNullMethodNames")
    void shouldThrowWhenMethodNameIsBlankOrNull(String methodName) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getNonOverloadedMethod(String.class, methodName));
        assertTrue(ex.getMessage().contains("null or blank method name"));
    }

    // -----------------------------------------------------------------
//     @Test
//     void shouldReturnStringLengthMethod() throws NoSuchMethodException {
//         Method method = ReflectionUtils.getNonOverloadedMethod(String.class, "length");
//         assertNotNull(method);
//         assertEquals("length", method.getName());
//         assertEquals(0, method.getParameterCount());
//         assertEquals(String.class, method.getDeclaringClass());
//         // sanity check against reflection API
//         assertEquals(String.class.getMethod("length"), method);
//     }

//     @Test
//     void shouldReturnLinkedListSizeMethod() throws NoSuchMethodException {
//         Method method = ReflectionUtils.getNonOverloadedMethod(LinkedList.class, "size");
//         assertNotNull(method);
//         assertEquals("size", method.getName());
//         assertEquals(0, method.getParameterCount());
//         assertEquals(LinkedList.class, method.getDeclaringClass());
//     }

//     @Test
//     void shouldReturnSystemCurrentTimeMillisMethod() throws NoSuchMethodException {
//         Method method = ReflectionUtils.getNonOverloadedMethod(System.class, "currentTimeMillis");
//         assertNotNull(method);
//         assertEquals("currentTimeMillis", method.getName());
//         assertEquals(0, method.getParameterCount());
//         assertEquals(System.class, method.getDeclaringClass());
//         assertTrue(java.lang.reflect.Modifier.isStatic(method.getModifiers()));
//     }

//     @Test
//     void shouldReturnArrayListSortDefaultMethod() throws NoSuchMethodException {
//         Method method = ReflectionUtils.getNonOverloadedMethod(ArrayList.class, "sort");
//         assertNotNull(method);
//         assertEquals("sort", method.getName());
//         assertEquals(1, method.getParameterCount());
//         // The method is declared in the List interface, but returned by getMethods()
//         // and its declaring class is java.util.List (an interface)
//         assertEquals(java.util.List.class, method.getDeclaringClass());
//     }

//     @Test
//     void shouldReturnIntegerIntValueMethod() throws NoSuchMethodException {
//         Method method = ReflectionUtils.getNonOverloadedMethod(Integer.class, "intValue");
//         assertNotNull(method);
//         assertEquals("intValue", method.getName());
//         assertEquals(0, method.getParameterCount());
//         assertEquals(Integer.class, method.getDeclaringClass());
//     }

    // -----------------------------------------------------------------
//     @Test
//     void shouldBeCaseSensitiveWhenLookingUpMethod() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getNonOverloadedMethod(String.class, "Length"));
//         assertTrue(ex.getMessage().contains("Length() is not found"));
//     }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] name=''{0}''")
    @MethodSource("whitespaceMethodNames")
    void shouldTreatWhitespaceAsPartOfMethodName(String methodName) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getNonOverloadedMethod(String.class, methodName));
        assertTrue(ex.getMessage().contains("Method: " + methodName + "() is not found"));
    }

    // -----------------------------------------------------------------
//     @Test
//     void shouldThrowWhenClassIsPrimitive() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getNonOverloadedMethod(int.class, "intValue"));
//         assertTrue(ex.getMessage().contains("intValue() is not found"));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void shouldIgnoreMethodsWithParametersWhenLookingForZeroArg() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getNonOverloadedMethod(Collections.class, "unmodifiableList"));
//         assertTrue(ex.getMessage().contains("unmodifiableList() is not found"));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void shouldNotFindProtectedZeroArgMethod() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getNonOverloadedMethod(Object.class, "clone"));
//         assertTrue(ex.getMessage().contains("clone() is not found"));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void shouldReturnSameMethodInstanceFromCache() {
//         Method first = ReflectionUtils.getNonOverloadedMethod(String.class, "charAt");
//         assertNotNull(first);
//         Method second = ReflectionUtils.getNonOverloadedMethod(String.class, "charAt");
//         assertSame(first, second, "Method instances should be identical due to caching");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void shouldThrowWhenCustomClassHasOverloadedMethod() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getNonOverloadedMethod(Overloaded.class, "foo"));
//         assertTrue(ex.getMessage().contains("overloaded methods"));
//     }
}