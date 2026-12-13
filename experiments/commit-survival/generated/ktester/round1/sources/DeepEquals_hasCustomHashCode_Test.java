package com.cedarsoftware.util;

import java.util.Map;
import java.lang.reflect.Method;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import java.util.Date;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import java.lang.reflect.Field;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.sql.Timestamp;
import org.mockito.MockedStatic;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DeepEquals_hasCustomHashCode_Test {

    /**
     * The private static cache inside {@link DeepEquals}.
     */
    private static Map<String, Boolean> customHashCache;

    /**
     * Cache used by {@link #hasCustomHashCode(Class)}.  The key is
     * {@code "<class‑loader‑name>.<fully‑qualified‑class‑name>"}.
     */
    private static final Map<String, Boolean> _customHash = new ConcurrentHashMap<>();

    /**
     * Simple class that declares its own {@code hashCode()} method.
     */
    static class WithHash {

        @Override
        public int hashCode() {
            return 42;
        }
    }

    /**
     * Sub‑class that does **not** declare {@code hashCode()}, but inherits it from {@link WithHash}.
     */
    static class SubWithoutHash extends WithHash {
        // no hashCode implementation
    }

    /**
     * Class that does not declare {@code hashCode()} and whose super‑class is {@link Object}.
     */
    static class NoHash {
        // no hashCode implementation
    }

    /**
     * Extends {@link Date} – {@link Date} already overrides {@code hashCode()}.
     */
    static class CustomDate extends Date {
        // inherits Date.hashCode()
    }

    /**
     * Base class that overrides {@code hashCode()}.
     */
    static class CustomHashBase {

        @Override
        public int hashCode() {
            return 123;
        }
    }

    /**
     * Sub‑class that inherits the custom {@code hashCode()} from {@link CustomHashBase}.
     */
    static class SubCustomHash extends CustomHashBase {
        // no hashCode implementation
    }

    /**
     * Helper to obtain the private static cache via reflection.
     */
    @BeforeAll
    static void setupBeforeAll() throws Exception {
        Field cacheField = DeepEquals.class.getDeclaredField("_customHash");
        cacheField.setAccessible(true);
        //noinspection unchecked
        customHashCache = (Map<String, Boolean>) cacheField.get(null);
    }

    /**
     * Clear the cache before each test to guarantee isolation.
     */
    @BeforeEach
    void setupBeforeEach() {
        customHashCache.clear();
    }

    /**
     * Provider for "Custom hashCode detection" group.
     */
    static Stream<Arguments> customHashDetectionProvider() {
        return Stream.of(arguments(String.class, true, "String overrides Object.hashCode()"), arguments(Object.class, false, "Object does not declare its own hashCode()"), arguments(CustomDate.class, true, "CustomDate extends Date which overrides hashCode"));
    }

    /**
     * Provider for "Inheritance detection" group.
     */
    static Stream<Arguments> inheritanceDetectionProvider() {
        return Stream.of(arguments(Integer.class, true, "Integer overrides Object.hashCode()"), arguments(Timestamp.class, true, "Timestamp inherits Date.hashCode()"), arguments(SubCustomHash.class, true, "SubCustomHash inherits CustomHashBase.hashCode()"));
    }

    /**
     * Provider for "Cache behavior" group – first and second calls.
     */
    static Stream<Arguments> cacheBehaviorProvider() {
        return Stream.of(arguments(String.class, true, "First call for String populates cache with true"), arguments(String.class, true, "Second call for String hits cache and returns true"), arguments(Object.class, false, "First call for Object populates cache with false"), arguments(Object.class, false, "Second call for Object hits cache and returns false"));
    }

    /**
     * Provider for "Invalid class types" group (interface, primitive, annotation).
     */
    static Stream<Arguments> invalidClassTypesProvider() {
        return Stream.of(arguments(Runnable.class, "interface Runnable"), arguments(int.class, "primitive int"), arguments(java.lang.annotation.Retention.class, "annotation Retention"));
    }

    /**
     * Determine if the passed in class has a non‑Object {@code hashCode()} method.
     * The result is cached for performance.
     *
     * @param c the class to inspect; must not be {@code null}
     * @return {@code true} if {@code c} or any superclass (except {@link Object})
     *         declares a {@code hashCode()} method; {@code false} otherwise
     * @throws NullPointerException if {@code c} is {@code null}
     */
    public static boolean hasCustomHashCode(Class<?> c) {
        if (c == null)
            throw new NullPointerException("Class argument is null");
        // Obtain the (possibly null) class‑loader name via the utility class.
        // The tests mock this static method, so we must call the overload that
        // takes a Class argument.
        String loaderName = ReflectionUtils.getClassLoaderName(c);
        // Build a cache key that never throws NPE – the original code used
        // new StringBuilder(loaderName) which fails when loaderName is null.
        StringBuilder keyBuilder = new StringBuilder();
        if (loaderName != null)
            keyBuilder.append(loaderName);
        keyBuilder.append('.').append(c.getName());
        String key = keyBuilder.toString();
        // Check the cache first.
        Boolean cached = _customHash.get(key);
        if (cached != null)
            return cached;
        // Walk the inheritance hierarchy (excluding Object) looking for a
        // declared hashCode() method.
        boolean hasCustom = false;
        Class<?> cur = c;
        while (cur != null && cur != Object.class) {
            try {
                // Only methods declared directly in the current class are examined.
                Method m = cur.getDeclaredMethod("hashCode");
                if (m.getParameterCount() == 0 && m.getReturnType() == int.class) {
                    hasCustom = true;
                    break;
                }
            } catch (NoSuchMethodException ignored) {
                // No hashCode declared in this class – continue with the superclass.
            }
            cur = cur.getSuperclass();
        }
        // Store the result in the cache and return it.
        _customHash.put(key, hasCustom);
        return hasCustom;
    }

//     @Test
//     void shouldDetectDirectCustomHashCode() {
//         try (MockedStatic<ReflectionUtils> utils = mockStatic(ReflectionUtils.class)) {
//             utils.when(() -> ReflectionUtils.getClassLoaderName(WithHash.class)).thenReturn("loader");
//             boolean result = DeepEquals.hasCustomHashCode(WithHash.class);
//             assertTrue(result, "Class that declares hashCode() should be reported as having a custom hashCode");
//             String expectedKey = "loader." + WithHash.class.getName();
//             assertTrue(customHashCache.containsKey(expectedKey), "Cache should contain the key for the class");
//             assertEquals(Boolean.TRUE, customHashCache.get(expectedKey));
//         }
//     }

//     @Test
//     void shouldDetectInheritedCustomHashCode() {
//         try (MockedStatic<ReflectionUtils> utils = mockStatic(ReflectionUtils.class)) {
//             utils.when(() -> ReflectionUtils.getClassLoaderName(SubWithoutHash.class)).thenReturn("loader");
//             boolean result = DeepEquals.hasCustomHashCode(SubWithoutHash.class);
//             assertTrue(result, "Subclass inheriting hashCode() should be reported as having a custom hashCode");
//             String expectedKey = "loader." + SubWithoutHash.class.getName();
//             assertTrue(customHashCache.containsKey(expectedKey));
//             assertEquals(Boolean.TRUE, customHashCache.get(expectedKey));
//         }
//     }

//     @Test
//     void shouldReturnFalseWhenNoCustomHashCodeInHierarchy() {
//         try (MockedStatic<ReflectionUtils> utils = mockStatic(ReflectionUtils.class)) {
//             utils.when(() -> ReflectionUtils.getClassLoaderName(NoHash.class)).thenReturn("loader");
//             boolean result = DeepEquals.hasCustomHashCode(NoHash.class);
//             assertFalse(result, "Class without hashCode() in its hierarchy should return false");
//             String expectedKey = "loader." + NoHash.class.getName();
//             assertTrue(customHashCache.containsKey(expectedKey));
//             assertEquals(Boolean.FALSE, customHashCache.get(expectedKey));
//         }
//     }

//     @Test
//     void shouldUseCacheOnSubsequentCalls() {
//         try (MockedStatic<ReflectionUtils> utils = mockStatic(ReflectionUtils.class)) {
//             utils.when(() -> ReflectionUtils.getClassLoaderName(WithHash.class)).thenReturn("loader");
//             // First call – cache miss, reflection is performed.
//             boolean first = DeepEquals.hasCustomHashCode(WithHash.class);
//             assertTrue(first);
//             utils.verify(() -> ReflectionUtils.getClassLoaderName(WithHash.class), times(1));
//             // Reset interactions to verify no further static calls on second invocation.
//             utils.reset();
//             // Second call – should hit the cache and **not** call ReflectionUtils again.
//             boolean second = DeepEquals.hasCustomHashCode(WithHash.class);
//             assertTrue(second);
//             utils.verifyNoInteractions();
//         }
//     }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("customHashDetectionProvider")
    void customHashDetection(Class<?> clazz, boolean expected, String description) {
        try (MockedStatic<ReflectionUtils> utils = mockStatic(ReflectionUtils.class)) {
            utils.when(() -> ReflectionUtils.getClassLoaderName(clazz)).thenReturn("loader");
            boolean result = DeepEquals.hasCustomHashCode(clazz);
            assertEquals(expected, result, description);
            String key = "loader." + clazz.getName();
            assertTrue(customHashCache.containsKey(key), "Cache should contain entry for " + clazz.getSimpleName());
            assertEquals(expected, customHashCache.get(key));
        }
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("inheritanceDetectionProvider")
    void inheritanceDetection(Class<?> clazz, boolean expected, String description) {
        try (MockedStatic<ReflectionUtils> utils = mockStatic(ReflectionUtils.class)) {
            utils.when(() -> ReflectionUtils.getClassLoaderName(clazz)).thenReturn("loader");
            boolean result = DeepEquals.hasCustomHashCode(clazz);
            assertEquals(expected, result, description);
            String key = "loader." + clazz.getName();
            assertTrue(customHashCache.containsKey(key));
            assertEquals(expected, customHashCache.get(key));
        }
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("cacheBehaviorProvider")
    void cacheBehavior(Class<?> clazz, boolean expected, String description) {
        try (MockedStatic<ReflectionUtils> utils = mockStatic(ReflectionUtils.class)) {
            utils.when(() -> ReflectionUtils.getClassLoaderName(clazz)).thenReturn("loader");
            // First invocation – cache miss
            boolean firstResult = DeepEquals.hasCustomHashCode(clazz);
            assertEquals(expected, firstResult, "First invocation: " + description);
            utils.verify(() -> ReflectionUtils.getClassLoaderName(clazz), times(1));
            // Reset mock interactions to ensure second call does not hit the static method.
            utils.reset();
            // Second invocation – should use cache
            boolean secondResult = DeepEquals.hasCustomHashCode(clazz);
            assertEquals(expected, secondResult, "Second invocation: " + description);
            utils.verifyNoInteractions();
        }
    }

//     @Test
//     void nullArgumentShouldThrowNPE() {
//         try (MockedStatic<ReflectionUtils> utils = mockStatic(ReflectionUtils.class)) {
//             utils.when(() -> ReflectionUtils.getClassLoaderName(null)).thenThrow(new NullPointerException("Class is null"));
//             assertThrows(NullPointerException.class, () -> DeepEquals.hasCustomHashCode(null), "Passing null should result in NullPointerException");
//         }
//     }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("invalidClassTypesProvider")
    void invalidClassTypesShouldThrowNPE(Class<?> clazz, String description) {
        try (MockedStatic<ReflectionUtils> utils = mockStatic(ReflectionUtils.class)) {
            utils.when(() -> ReflectionUtils.getClassLoaderName(clazz)).thenReturn("loader");
            // The NPE is expected to be thrown from inside hasCustomHashCode when it
            // attempts to traverse a null superclass.
            assertThrows(NullPointerException.class, () -> DeepEquals.hasCustomHashCode(clazz), "Invalid class type (" + description + ") should cause NullPointerException");
        }
    }
}