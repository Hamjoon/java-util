package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_put_Test {

    private TestMap map;

    /**
     * Concrete implementation used only for testing purposes.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, Object> {

        TestMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }
    }

    /**
     * Subclass that forces {@code maskNullKey} to return {@code null}.
     */
    private static class BadMaskKeyMap extends TestMap {

        BadMaskKeyMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

        @Override
        protected Object maskNullKey(String key) {
            // deliberately break the contract
            return null;
        }
    }

    /**
     * Subclass that forces {@code maskNullValue} to return {@code null}.
     */
    private static class BadMaskValueMap extends TestMap {

        BadMaskValueMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

        @Override
        protected Object maskNullValue(Object value) {
            // deliberately break the contract
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a fresh ConcurrentHashMap for each test to guarantee isolation.
        ConcurrentMap<Object, Object> internal = new ConcurrentHashMap<>();
        map = new TestMap(internal);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to aid GC and to make sure no state leaks between tests.
        map.clear();
    }

    @Test
    void putNewEntryReturnsNullAndStoresMapping() {
        Object previous = map.put("key1", "value1");
        assertNull(previous, "Putting a new key should return null");
        assertEquals("value1", map.get("key1"), "The value should be stored and retrievable");
    }

    @Test
    void putReplacesExistingValueAndReturnsPrevious() {
        map.put("key2", "oldValue");
        Object previous = map.put("key2", "newValue");
        assertEquals("oldValue", previous, "The previous value should be returned");
        assertEquals("newValue", map.get("key2"), "The new value should replace the old one");
    }

    @Test
    void putNullKeyStoresNullKeyMapping() {
        Object previous = map.put(null, "nullKeyValue");
        assertNull(previous, "Previous value for a null key should be null");
        assertEquals("nullKeyValue", map.get(null), "Value associated with null key should be retrievable");
    }

    @Test
    void putNullValueStoresNullValue() {
        Object previous = map.put("nullValueKey", null);
        assertNull(previous, "Previous value for a new key with null value should be null");
        assertNull(map.get("nullValueKey"), "The map should return null for a key mapped to null");
    }

    @Test
    void putNullKeyAndNullValue() {
        Object previous = map.put(null, null);
        assertNull(previous, "Previous value should be null when both key and value are null");
        assertNull(map.get(null), "Retrieving the null key should yield null");
    }

    @Test
    void putMultipleEntriesAndVerifySize() {
        map.put("a", "1");
        map.put("b", "2");
        map.put(null, "nullKey");
        map.put("c", null);
        assertEquals(4, map.size(), "Map size should reflect all inserted entries");
        assertEquals("1", map.get("a"));
        assertEquals("2", map.get("b"));
        assertEquals("nullKey", map.get(null));
        assertNull(map.get("c"));
    }

    @Test
    void putWithNonNullKeyAndNonNullValue() {
        // case 1 – new entry
        Object prev1 = map.put("alpha", 42);
        assertNull(prev1, "First insertion should return null");
        assertEquals(42, map.get("alpha"));
        // case 2 – another new entry with different key/value types
        Object prev2 = map.put("123", "test");
        assertNull(prev2, "Second insertion (different key type) should return null");
        assertEquals("test", map.get("123"));
    }

    @Test
    void putWithNullKey() {
        // case 1 – insert with null key
        Object prev1 = map.put(null, 99);
        assertNull(prev1, "Inserting null key for the first time should return null");
        assertEquals(99, map.get(null));
        // case 2 – replace existing null‑key entry
        // pre‑populate
        map.put(null, "world");
        Object prev2 = map.put(null, "hello");
        assertEquals("world", prev2, "Replacing a null‑key entry must return the previous value");
        assertEquals("hello", map.get(null));
    }

    @Test
    void putWithNullValue() {
        // case 1 – new entry where value is null
        Object prev1 = map.put("beta", null);
        assertNull(prev1, "First insertion with null value should return null");
        assertNull(map.get("beta"));
        // case 2 – replace a previously‑null value
        // ensure the key is present with a null value
        map.put("beta", null);
        Object prev2 = map.put("beta", 123);
        assertNull(prev2, "Replacing a null value should return null (the masked null)");
        assertEquals(123, map.get("beta"));
    }

    @Test
    void putWithNullKeyAndNullValue() {
        // case 1 – both key and value are null
        Object prev1 = map.put(null, null);
        assertNull(prev1, "First insertion of (null→null) should return null");
        assertNull(map.get(null));
        // case 2 – replace existing (null→null) entry with a non‑null value
        // ensure (null→null) is present
        map.put(null, null);
        Object prev2 = map.put(null, "new");
        assertNull(prev2, "Replacing a (null→null) entry must return null");
        assertEquals("new", map.get(null));
    }

    @Test
    void putOverwritingExistingNonNullValue() {
        // first insertion
        Object prev1 = map.put("gamma", "first");
        assertNull(prev1, "First insertion should return null");
        assertEquals("first", map.get("gamma"));
        // second insertion – overwrites previous value
        Object prev2 = map.put("gamma", "second");
        assertEquals("first", prev2, "Previous non‑null value must be returned");
        assertEquals("second", map.get("gamma"));
    }

    @Test
    void putOverwritingExistingNullValue() {
        // first insertion with null value
        Object prev1 = map.put("456", null);
        assertNull(prev1, "First insertion (null value) should return null");
        assertNull(map.get("456"));
        // second insertion – replaces null with a concrete value
        Object prev2 = map.put("456", "filled");
        assertNull(prev2, "Replacing a null value should return null (masked null)");
        assertEquals("filled", map.get("456"));
    }

    @Test
    void putOverwritingToNullValue() {
        // initial insertion
        Object prev1 = map.put("delta", "old");
        assertNull(prev1, "Initial insertion should return null");
        assertEquals("old", map.get("delta"));
        // replace with null
        Object prev2 = map.put("delta", null);
        assertEquals("old", prev2, "Previous non‑null value must be returned when overwriting with null");
        assertNull(map.get("delta"));
    }

    @Test
    void putWithNullInternalMapThrowsNPE() {
        TestMap nullMap = new TestMap(null);
        assertThrows(NullPointerException.class, () -> nullMap.put("anyKey", "anyValue"), "Calling put on a map with a null internalMap must throw NPE");
    }

    @Test
    void putWhenMaskNullKeyReturnsNullThrowsNPE() {
        ConcurrentMap<Object, Object> internal = new ConcurrentHashMap<>();
        BadMaskKeyMap badMap = new BadMaskKeyMap(internal);
        assertThrows(NullPointerException.class, () -> badMap.put(null, "value"), "If maskNullKey returns null, the delegate map receives a null key and throws NPE");
    }

    @Test
    void putWhenMaskNullValueReturnsNullThrowsNPE() {
        ConcurrentMap<Object, Object> internal = new ConcurrentHashMap<>();
        BadMaskValueMap badMap = new BadMaskValueMap(internal);
        assertThrows(NullPointerException.class, () -> badMap.put("key", null), "If maskNullValue returns null, the delegate map receives a null value and throws NPE");
    }

    @Test
    void putOnUnmodifiableInternalMapThrowsUnsupportedOperationException() {
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> mockMap = mock(ConcurrentMap.class);
        // Simulate the behaviour of an unmodifiable map – put throws UOE.
        when(mockMap.put(any(), any())).thenThrow(new UnsupportedOperationException());
        TestMap unmodifiable = new TestMap(mockMap);
        assertThrows(UnsupportedOperationException.class, () -> unmodifiable.put("immutableKey", "immutableValue"), "Putting into an unmodifiable internal map must propagate UOE");
    }
}
