package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TrackingMap_put_Test {

    // -----------------------------------------------------------------
    private TrackingMap<String, String> trackingMap;

    @Mock
    private Map<String, String> // Mockito mock for interaction verification
    mockedBackingMap;

    // -----------------------------------------------------------------
    private static final class Key {

        private final int id;

        Key(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Key && ((Key) o).id == id;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }

        @Override
        public String toString() {
            return "Key{id=" + id + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Mockito will initialise @Mock fields before each test.
        // Create a TrackingMap that wraps the mocked map.
        trackingMap = new TrackingMap<>(mockedBackingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – helps the GC and isolates tests
        trackingMap = null;
    }

    private static Stream<Arguments> basicPutProvider() {
        return Stream.of(// Insert a new key-value pair into an empty map
        Arguments.of("alpha", "first", "null"), // Overwrite an existing key
        Arguments.of("alpha", "second", "first"), // Insert a null key with a non‑null value
        Arguments.of(null, "nullKeyValue", "null"), // Insert a non‑null key with a null value
        Arguments.of("beta", null, "null"), // Insert a null key with a null value
        Arguments.of(null, null, "null"), // Verify size after multiple distinct puts (size check done later)
        Arguments.of("gamma", "third", "null"));
    }

    @Test
    void putReturnsPreviousValueWhenKeyAlreadyExists() {
        // GIVEN – a backing map that already contains a value for "key"
        // first insertion
        when(mockedBackingMap.put("key", "first")).thenReturn(null);
        // replacement
        when(mockedBackingMap.put("key", "second")).thenReturn("first");
        // WHEN – we put the first value
        String firstResult = trackingMap.put("key", "first");
        // AND – we put a second value for the same key
        String secondResult = trackingMap.put("key", "second");
        // THEN – the first put should return null (no previous entry)
        assertNull(firstResult, "First put should return null because the key was absent");
        // AND – the second put should return the previous value ("first")
        assertEquals("first", secondResult, "Second put should return the previous value");
        // Verify that the underlying map received the correct calls
        verify(mockedBackingMap, times(2)).put(eq("key"), anyString());
    }

    @Test
    void putAddsEntryToUnderlyingMapWhenUsingRealBackingMap() {
        // GIVEN – a real HashMap as backing store
        Map<String, String> realMap = new HashMap<>();
        TrackingMap<String, String> realTrackingMap = new TrackingMap<>(realMap);
        // WHEN – we put a new entry
        String previous = realTrackingMap.put("alpha", "A");
        // AND – we put another entry
        String previous2 = realTrackingMap.put("beta", "B");
        // THEN – both puts should return null because the keys were not present before
        assertNull(previous);
        assertNull(previous2);
        // AND – the size of the tracking map should reflect the underlying map size
        assertEquals(2, realTrackingMap.size(), "Size should be 2 after two distinct puts");
        assertEquals("A", realTrackingMap.get("alpha"));
        assertEquals("B", realTrackingMap.get("beta"));
    }

    @Test
    void putOverwritesExistingValue() {
        // GIVEN – a real backing map with an existing entry
        Map<String, String> realMap = new HashMap<>();
        realMap.put("dup", "first");
        TrackingMap<String, String> realTrackingMap = new TrackingMap<>(realMap);
        // WHEN – we put a new value for the same key
        String returned = realTrackingMap.put("dup", "second");
        // THEN – the put method should return the old value
        assertEquals("first", returned, "put should return the previous value for the key");
        // AND – the map now contains the new value
        assertEquals("second", realTrackingMap.get("dup"));
        assertEquals(1, realTrackingMap.size(), "Map size should remain 1 after overwrite");
    }

    @Test
    void putAcceptsNullKeyAndNullValueWhenBackingMapAllowsIt() {
        // GIVEN – a HashMap (which permits null keys/values)
        Map<String, String> realMap = new HashMap<>();
        TrackingMap<String, String> realTrackingMap = new TrackingMap<>(realMap);
        // WHEN – we put a null key and a null value
        assertDoesNotThrow(() -> realTrackingMap.put(null, null));
        // THEN – the entry is present and retrievable
        assertTrue(realTrackingMap.containsKey(null));
        assertNull(realTrackingMap.get(null));
        assertEquals(1, realTrackingMap.size());
    }

    @Test
    void putDoesNotMarkKeyAsAccessedInKeysUsed() {
        // GIVEN – a tracking map with a mocked backing map
        when(mockedBackingMap.put("someKey", "value")).thenReturn(null);
        // WHEN – we put an entry
        trackingMap.put("someKey", "value");
        // THEN – keysUsed should remain empty because put does not count as an access
        assertTrue(trackingMap.keysUsed().isEmpty(), "Calling put should not add the key to the set of used keys");
    }

    @ParameterizedTest(name = "{index}: put({0}, {1}) → expected previous: {2}")
    @MethodSource("basicPutProvider")
    void basicPutScenarios(Object key, Object value, Object expectedPrevious) {
        // Use a real HashMap to avoid mocking complexities for null handling
        Map<Object, Object> realMap = new HashMap<>();
        TrackingMap<Object, Object> realTrackingMap = new TrackingMap<>(realMap);
        // Pre‑populate the map when the scenario expects an overwrite
        if (!Objects.isNull(expectedPrevious) && !"null".equals(expectedPrevious)) {
            // The expected previous value is non‑null, so we need an existing entry
            realTrackingMap.put(key, expectedPrevious);
        }
        // Perform the put under test
        Object result = realTrackingMap.put(key, value);
        // Verify the returned previous value matches expectation
        if ("null".equals(expectedPrevious)) {
            assertNull(result, "Expected previous value to be null");
        } else {
            assertEquals(expectedPrevious, result, "Expected previous value to match");
        }
        // Verify the map now contains the new value
        assertEquals(value, realTrackingMap.get(key), "Map should contain the new value after put");
    }

    @Test
    void sizeReflectsNumberOfDistinctKeysAfterMultiplePuts() {
        Map<String, String> realMap = new HashMap<>();
        TrackingMap<String, String> realTrackingMap = new TrackingMap<>(realMap);
        realTrackingMap.put("alpha", "first");
        realTrackingMap.put("beta", "second");
        realTrackingMap.put("gamma", "third");
        assertEquals(3, realTrackingMap.size(), "Size should reflect three distinct keys");
    }

    @Test
    void overwriteNullKeyReturnsPreviousValue() {
        Map<String, String> realMap = new HashMap<>();
        TrackingMap<String, String> realTrackingMap = new TrackingMap<>(realMap);
        realTrackingMap.put(null, "first");
        String previous = realTrackingMap.put(null, "second");
        assertEquals("first", previous, "Overwriting a null key should return the previous value");
        assertEquals("second", realTrackingMap.get(null));
    }

    @Test
    void overwriteExistingKeyWithNullValueReturnsPreviousNull() {
        Map<String, String> realMap = new HashMap<>();
        TrackingMap<String, String> realTrackingMap = new TrackingMap<>(realMap);
        realTrackingMap.put("beta", null);
        String previous = realTrackingMap.put("beta", "newValue");
        assertNull(previous, "Previous value should be null when overwriting a null entry");
        assertEquals("newValue", realTrackingMap.get("beta"));
    }

    @Test
    void overwriteWithSameValueReturnsThatValue() {
        Map<String, String> realMap = new HashMap<>();
        TrackingMap<String, String> realTrackingMap = new TrackingMap<>(realMap);
        realTrackingMap.put("delta", "same");
        String previous = realTrackingMap.put("delta", "same");
        assertEquals("same", previous, "Putting the same value should return the existing value");
        assertEquals(1, realTrackingMap.size(), "Map size should remain unchanged");
    }

    @Test
    void putHandlesCustomKeyEquality() {
        Map<Key, String> realMap = new HashMap<>();
        TrackingMap<Key, String> realTrackingMap = new TrackingMap<>(realMap);
        Key key1 = new Key(1);
        // logically equal to key1
        Key key2 = new Key(1);
        realTrackingMap.put(key1, "one");
        String previous = realTrackingMap.put(key2, "two");
        assertEquals("one", previous, "Second put should replace the first and return its value");
        assertEquals(1, realTrackingMap.size(), "Map size should stay at 1 for equal keys");
        assertEquals("two", realTrackingMap.get(key1));
    }

    // -----------------------------------------------------------------
    @Test
    void highVolumeInsertWorksCorrectly() {
        Map<String, String> realMap = new HashMap<>();
        TrackingMap<String, String> realTrackingMap = new TrackingMap<>(realMap);
        // pre‑populate 999 entries
        for (int i = 0; i < 999; i++) {
            realTrackingMap.put("key" + i, "value" + i);
        }
        assertEquals(999, realTrackingMap.size(), "Pre‑population should result in 999 entries");
        // insert the 1000th entry
        String previous = realTrackingMap.put("key999", "value999");
        assertNull(previous, "The 1000th insert should have no previous mapping");
        assertEquals(1000, realTrackingMap.size(), "Size should be 1000 after the final insert");
        assertEquals("value999", realTrackingMap.get("key999"));
    }

    // -----------------------------------------------------------------
    @Test
    void putThrowsNullPointerExceptionWhenInternalMapIsNull() throws Exception {
        Map<String, String> realMap = new HashMap<>();
        TrackingMap<String, String> tm = new TrackingMap<>(realMap);
        // Force internalMap to null via reflection
        Field f = TrackingMap.class.getDeclaredField("internalMap");
        f.setAccessible(true);
        f.set(tm, null);
        assertThrows(NullPointerException.class, () -> tm.put("anyKey", "anyValue"), "Calling put on a TrackingMap with a null internalMap should throw NPE");
    }

    @Test
    void putThrowsUnsupportedOperationExceptionOnUnmodifiableWrappedMap() {
        Map<String, String> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
        TrackingMap<String, String> tm = new TrackingMap<>(unmodifiable);
        assertThrows(UnsupportedOperationException.class, () -> tm.put("key", "value"), "Unmodifiable underlying map must cause put to throw UOE");
    }

    @Test
    void putThrowsNullPointerExceptionOnHashtableWithNullKey() {
        Hashtable<String, String> hashtable = new Hashtable<>();
        TrackingMap<String, String> tm = new TrackingMap<>(hashtable);
        assertThrows(NullPointerException.class, () -> tm.put(null, "someValue"), "Hashtable does not allow null keys");
    }

    @Test
    void putThrowsNullPointerExceptionOnHashtableWithNullValue() {
        Hashtable<String, String> hashtable = new Hashtable<>();
        TrackingMap<String, String> tm = new TrackingMap<>(hashtable);
        assertThrows(NullPointerException.class, () -> tm.put("someKey", null), "Hashtable does not allow null values");
    }

    @Test
    void putThrowsNullPointerExceptionOnConcurrentHashMapWithNullKey() {
        ConcurrentHashMap<String, String> chm = new ConcurrentHashMap<>();
        TrackingMap<String, String> tm = new TrackingMap<>(chm);
        assertThrows(NullPointerException.class, () -> tm.put(null, "val"), "ConcurrentHashMap rejects null keys");
    }

    @Test
    void putThrowsNullPointerExceptionOnConcurrentHashMapWithNullValue() {
        ConcurrentHashMap<String, String> chm = new ConcurrentHashMap<>();
        TrackingMap<String, String> tm = new TrackingMap<>(chm);
        assertThrows(NullPointerException.class, () -> tm.put("key", null), "ConcurrentHashMap rejects null values");
    }

    @Test
    void putThrowsClassCastExceptionOnTreeMapWithNonComparableKey() {
        TreeMap<Object, String> treeMap = new TreeMap<>();
        TrackingMap<Object, String> tm = new TrackingMap<>(treeMap);
        assertThrows(ClassCastException.class, () -> tm.put(new Object(), "val"), "TreeMap requires Comparable keys");
    }

    @Test
    void putThrowsClassCastExceptionOnTreeMapWithIncompatibleKeyType() {
        // Raw TreeMap to bypass compile‑time generic checks
        @SuppressWarnings("rawtypes")
        TreeMap rawTree = new TreeMap();
        @SuppressWarnings("unchecked")
        TrackingMap rawTrackingMap = new TrackingMap(rawTree);
        assertThrows(ClassCastException.class, () -> rawTrackingMap.put("stringKey", "val"), "TreeMap<Integer,?> expects Integer keys; String key causes CCE");
    }
}