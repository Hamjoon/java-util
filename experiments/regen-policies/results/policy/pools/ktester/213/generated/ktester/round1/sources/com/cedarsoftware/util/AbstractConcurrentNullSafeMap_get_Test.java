package com.cedarsoftware.util;

import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_get_Test {

    private TestConcurrentNullSafeMap<String, String> map;

    private static final Object NULL_KEY = new NullSentinel("NULL_KEY");

    private static final Object NULL_VALUE = new NullSentinel("NULL_VALUE");

    /**
     * Simple concrete implementation used for most tests (String → String).
     */
    private static class TestConcurrentNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestConcurrentNullSafeMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    /**
     * Concrete implementation with {@code Number} as key type (Number → String).
     */
    private static class NumberKeyMap extends AbstractConcurrentNullSafeMap<Number, String> {

        NumberKeyMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    /**
     * Simple sentinel class used internally to represent {@code null}
     * keys and values.  It deliberately has no useful state – identity
     * comparison is sufficient.
     */
    static final class NullSentinel {

        private final String name;

        NullSentinel(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "NullSentinel[" + name + "]";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new TestConcurrentNullSafeMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the map is cleared between tests to avoid cross‑test contamination.
        map.clear();
    }

    private static Stream<Arguments> nullKeyProvider() {
        return Stream.of(Arguments.of(true, "value1"), Arguments.of(false, null));
    }

    private static Stream<Arguments> nonNullKeyProvider() {
        return Stream.of(Arguments.of("existingKey", "existingValue", "existingValue"), Arguments.of("nullValueKey", null, null));
    }

    /**
     * Mask a possibly {@code null} key.
     */
    protected Object maskNullKey(Object key) {
        return key == null ? NULL_KEY : key;
    }

    /**
     * Mask a possibly {@code null} value.
     */
    protected Object maskNullValue(Object value) {
        return value == null ? NULL_VALUE : value;
    }

    /**
     * Un‑mask a stored value, turning the sentinel back into {@code null}.
     */
    @SuppressWarnings("unchecked")
    protected String unmaskNullValue(Object stored) {
        return (String) (stored == NULL_VALUE ? null : stored);
    }

    @Test
    void getReturnsValueForExistingNonNullKey() {
        // given
        map.put("key1", "value1");
        map.put("key2", "value2");
        // when
        String result = map.get("key1");
        // then
        assertEquals("value1", result, "get should return the value associated with a present non‑null key");
    }

    @Test
    void getReturnsNullWhenKeyIsAbsent() {
        // given: map is empty
        // when
        String result = map.get("missing");
        // then
        assertNull(result, "get should return null for a key that is not present in the map");
    }

    @Test
    void getHandlesNullKeyCorrectly() {
        // given
        map.put(null, "nullKeyValue");
        map.put("regular", "regularValue");
        // when
        String nullKeyResult = map.get(null);
        String regularResult = map.get("regular");
        // then
        assertEquals("nullKeyValue", nullKeyResult, "get should correctly retrieve the value associated with a null key");
        assertEquals("regularValue", regularResult, "get should still work for regular (non‑null) keys after a null key has been stored");
    }

    @Test
    void getReturnsNullWhenStoredValueIsNull() {
        // given
        map.put("keyWithNullValue", null);
        // when
        String result = map.get("keyWithNullValue");
        // then
        assertNull(result, "get should return null when the stored value for the key is null (masked internally)");
    }

    @Test
    void getDoesNotModifyInternalState() {
        // given
        map.put("a", "A");
        map.put(null, "NULL");
        // when
        map.get("a");
        map.get(null);
        map.get("nonexistent");
        // then
        // The size should remain unchanged because get is a read‑only operation.
        assertEquals(2, map.size(), "get must not alter the map's size or contents");
    }

    /**
     * Null‑key handling – present vs. absent entry.
     */
    @ParameterizedTest(name = "{index}: nullKeyPresent={0}, expected={1}")
    @MethodSource("nullKeyProvider")
    void getNullKeyHandling(boolean nullKeyPresent, String expected) {
        if (nullKeyPresent) {
            map.put(null, "value1");
        }
        String result = map.get(null);
        assertEquals(expected, result, "When null key is " + (nullKeyPresent ? "present" : "absent") + " get(null) should return " + expected);
    }

    /**
     * Non‑null key handling – normal value vs. stored null value.
     */
    @ParameterizedTest(name = "{index}: key={0}, storedValue={1}, expected={2}")
    @MethodSource("nonNullKeyProvider")
    void getNonNullKeyHandling(String key, String storedValue, String expected) {
        map.put(key, storedValue);
        String result = map.get(key);
        assertEquals(expected, result, "get should return the correct value for key='" + key + "'");
    }

    /**
     * Absent key handling – any missing key must yield null.
     */
    @Test
    void getAbsentKeyReturnsNull() {
        String result = map.get("missingKey");
        assertNull(result, "get should return null for a missing key");
    }

    /**
     * Key type mismatch – map expects String keys, Integer supplied.
     */
    @Test
    void getWithIncompatibleKeyTypeThrowsClassCastException() {
        // The map is typed <String, String>. Supplying an Integer forces the cast ((K) key) to fail.
        assertThrows(ClassCastException.class, () -> map.get(123), "Calling get with a key of the wrong type should throw ClassCastException");
    }

    /**
     * Key subclass handling – map declared with Number keys, Integer supplied.
     */
    @Test
    void getWithKeySubclassWorksCorrectly() {
        NumberKeyMap numberMap = new NumberKeyMap();
        // Integer is a subclass of Number
        numberMap.put(5, "five");
        String result = numberMap.get(5);
        assertEquals("five", result, "get should correctly retrieve a value when the key is a subclass of the declared key type");
    }

    /**
     * Null‑key with masked sentinel missing – already covered by nullKeyProvider(false).
     */
    @Test
    void getNullKeyWhenSentinelMissingReturnsNull() {
        // No entry for null key
        String result = map.get(null);
        assertNull(result, "get(null) should return null when the masked null key is not present");
    }

    /**
     * Value type mismatch – internal map contains a value of an incompatible type.
     */
    @Test
    void getWithIncompatibleValueTypeThrowsClassCastException() throws Exception {
        // Directly manipulate the protected internalMap to insert a wrong‑type value.
        map.put("typeMismatchKey", "placeholder");
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> internal = (ConcurrentMap<Object, Object>) internalMapField.get(map);
        // Replace the stored value with an Integer (wrong type for V = String)
        internal.put(map.maskNullKey("typeMismatchKey"), 42);
        // Now get should attempt to cast Integer to String and fail.
        assertThrows(ClassCastException.class, () -> map.get("typeMismatchKey"), "Getting a key whose stored value type does not match V should throw ClassCastException");
    }

    /**
     * Internal map is null – simulate faulty subclass constructor.
     */
    @Test
    void getWhenInternalMapIsNullThrowsNullPointerException() throws Exception {
        // Create a fresh instance and then nullify its internalMap via reflection.
        TestConcurrentNullSafeMap<String, String> brokenMap = new TestConcurrentNullSafeMap<>();
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(brokenMap, null);
        assertThrows(NullPointerException.class, () -> brokenMap.get("anyKey"), "If internalMap is null, get should throw NullPointerException");
    }
}
