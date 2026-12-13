package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class TrackingMap_toString_Test {

    private TrackingMap<String, Integer> trackingMap;

    private Map<String, Integer> backingMap;

    /**
     * Simple custom object used for the custom‑object test case.
     */
    static class CustomObject {

        private final int id;

        CustomObject(int id) {
            this.id = id;
        }

        @Override
        public String toString() {
            return "CustomObject{id=" + id + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a fresh backing map for each test to avoid cross‑test contamination
        backingMap = new HashMap<>();
        trackingMap = new TrackingMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no stray references remain
        trackingMap = null;
        backingMap = null;
    }

    @Test
    void toStringReflectsBackingMapContents() {
        // Arrange
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        // The expected string is the standard HashMap representation.
        // HashMap's toString format is "{key1=value1, key2=value2}" but the order is unspecified.
        // Therefore we compare using contains checks rather than exact equality.
        String result = trackingMap.toString();
        // Assert
        assertTrue(result.startsWith("{") && result.endsWith("}"), "Result should look like a map representation");
        assertTrue(result.contains("one=1"));
        assertTrue(result.contains("two=2"));
    }

    @Test
    void toStringUpdatesWhenBackingMapChanges() {
        // Arrange
        backingMap.put("alpha", 10);
        String first = trackingMap.toString();
        assertTrue(first.contains("alpha=10"));
        // Act – modify the underlying map after the TrackingMap has been created
        backingMap.put("beta", 20);
        String second = trackingMap.toString();
        // Assert
        assertTrue(second.contains("alpha=10"));
        assertTrue(second.contains("beta=20"));
        assertNotEquals(first, second, "String representation should reflect the updated map");
    }

    @Test
    void toStringDelegatesToWrappedMapWhenWrappedIsMocked(@Mock Map<String, Integer> mockMap) {
        // Arrange – define the mock's toString behaviour
        when(mockMap.toString()).thenReturn("MockedMapString");
        // Act
        TrackingMap<String, Integer> mockTrackingMap = new TrackingMap<>(mockMap);
        String result = mockTrackingMap.toString();
        // Assert
        assertEquals("MockedMapString", result);
        // Verify that the underlying map's toString was indeed called
        verify(mockMap, times(1)).toString();
    }

    @Test
    void toStringHandlesEmptyBackingMap() {
        // No entries have been added to backingMap
        assertEquals("{}", trackingMap.toString(), "An empty map should be represented as {}");
    }

    @Test
    void constructorRejectsNullBackingMap() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new TrackingMap<String, Integer>(null));
        assertEquals("Cannot construct a TrackingMap() with null", ex.getMessage());
    }

    @Test
    void toStringSingleEntry() {
        // {"key1"=123}
        backingMap.put("key1", 123);
        String result = trackingMap.toString();
        assertEquals("{key1=123}", result);
    }

    @Test
    void toStringMultipleEntriesPreserveInsertionOrder() {
        // Use LinkedHashMap to guarantee insertion order
        Map<String, Integer> orderedMap = new LinkedHashMap<>();
        orderedMap.put("a", 1);
        orderedMap.put("b", 2);
        orderedMap.put("c", 3);
        trackingMap = new TrackingMap<>(orderedMap);
        String result = trackingMap.toString();
        assertEquals("{a=1, b=2, c=3}", result);
    }

    @Test
    void toStringNullKeyAndNullValue() {
        backingMap.put(null, null);
        String result = trackingMap.toString();
        assertEquals("{null=null}", result);
    }

    @Test
    void toStringCustomObjectValue() {
        Map<String, CustomObject> map = new HashMap<>();
        map.put("obj", new CustomObject(10));
        TrackingMap<String, CustomObject> customTrackingMap = new TrackingMap<>(map);
        String result = customTrackingMap.toString();
        assertEquals("{obj=CustomObject{id=10}}", result);
    }

    @Test
    void toStringMixNullAndNonNullValues() {
        backingMap.put("x", null);
        backingMap.put("y", 5);
        String result = trackingMap.toString();
        // Order is unspecified for HashMap, so we check both entries are present.
        assertTrue(result.startsWith("{") && result.endsWith("}"));
        assertTrue(result.contains("x=null"));
        assertTrue(result.contains("y=5"));
    }

    @Test
    void toStringInternalMapIsNullThrowsNPE() throws Exception {
        // Use reflection to set the private internalMap field to null
        Field field = TrackingMap.class.getDeclaredField("internalMap");
        field.setAccessible(true);
        field.set(trackingMap, null);
        assertThrows(NullPointerException.class, trackingMap::toString, "Calling toString() when internalMap is null should throw NPE");
    }

    @Test
    void toStringAfterUpdatingExistingKey() {
        // Insert two entries
        trackingMap.put("a", 1);
        trackingMap.put("b", 1);
        // Update key "b"
        trackingMap.put("b", 2);
        String result = trackingMap.toString();
        // Order of insertion for HashMap is not guaranteed, so we assert both key/value pairs exist.
        assertTrue(result.startsWith("{") && result.endsWith("}"));
        assertTrue(result.contains("a=1"));
        assertTrue(result.contains("b=2"));
    }

    @Test
    void toStringWithNonStringKeyTypes() {
        Map<Integer, String> intKeyMap = new HashMap<>();
        intKeyMap.put(1, "one");
        intKeyMap.put(2, "two");
        TrackingMap<Integer, String> intKeyTrackingMap = new TrackingMap<>(intKeyMap);
        String result = intKeyTrackingMap.toString();
        // Order is unspecified; verify both entries are present.
        assertTrue(result.startsWith("{") && result.endsWith("}"));
        assertTrue(result.contains("1=one"));
        assertTrue(result.contains("2=two"));
    }

    @Test
    void toStringWithCollectionValue() {
        List<Integer> list = Arrays.asList(1, 2, 3);
        Map<String, List<Integer>> map = new HashMap<>();
        map.put("list", list);
        TrackingMap<String, List<Integer>> trackingMapWithList = new TrackingMap<>(map);
        String result = trackingMapWithList.toString();
        assertEquals("{list=[1, 2, 3]}", result);
    }

    @Test
    void toStringAfterPutAllMergingMaps() {
        // Initial map with two entries
        backingMap.put("x", 10);
        backingMap.put("y", 15);
        // Map to merge (overwrites y and adds z)
        Map<String, Integer> toMerge = new HashMap<>();
        toMerge.put("y", 20);
        toMerge.put("z", 30);
        trackingMap.putAll(toMerge);
        String result = trackingMap.toString();
        // Verify merged content
        assertTrue(result.startsWith("{") && result.endsWith("}"));
        assertTrue(result.contains("x=10"));
        assertTrue(result.contains("y=20"));
        assertTrue(result.contains("z=30"));
    }

    @Test
    void toStringAfterRemovingEntry() {
        trackingMap.put("first", 1);
        trackingMap.put("second", 2);
        trackingMap.put("third", 3);
        trackingMap.remove("second");
        String result = trackingMap.toString();
        assertTrue(result.startsWith("{") && result.endsWith("}"));
        assertTrue(result.contains("first=1"));
        assertTrue(result.contains("third=3"));
        assertFalse(result.contains("second"));
    }

    @Test
    void toStringNullKeyNonNullValue() {
        backingMap.put(null, 42);
        String result = trackingMap.toString();
        assertEquals("{null=42}", result);
    }

    @Test
    void toStringSpecialCharactersInKeysAndValues() {
        Map<String, String> specialMap = new HashMap<>();
        specialMap.put("key,with,commas", "value=equals");
        TrackingMap<String, String> specialTrackingMap = new TrackingMap<>(specialMap);
        String result = specialTrackingMap.toString();
        assertEquals("{key,with,commas=value=equals}", result);
    }

    @Test
    void toStringBooleanKeysAndValues() {
        Map<Boolean, String> boolMap = new HashMap<>();
        boolMap.put(true, "FALSE");
        boolMap.put(false, "TRUE");
        TrackingMap<Boolean, String> boolTrackingMap = new TrackingMap<>(boolMap);
        String result = boolTrackingMap.toString();
        // Order unspecified; verify both pairs are present.
        assertTrue(result.startsWith("{") && result.endsWith("}"));
        assertTrue(result.contains("true=FALSE"));
        assertTrue(result.contains("false=TRUE"));
    }

    @Test
    void toStringUnderlyingMapThrowsException(@Mock Map<String, Integer> mockMap) {
        // Configure the mock to throw when toString() is invoked
        when(mockMap.toString()).thenThrow(new IllegalStateException("boom"));
        TrackingMap<String, Integer> map = new TrackingMap<>(mockMap);
        IllegalStateException ex = assertThrows(IllegalStateException.class, map::toString);
        assertEquals("boom", ex.getMessage());
        // Verify that toString() was indeed called on the mock
        verify(mockMap, times(1)).toString();
    }
}
