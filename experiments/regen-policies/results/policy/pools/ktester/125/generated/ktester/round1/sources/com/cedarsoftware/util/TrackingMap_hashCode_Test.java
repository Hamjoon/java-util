package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

// kept to satisfy the provided template
@ExtendWith(MockitoExtension.class)
class TrackingMap_hashCode_Test {

    /**
     * A map used as the backing store for the TrackingMap under test.
     */
    private Map<String, Integer> backingMap;

    /**
     * The TrackingMap instance that will be exercised in the tests.
     */
    private TrackingMap<String, Integer> trackingMap;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh backing map for each test so that tests are independent.
        backingMap = new HashMap<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        backingMap.put("three", 3);
        // Initialise the TrackingMap with the fresh backing map.
        trackingMap = new TrackingMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help the garbage collector; not strictly required.
        backingMap = null;
        trackingMap = null;
    }

    /**
     * Provides a variety of maps to verify that {@code TrackingMap.hashCode()}
     * exactly mirrors the hash code of the wrapped map.
     *
     * <p>Scenarios:
     * <ul>
     *   <li>Empty map</li>
     *   <li>Single entry</li>
     *   <li>Multiple distinct entries</li>
     *   <li>Map containing a {@code null} key and a {@code null} value</li>
     * </ul>
     */
    private static Stream<Arguments> mapProvider() {
        // 1. Empty map
        Map<String, Integer> empty = new HashMap<>();
        // 2. Single entry
        Map<String, Integer> single = new HashMap<>();
        single.put("a", 1);
        // 3. Multiple entries
        Map<String, Integer> many = new HashMap<>();
        many.put("x", 10);
        many.put("y", 20);
        many.put("z", 30);
        // 4. Null key and null value (HashMap permits both)
        Map<String, Integer> withNulls = new HashMap<>();
        withNulls.put(null, 999);
        withNulls.put("key", null);
        return Stream.of(Arguments.of(empty, "empty map"), Arguments.of(single, "single entry map"), Arguments.of(many, "multiple entries map"), Arguments.of(withNulls, "map with null key/value"));
    }

    @Test
    void hashCodeDelegatesToBackingMap() {
        // The hashCode of TrackingMap should be exactly the hashCode of the internal map.
        int expected = backingMap.hashCode();
        int actual = trackingMap.hashCode();
        assertEquals(expected, actual, "TrackingMap.hashCode() must return the hashCode of its internal map");
    }

    @Test
    void hashCodeReflectsChangesInBackingMap() {
        // Initial hashCode
        int initialHash = trackingMap.hashCode();
        // Mutate the backing map via the TrackingMap API.
        trackingMap.put("four", 4);
        trackingMap.remove("one");
        // The hashCode should now differ because the underlying map changed.
        int afterMutationHash = trackingMap.hashCode();
        assertNotEquals(initialHash, afterMutationHash, "hashCode should change when the underlying map is modified");
        // Verify that the new hashCode matches the backing map's hashCode.
        assertEquals(backingMap.hashCode(), afterMutationHash, "After mutation, TrackingMap.hashCode() must still delegate to the backing map");
    }

    @Test
    void hashCodeConsistentAcrossDifferentTrackingMapsWithSameBackingMap() {
        // Two TrackingMap instances that share the same backing map must have identical hashCodes.
        TrackingMap<String, Integer> another = new TrackingMap<>(backingMap);
        assertEquals(trackingMap.hashCode(), another.hashCode(), "TrackingMaps sharing the same backing map should have identical hashCodes");
    }

    @Test
    void constructorRejectsNullBackingMap() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new TrackingMap<String, Integer>(null));
        assertTrue(ex.getMessage().contains("null"), "Exception message should indicate that a null map is not allowed");
    }

    @ParameterizedTest(name = "hashCode should delegate to internal map for {1}")
    @MethodSource("mapProvider")
    void hashCodeDelegatesForVariousContents(Map<String, Integer> underlyingMap, String description) {
        // Arrange – create a TrackingMap wrapping the supplied map.
        TrackingMap<String, Integer> tm = new TrackingMap<>(underlyingMap);
        // Act – obtain hash codes.
        int expected = underlyingMap.hashCode();
        int actual = tm.hashCode();
        // Assert – they must be identical.
        assertEquals(expected, actual, () -> "TrackingMap.hashCode() must equal the hashCode of the underlying map (" + description + ")");
    }

    /**
     * Verifies that after removing an entry the hash code changes.
     */
    @Test
    void hashCodeChangesAfterRemoval() {
        // Arrange – map with two entries.
        Map<String, Integer> map = new HashMap<>();
        map.put("alpha", 1);
        map.put("beta", 2);
        TrackingMap<String, Integer> tm = new TrackingMap<>(map);
        int beforeRemoval = tm.hashCode();
        // Act – remove one entry via the TrackingMap API.
        tm.remove("alpha");
        int afterRemoval = tm.hashCode();
        // Assert – hash codes differ and match the underlying map's hashCode().
        assertNotEquals(beforeRemoval, afterRemoval, "hashCode must change after an entry is removed");
        assertEquals(map.hashCode(), afterRemoval, "After removal, TrackingMap.hashCode() should still delegate to the underlying map");
    }

    /**
     * Ensures that successive calls to {@code hashCode()} on an unchanged map
     * return the same value (deterministic behaviour).
     */
    @Test
    void hashCodeIsDeterministicWhenUnchanged() {
        // Act – call hashCode twice without any intervening modification.
        int first = trackingMap.hashCode();
        int second = trackingMap.hashCode();
        // Assert – both values are identical.
        assertEquals(first, second, "Repeated hashCode() calls on an unchanged TrackingMap must return the same value");
    }

    /**
     * Simulates a corrupted {@code TrackingMap} where the internal map reference
     * is {@code null}. The method should throw a {@link NullPointerException}
     * because it attempts to delegate to a null reference.
     */
    @Test
    void hashCodeThrowsWhenInternalMapIsNull() throws Exception {
        // Use reflection to set the private field 'internalMap' to null.
        Field internalMapField = TrackingMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(trackingMap, null);
        // The call must now result in NPE.
        assertThrows(NullPointerException.class, trackingMap::hashCode, "hashCode() should throw NullPointerException when internalMap is null");
    }
}
