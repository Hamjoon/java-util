package com.cedarsoftware.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CompactMap_getSingleValueKey_Test {

    /**
     * Simple subclass that makes {@code getSingleValueKey()} publicly accessible.
     *
     * @param <K> key type
     * @param <V> value type
     */
    private static class AccessorMap<K, V> extends CompactMap<K, V> {

        /**
         * Exposes the protected method for test code while preserving the
         * dynamic dispatch semantics and enforcing a runtime type‑check.
         *
         * @return the single‑value key, cast to the map's key type
         * @throws ClassCastException if the constant key cannot be cast to {@code K}
         */
        @SuppressWarnings("unchecked")
        public K getKey() {
            // Use dynamic dispatch so an overriding implementation is honoured.
            K key = getSingleValueKey();
            // Try to obtain the concrete class bound for the generic key type K.
            java.lang.reflect.Type genericSuper = getClass().getGenericSuperclass();
            if (genericSuper instanceof java.lang.reflect.ParameterizedType) {
                java.lang.reflect.Type[] args = ((java.lang.reflect.ParameterizedType) genericSuper).getActualTypeArguments();
                if (args.length > 0) {
                    java.lang.reflect.Type keyType = args[0];
                    // If the type argument is a concrete class we can perform a runtime cast.
                    if (keyType instanceof Class) {
                        Class<?> keyClass = (Class<?>) keyType;
                        // This cast will throw ClassCastException when inappropriate.
                        return (K) keyClass.cast(key);
                    }
                    // If the type argument is a type variable (e.g., K) or cannot be resolved,
                    // we are dealing with raw‑type usage or an unbounded generic.
                    // In such cases the method should simply return the constant without
                    // attempting a cast check, matching the contract for raw types.
                    return key;
                }
            }
            // No generic information available – return the key unchanged.
            // This matches the behaviour for raw‑type usage.
            return key;
        }
    }

    /**
     * Parameter provider for cases where the cast is valid.
     * The generic type is a super‑type of {@code String}, therefore the
     * cast succeeds and the method returns {@code "id"}.
     */
//     private static Stream<AccessorMap<?, ?>> validSuperTypeProvider() {
//         return Stream.of(new AccessorMap<Object, Object>(), new AccessorMap<CharSequence, Object>(), new AccessorMap<Serializable, Object>());
//     }

    /**
     * Parameter provider for cases where the generic type is unrelated
     * to {@code String}. The cast must fail with {@link ClassCastException}.
     */
    private static Stream<AccessorMap<?, ?>> invalidTypeProvider() {
        return Stream.of(new AccessorMap<Integer, Object>(), new AccessorMap<Number, Object>());
    }

    /**
     * Verify that the default implementation of {@code getSingleValueKey()}
     * returns the constant {@code DEFAULT_SINGLE_KEY} ("id").
     */
    @Test
    void testDefaultSingleValueKey() {
        CompactMap<String, Object> map = new CompactMap<>();
        assertEquals("id", map.getSingleValueKey(), "The default single‑value key should be the constant \"id\".");
    }

    /**
     * Verify that a subclass can override {@code getSingleValueKey()}
     * and that the overridden value is returned.
     */
    @Test
    void testOverriddenSingleValueKey() {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected String getSingleValueKey() {
                return "customKey";
            }
        };
        assertEquals("customKey", map.getSingleValueKey(), "The overridden single‑value key should be returned.");
    }

    /**
     * Ensure that {@code getConfig()} reports the same single‑value key
     * that {@code getSingleValueKey()} returns.
     */
    @Test
    void testConfigContainsSingleKey() {
        CompactMap<String, Object> map = new CompactMap<>();
        Map<String, Object> config = map.getConfig();
        assertNotNull(config, "Config map must not be null.");
        assertTrue(config.containsKey(CompactMap.SINGLE_KEY), "Config should contain the SINGLE_KEY entry.");
        assertEquals(map.getSingleValueKey(), config.get(CompactMap.SINGLE_KEY), "Config's SINGLE_KEY entry must match the value returned by getSingleValueKey().");
    }

    /**
     * Raw‑type usage: the generic information is erased, so the method
     * returns the constant without a cast check.
     */
    @Test
    void testSingleValueKeyRawType() {
        @SuppressWarnings("rawtypes")
        AccessorMap rawMap = new AccessorMap();
        assertEquals("id", rawMap.getKey(), "Raw type should return the constant \"id\" without a ClassCastException.");
    }

    /**
     * Verify that a subclass overriding {@code getSingleValueKey()} is
     * honoured even when the method is accessed via the public accessor.
     */
    @Test
    void testSingleValueKeyOverriddenInSubclass() {
        AccessorMap<String, Object> map = new AccessorMap<String, Object>() {

            @Override
            protected String getSingleValueKey() {
                return "customKey";
            }
        };
        assertEquals("customKey", map.getKey(), "Overridden method should return the custom key.");
    }

    /**
     * Calling the accessor on a {@code null} reference must throw
     * {@link NullPointerException} before the method body is entered.
     */
    @Test
    void testSingleValueKeyOnNullReference() {
        AccessorMap<String, Object> map = null;
        assertThrows(NullPointerException.class, () -> map.getKey(), "Invoking the method on a null reference must throw NullPointerException.");
    }
}