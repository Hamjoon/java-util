package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TrackingMap_size_Test {

    /**
     * Mocked underlying map used for most tests.
     */
    private Map<String, Integer> mockMap;

    /**
     * TrackingMap instance under test.
     */
    private TrackingMap<String, Integer> trackingMap;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for each test to avoid cross‑test interference.
        mockMap = mock(Map.class);
        trackingMap = new TrackingMap<>(mockMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to clear any recorded interactions.
        clearInvocations(mockMap);
    }

    private static Stream<Arguments> nullKeyValueProvider() {
        return Stream.of(Arguments.of(null, "value1", 1), Arguments.of("key1", null, 1), Arguments.of(null, null, 1));
    }

    @Test
    void size_returnsUnderlyingMapSize_fromMock() {
        // GIVEN
        when(mockMap.size()).thenReturn(7);
        // WHEN
        int result = trackingMap.size();
        // THEN
        assertEquals(7, result, "size() should return the size reported by the wrapped map");
        verify(mockMap, times(1)).size();
    }

    @Test
    void size_returnsZero_whenWrappedMapIsEmpty() {
        // GIVEN: use a real empty HashMap instead of a mock to verify natural behavior.
        Map<String, Integer> realMap = new HashMap<>();
        TrackingMap<String, Integer> realTrackingMap = new TrackingMap<>(realMap);
        assertTrue(realMap.isEmpty(), "Precondition: the underlying map must be empty");
        // WHEN
        int result = realTrackingMap.size();
        // THEN
        assertEquals(0, result, "size() should be 0 for an empty underlying map");
    }

    @Test
    void size_reflectsChangesMadeToUnderlyingMap() {
        // GIVEN: a real map that we mutate after constructing the TrackingMap.
        Map<String, Integer> mutableMap = new HashMap<>();
        mutableMap.put("a", 1);
        mutableMap.put("b", 2);
        TrackingMap<String, Integer> mutableTrackingMap = new TrackingMap<>(mutableMap);
        assertEquals(2, mutableTrackingMap.size());
        // WHEN: add another entry directly to the wrapped map.
        mutableMap.put("c", 3);
        // THEN: size() should see the updated size.
        assertEquals(3, mutableTrackingMap.size(), "size() must reflect the current size of the wrapped map after modifications");
    }

    @Test
    void constructor_throwsException_whenUnderlyingMapIsNull() {
        // GIVEN / WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new TrackingMap<String, Integer>(null), "Constructor should reject a null underlying map");
        assertEquals("Cannot construct a TrackingMap() with null", ex.getMessage());
    }

    @Test
    void size_afterPuttingThreeDistinctEntries() {
        // GIVEN
        Map<String, Integer> map = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(map);
        tm.put("k1", 10);
        tm.put("k2", 20);
        tm.put("k3", 30);
        // WHEN
        int size = tm.size();
        // THEN
        assertEquals(3, size, "After three distinct puts, size() must be 3");
    }

    @Test
    void size_afterRemovingOneExistingKey() {
        // GIVEN
        Map<String, Integer> map = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(map);
        tm.put("a", 1);
        tm.put("b", 2);
        tm.put("c", 3);
        assertEquals(3, tm.size());
        // WHEN
        tm.remove("b");
        // THEN
        assertEquals(2, tm.size(), "Size should decrease to 2 after removing an existing key");
    }

    @Test
    void size_afterClear() {
        // GIVEN
        Map<String, Integer> map = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(map);
        tm.put("x", 100);
        tm.put("y", 200);
        assertEquals(2, tm.size());
        // WHEN
        tm.clear();
        // THEN
        assertEquals(0, tm.size(), "Size must be 0 after clear()");
    }

    @Test
    void size_whenPuttingDuplicateKeyDoesNotIncrease() {
        // GIVEN
        Map<String, Integer> map = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(map);
        tm.put("dup", 1);
        tm.put("other", 2);
        assertEquals(2, tm.size());
        // WHEN: put a duplicate key with a new value
        tm.put("dup", 99);
        // THEN
        assertEquals(2, tm.size(), "Putting a duplicate key should not change the map size");
    }

    @Test
    void size_throwsNullPointerException_whenInternalMapIsNullViaReflection() throws Exception {
        // GIVEN
        Map<String, Integer> map = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(map);
        // Use reflection to set the private field 'internalMap' to null
        Field field = TrackingMap.class.getDeclaredField("internalMap");
        field.setAccessible(true);
        field.set(tm, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, tm::size, "Calling size() when internalMap is null should throw NPE");
    }

    @ParameterizedTest(name = "{index}: put(key={0}, value={1}) → expectedSize={2}")
    @MethodSource("nullKeyValueProvider")
    void size_afterPuttingNullKeyOrValue(Object key, Object value, int expectedSize) {
        // GIVEN
        Map<Object, Object> map = new HashMap<>();
        @SuppressWarnings("unchecked")
        TrackingMap<Object, Object> tm = new TrackingMap<>(map);
        // WHEN
        tm.put(key, value);
        // THEN
        assertEquals(expectedSize, tm.size(), "Inserting " + (key == null ? "null key" : "key") + " / " + (value == null ? "null value" : "value") + " should result in size " + expectedSize);
    }

    @Test
    void size_afterRemovingNonExistingKeyDoesNotChange() {
        // GIVEN
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        TrackingMap<String, Integer> tm = new TrackingMap<>(map);
        assertEquals(2, tm.size());
        // WHEN
        // key "c" does not exist
        tm.remove("c");
        // THEN
        assertEquals(2, tm.size(), "Removing a non‑existing key must leave the size unchanged");
    }

    @Test
    void size_putAll_withEmptyMapLeavesSizeUnchanged() {
        // GIVEN
        Map<String, Integer> base = new HashMap<>();
        base.put("x", 10);
        base.put("y", 20);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);
        assertEquals(2, tm.size());
        // WHEN
        tm.putAll(Collections.emptyMap());
        // THEN
        assertEquals(2, tm.size(), "putAll with an empty map must not modify the size");
    }

    @Test
    void size_putAll_withTwoNewEntriesIncreasesSize() {
        // GIVEN
        Map<String, Integer> base = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);
        assertEquals(0, tm.size());
        Map<String, Integer> toPut = new HashMap<>();
        toPut.put("k1", 100);
        toPut.put("k2", 200);
        // WHEN
        tm.putAll(toPut);
        // THEN
        assertEquals(2, tm.size(), "putAll with two new keys should increase size to 2");
    }

    @Test
    void size_putAll_withDuplicateAndNewKey() {
        // GIVEN
        Map<String, Integer> base = new HashMap<>();
        base.put("k1", 1);
        base.put("k2", 2);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);
        assertEquals(2, tm.size());
        Map<String, Integer> toPut = new HashMap<>();
        // duplicate key – replaces value
        toPut.put("k2", 22);
        // new key
        toPut.put("k3", 33);
        // WHEN
        tm.putAll(toPut);
        // THEN
        assertEquals(3, tm.size(), "Only the new key (k3) should increase size; duplicate k2 replaces value");
    }

    @Test
    void size_afterExpungeUnusedRemainsUnchanged() {
        // GIVEN
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        TrackingMap<String, Integer> tm = new TrackingMap<>(map);
        assertEquals(3, tm.size());
        // WHEN
        // method is a no‑op for size purposes
        tm.expungeUnused();
        // THEN
        assertEquals(3, tm.size(), "expungeUnused should not affect the underlying map size");
    }

    @Test
    void size_afterInformAdditionalUsageCollectionRemainsUnchanged() {
        // GIVEN
        Map<String, Integer> map = new HashMap<>();
        map.put("x", 100);
        map.put("y", 200);
        TrackingMap<String, Integer> tm = new TrackingMap<>(map);
        assertEquals(2, tm.size());
        Collection<String> extra = Arrays.asList("z", "w");
        // WHEN
        tm.informAdditionalUsage(extra);
        // THEN
        assertEquals(2, tm.size(), "informAdditionalUsage(Collection) must not modify map size");
    }

    @Test
    void size_prePopulatedInternalMapViaReflection_reportsCorrectSize() throws Exception {
        // GIVEN: create a map with 5 entries
        Map<String, Integer> prePopulated = new HashMap<>();
        for (int i = 0; i < 5; i++) {
            prePopulated.put("k" + i, i);
        }
        // Construct TrackingMap with an *empty* map first
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        // Replace the private internalMap field via reflection
        Field field = TrackingMap.class.getDeclaredField("internalMap");
        field.setAccessible(true);
        field.set(tm, prePopulated);
        // WHEN
        int size = tm.size();
        // THEN
        assertEquals(5, size, "When internalMap is set via reflection to a map of size 5, size() must report 5");
    }

    @Test
    void size_propagatesIllegalStateExceptionFromWrappedMap() {
        // GIVEN
        Map<String, Integer> faultyMap = mock(Map.class);
        when(faultyMap.size()).thenThrow(new IllegalStateException("boom"));
        TrackingMap<String, Integer> tm = new TrackingMap<>(faultyMap);
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, tm::size, "size() should propagate IllegalStateException from the underlying map");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void size_propagatesUnsupportedOperationExceptionFromWrappedMap() {
        // GIVEN
        Map<String, Integer> unmodifiable = mock(Map.class);
        when(unmodifiable.size()).thenThrow(new UnsupportedOperationException("not supported"));
        TrackingMap<String, Integer> tm = new TrackingMap<>(unmodifiable);
        // WHEN / THEN
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, tm::size, "size() should propagate UnsupportedOperationException from the underlying map");
        assertEquals("not supported", ex.getMessage());
    }
}