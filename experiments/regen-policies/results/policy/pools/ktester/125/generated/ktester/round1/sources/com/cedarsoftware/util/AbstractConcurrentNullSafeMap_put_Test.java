package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_put_Test {

    private TestMap<String, String> map;

    private ConcurrentMap<Object, Object> internal;

    /**
     * Simple concrete implementation used only for testing.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestMap(ConcurrentMap<Object, Object> internal) {
            super(internal);
        }
    }

    /**
     * Subclass that deliberately passes a {@code null} internal map.
     */
    private static class NullInternalMap extends AbstractConcurrentNullSafeMap<String, String> {

        NullInternalMap() {
            super(null);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        internal = new ConcurrentHashMap<>();
        map = new TestMap<>(internal);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure a clean state for the next test.
        internal.clear();
    }

    /**
     * Provides arguments for the normal put‑operation tests.
     *
     * Each argument consists of:
     *   - key (String or null)
     *   - value (String or null)
     *   - expectedPrevious (String or null) – the value that should be returned by {@code put}
     *
     * When {@code expectedPrevious} is non‑null the map is pre‑populated with that value
     * for the given key before the actual {@code put} call.
     */
    private static Stream<Arguments> normalPutArguments() {
        return Stream.of(Arguments.of("alpha", "first", null), Arguments.of(null, "first", null), Arguments.of("beta", null, null), Arguments.of(null, null, null), Arguments.of("gamma", "initial", null), Arguments.of("gamma", "updated", "initial"), Arguments.of("delta", null, null), Arguments.of("delta", "nonNull", null), Arguments.of(null, "firstNullKey", null), Arguments.of(null, "secondNullKey", "firstNullKey"), Arguments.of("epsilon", "value1", null), Arguments.of("zeta", null, "val"), Arguments.of("theta", "v", "v"), Arguments.of(null, null, null), Arguments.of("eta", null, null));
    }

    @Test
    void putNonNullKeyAndValue_returnsNullWhenNoPrevious() {
        String prev = map.put("key1", "value1");
        assertNull(prev, "First insertion should return null");
        assertEquals("value1", map.get("key1"));
    }

    @Test
    void putNullKeyAndNonNullValue_isHandledCorrectly() {
        String prev = map.put(null, "nullKeyValue");
        assertNull(prev);
        assertEquals("nullKeyValue", map.get(null));
    }

    @Test
    void putNonNullKeyAndNullValue_isHandledCorrectly() {
        String prev = map.put("key2", null);
        assertNull(prev);
        assertNull(map.get("key2"));
    }

    @Test
    void putNullKeyAndNullValue_isHandledCorrectly() {
        String prev = map.put(null, null);
        assertNull(prev);
        assertNull(map.get(null));
    }

    @Test
    void putExistingKey_returnsPreviousValue() {
        map.put("dup", "first");
        String prev = map.put("dup", "second");
        assertEquals("first", prev, "Should return the previous value for the same key");
        assertEquals("second", map.get("dup"));
    }

    @Test
    void putExistingKeyWithPreviousNullValue_returnsNull() {
        map.put("nullPrev", null);
        String prev = map.put("nullPrev", "nowNotNull");
        assertNull(prev, "Previous value was null, should be returned as null");
        assertEquals("nowNotNull", map.get("nullPrev"));
    }

    @Test
    void internalMapContainsMaskedSentinels() {
        // Put a null key/value pair and verify that the underlying map does not store a literal null.
        map.put(null, null);
        assertTrue(internal.containsKey(AbstractConcurrentNullSafeMap.NullSentinel.NULL_KEY), "Internal map should contain the masked null key");
        assertTrue(internal.containsValue(AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE), "Internal map should contain the masked null value");
    }

    @ParameterizedTest(name = "put(key={0}, value={1}) → expectedPrev={2}")
    @MethodSource("normalPutArguments")
    void putHandlesNullsAndPreviousValues(String key, String value, String expectedPrev) {
        // Pre‑populate the map if a previous value is expected.
        if (expectedPrev != null) {
            map.put(key, expectedPrev);
        } else if (key == null && value == null && internal.containsKey(AbstractConcurrentNullSafeMap.NullSentinel.NULL_KEY)) {
            // Special case for the second insertion of null/null where the previous value is null.
            // Ensure the map already contains a null/null entry.
            map.put(null, null);
        }
        // Perform the operation under test.
        String actualPrev = map.put(key, value);
        // Verify the returned previous value.
        assertEquals(expectedPrev, actualPrev, () -> "put(" + key + ", " + value + ") should return previous value: " + expectedPrev);
        // Verify the map now contains the new mapping (unmasked).
        assertEquals(value, map.get(key), () -> "After put, map.get(" + key + ") should be the new value");
    }

    @Test
    void observableStateAfterNullValueInsertion() {
        // Insert a non‑null key with a null value.
        String prev = map.put("kappa", null);
        assertNull(prev, "First insertion should return null");
        // Verify size.
        assertEquals(1, map.size(), "Map size should be 1 after insertion");
        // Verify that get returns null (value was masked internally).
        assertNull(map.get("kappa"), "get(\"kappa\") should return null after masking");
    }

    @Test
    void observableStateAfterNullKeyInsertionWithExistingEntry() {
        // First insertion to have one entry already.
        map.put("kappa", null);
        // Insert a null key with a non‑null value.
        String prev = map.put(null, "nullKeyValue");
        assertNull(prev, "First insertion of null key should return null");
        // Verify size.
        assertEquals(2, map.size(), "Map size should be 2 after adding null key");
        // Verify that get(null) returns the stored value.
        assertEquals("nullKeyValue", map.get(null), "get(null) should return the stored value");
    }

    @Test
    void internalMapContainsMaskedKeyAndValueForRegularEntry() throws Exception {
        // Insert a regular (non‑null) key/value pair.
        map.put("lambda", "first");
        // Use reflection to invoke the protected mask methods to obtain the expected sentinel objects.
        Method maskKey = AbstractConcurrentNullSafeMap.class.getDeclaredMethod("maskNullKey", Object.class);
        Method maskValue = AbstractConcurrentNullSafeMap.class.getDeclaredMethod("maskNullValue", Object.class);
        maskKey.setAccessible(true);
        maskValue.setAccessible(true);
        Object expectedMaskedKey = maskKey.invoke(map, "lambda");
        Object expectedMaskedValue = maskValue.invoke(map, "first");
        // Verify that the underlying internal map stores the masked objects.
        assertTrue(internal.containsKey(expectedMaskedKey), "Internal map should contain the masked key for a regular entry");
        assertTrue(internal.containsValue(expectedMaskedValue), "Internal map should contain the masked value for a regular entry");
    }

    @Test
    void putWhenInternalMapIsNull_throwsNullPointerException() {
        AbstractConcurrentNullSafeMap<String, String> brokenMap = new NullInternalMap();
        assertThrows(NullPointerException.class, () -> brokenMap.put("anyKey", "anyValue"), "Calling put on a map with a null internalMap should throw NPE");
    }

    @Test
    void putWhenInternalMapIsUnmodifiable_throwsUnsupportedOperationException() {
        // Wrap a ConcurrentHashMap with an unmodifiable view.
        ConcurrentMap<Object, Object> unmodifiable = (ConcurrentMap<Object, Object>) Collections.unmodifiableMap(new ConcurrentHashMap<>());
        TestMap<String, String> unmodMap = new TestMap<>(unmodifiable);
        assertThrows(UnsupportedOperationException.class, () -> unmodMap.put("immutableKey", "immutableValue"), "Putting into an unmodifiable internal map should throw UOE");
    }

    @Test
    void putWhenStoredValueHasIncompatibleType_throwsClassCastException() throws Exception {
        // Pre‑populate the internal map with an Integer value for the masked key.
        Method maskKey = AbstractConcurrentNullSafeMap.class.getDeclaredMethod("maskNullKey", Object.class);
        maskKey.setAccessible(true);
        Object maskedKey = maskKey.invoke(map, "typeMismatch");
        // Integer, not a String
        internal.put(maskedKey, 42);
        // Now invoke put which will retrieve the Integer and attempt to cast to V (String).
        assertThrows(ClassCastException.class, () -> map.put("typeMismatch", "newString"), "Retrieving a value of the wrong type should cause ClassCastException");
    }

    @Test
    void putWhenUnderlyingMapRejectsKey_throwsIllegalArgumentException() {
        // Custom map that throws IllegalArgumentException for a specific key.
        ConcurrentMap<Object, Object> rejectingMap = new ConcurrentHashMap<Object, Object>() {

            @Override
            public Object put(Object k, Object v) {
                if (AbstractConcurrentNullSafeMap.NullSentinel.NULL_KEY.equals(k) || "badKey".equals(k)) {
                    throw new IllegalArgumentException("Key not allowed");
                }
                return super.put(k, v);
            }
        };
        TestMap<String, String> rejectingTestMap = new TestMap<>(rejectingMap);
        assertThrows(IllegalArgumentException.class, () -> rejectingTestMap.put("badKey", "someValue"), "Putting a prohibited key should propagate IllegalArgumentException");
    }
}
