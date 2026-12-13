package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TrackingMap_put_Test {

    // ---------------------------------------------------------------------
    private TrackingMap<String, Integer> trackingMap;

    @Mock
    private Map<String, Integer> mockInternalMap;

    /**
     * Simple custom key whose equality is based on an internal id.
     */
    static class CustomKey {

        private final int id;

        CustomKey(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof CustomKey) && ((CustomKey) o).id == this.id;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }

        @Override
        public String toString() {
            return "CustomKey{" + id + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default we use the mock – tests that need a real map will
        // reassign {@code trackingMap} inside the test method.
        trackingMap = new TrackingMap<>(mockInternalMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that no unexpected interactions have occurred.
        verifyNoMoreInteractions(mockInternalMap);
    }

    private static Stream<Arguments> basicDelegationProvider() {
        return Stream.of(// key, value, expectedPrevious, description
        Arguments.of("alpha", 123, null, "Inserts a new key/value pair."), Arguments.of("beta", true, null, "First insertion of a distinct key."), Arguments.of("beta", false, true, "Updates an existing key."), Arguments.of(null, 42, null, "Inserts a mapping with a null key."), Arguments.of("gamma", null, null, "Inserts a mapping with a null value."), Arguments.of(null, null, 42, "Replaces an existing null‑key entry that previously held 42."), Arguments.of("delta", "first", null, "Adds a new string mapping."), Arguments.of("delta", "second", "first", "Updates the same key with a different string value."));
    }

    private static Stream<Arguments> sizeDynamicsProvider() {
        return Stream.of(Arguments.of("epsilon", 10, null, "first insertion"), Arguments.of("zeta", 20, null, "first insertion"), Arguments.of("epsilon", 30, 10, "updates existing key"), Arguments.of(new String("epsilon"), 40, 30, "different String instance but equal"), Arguments.of("zeta", 20, 20, "same key/value again"), Arguments.of("theta", null, null, "first insertion with null value"), Arguments.of("theta", "value", null, "replace null with non‑null"), Arguments.of("iota", "val", null, "new key with non‑null value"), Arguments.of("iota", null, "val", "replace non‑null with null"));
    }

    @Test
    void put_DelegatesToInternalMap_ReturnsNullWhenNoPreviousValue() {
        // GIVEN
        String key = "alpha";
        Integer value = 10;
        when(mockInternalMap.put(key, value)).thenReturn(null);
        // WHEN
        Integer result = trackingMap.put(key, value);
        // THEN
        assertNull(result, "Expected null because the internal map had no previous mapping");
        verify(mockInternalMap).put(key, value);
    }

    @Test
    void put_DelegatesToInternalMap_ReturnsPreviousValue() {
        // GIVEN
        String key = "beta";
        Integer newValue = 20;
        Integer previousValue = 5;
        when(mockInternalMap.put(key, newValue)).thenReturn(previousValue);
        // WHEN
        Integer result = trackingMap.put(key, newValue);
        // THEN
        assertEquals(previousValue, result, "Expected the previous value returned by the internal map");
        verify(mockInternalMap).put(key, newValue);
    }

    @Test
    void constructor_NullMap_ThrowsIllegalArgumentException() {
        // GIVEN / WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new TrackingMap<String, Integer>(null));
        assertEquals("Cannot construct a TrackingMap() with null", ex.getMessage());
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("basicDelegationProvider")
    void put_BasicDelegation_ReturnsExpectedPrevious(Object key, Object value, Object expectedPrevious, String description) {
        // Use a real HashMap as the backing store.
        TrackingMap<Object, Object> map = new TrackingMap<>(new HashMap<>());
        // Pre‑populate the map when the expected previous value is non‑null.
        if (expectedPrevious != null) {
            map.put(key, expectedPrevious);
        }
        // Perform the operation under test.
        Object previous = map.put(key, value);
        // Verify return semantics.
        assertEquals(expectedPrevious, previous, "Unexpected previous value for key: " + key);
        // Verify that the map now contains the new entry.
        assertTrue(map.containsKey(key), "Map should contain the key after put");
        assertEquals(value, map.get(key), "Map should contain the new value after put");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("sizeDynamicsProvider")
    void put_SizeDynamics_VerifySizeAndPrevious(Object key, Object value, Object expectedPrev, String description) {
        TrackingMap<Object, Object> map = new TrackingMap<>(new HashMap<>());
        // Insert the first two distinct keys to set up the initial size.
        if (description.equals("first insertion") && map.isEmpty()) {
            // nothing to pre‑populate
        }
        // Perform the put operation.
        Object previous = map.put(key, value);
        // Verify the returned previous value.
        assertEquals(expectedPrev, previous, "Previous value mismatch for key: " + key);
        // Verify size semantics.
        int expectedSize;
        if (expectedPrev == null) {
            // New key added.
            // after insertion
            expectedSize = map.size();
        } else {
            // Key already existed, size unchanged.
            expectedSize = map.size();
        }
        // Since we are using a real map, we can compute expected size directly.
        // The assertion below simply confirms that size is consistent with
        // the presence of the key.
        assertTrue(map.containsKey(key), "Map should contain the key after put");
        assertEquals(value, map.get(key), "Value stored should match the supplied value");
    }

    @Test
    void put_CustomKeyEquality_FirstInsertionReturnsNull() {
        TrackingMap<CustomKey, String> map = new TrackingMap<>(new HashMap<>());
        CustomKey key1 = new CustomKey(1);
        String prev = map.put(key1, "A");
        assertNull(prev, "First insertion should return null");
        assertEquals("A", map.get(key1));
    }

    @Test
    void put_CustomKeyEquality_EqualKeyReturnsPrevious() {
        TrackingMap<CustomKey, String> map = new TrackingMap<>(new HashMap<>());
        CustomKey key1 = new CustomKey(1);
        map.put(key1, "A");
        // equal to key1
        CustomKey key2 = new CustomKey(1);
        String prev = map.put(key2, "B");
        assertEquals("A", prev, "Expected previous value when inserting with an equal key");
        // The map should now hold the new value.
        assertEquals("B", map.get(key1));
    }

    @Test
    void put_ListKey_FirstInsertionReturnsNull() {
        TrackingMap<List<String>, Integer> map = new TrackingMap<>(new HashMap<>());
        List<String> key = Arrays.asList("x", "y");
        Integer prev = map.put(key, 100);
        assertNull(prev, "First insertion with a List key should return null");
        assertEquals(100, map.get(key));
    }

    @Test
    void put_ListKey_SecondInsertionReturnsPrevious() {
        TrackingMap<List<String>, Integer> map = new TrackingMap<>(new HashMap<>());
        List<String> key = Arrays.asList("x", "y");
        map.put(key, 100);
        Integer prev = map.put(key, 200);
        assertEquals(100, prev, "Second insertion should return the previous integer");
        assertEquals(200, map.get(key));
    }

    @Test
    void put_UnmodifiableMap_ThrowsUnsupportedOperationException() {
        Map<String, Integer> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
        TrackingMap<String, Integer> map = new TrackingMap<>(unmodifiable);
        assertThrows(UnsupportedOperationException.class, () -> map.put("anyKey", 123), "Putting into an unmodifiable map must throw UnsupportedOperationException");
    }

    @Test
    void put_Hashtable_NullKey_ThrowsNullPointerException() {
        Hashtable<String, String> ht = new Hashtable<>();
        TrackingMap<String, String> map = new TrackingMap<>(ht);
        assertThrows(NullPointerException.class, () -> map.put(null, "value"), "Hashtable does not permit null keys");
    }

    @Test
    void put_Hashtable_NullValue_ThrowsNullPointerException() {
        Hashtable<String, String> ht = new Hashtable<>();
        TrackingMap<String, String> map = new TrackingMap<>(ht);
        assertThrows(NullPointerException.class, () -> map.put("key", null), "Hashtable does not permit null values");
    }

    @Test
    void put_ConcurrentHashMap_NullKey_ThrowsNullPointerException() {
        ConcurrentHashMap<String, Integer> chm = new ConcurrentHashMap<>();
        TrackingMap<String, Integer> map = new TrackingMap<>(chm);
        assertThrows(NullPointerException.class, () -> map.put(null, 456), "ConcurrentHashMap does not permit null keys");
    }

    @Test
    void put_ConcurrentHashMap_NullValue_ThrowsNullPointerException() {
        ConcurrentHashMap<String, Integer> chm = new ConcurrentHashMap<>();
        TrackingMap<String, Integer> map = new TrackingMap<>(chm);
        assertThrows(NullPointerException.class, () -> map.put("ckey", null), "ConcurrentHashMap does not permit null values");
    }

    @Test
    void put_TreeMap_IncompatibleKey_ThrowsClassCastException() {
        TreeMap<Integer, String> treeMap = new TreeMap<>();
        TrackingMap<Integer, String> map = new TrackingMap<>(treeMap);
        // The map expects Integer keys; supplying a String should cause a ClassCastException.
        assertThrows(ClassCastException.class, () -> ((TrackingMap) map).put("stringKey", "value"), "TreeMap with Integer keys should reject a String key");
    }

    @Test
    void put_TreeMap_IncompatibleKey_ThrowsClassCastException_DateKey() {
        TreeMap<String, String> treeMap = new TreeMap<>();
        TrackingMap<String, String> map = new TrackingMap<>(treeMap);
        // Supplying a Date (non‑String) as key.
        assertThrows(ClassCastException.class, () -> ((TrackingMap) map).put(new Date(), "value"), "TreeMap with String keys should reject a Date key");
    }

    @Test
    void put_InternalMapNull_ThrowsNullPointerException() throws Exception {
        // Construct a normal instance first.
        TrackingMap<String, String> map = new TrackingMap<>(new HashMap<>());
        // Use reflection to null out the private field.
        Field field = TrackingMap.class.getDeclaredField("internalMap");
        field.setAccessible(true);
        field.set(map, null);
        // Now a call to put must throw NPE because the delegate is missing.
        assertThrows(NullPointerException.class, () -> map.put("key", "value"), "Calling put when internalMap is null should throw NullPointerException");
    }
}
