package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class TrackingMap_hashCode_Test {

    /**
     * A TrackingMap that wraps a Mockito‑mocked Map.
     */
    private TrackingMap<String, String> trackingMapWithMock;

    /**
     * The mocked internal map used for delegation verification.
     */
    @Mock
    private Map<String, String> mockInternalMap;

    /**
     * A TrackingMap that wraps a real mutable HashMap.
     */
    private TrackingMap<String, String> trackingMapWithRealMap;

    /**
     * Real backing map used in the mutable‑map test.
     */
    private Map<String, String> realBackingMap;

    /**
     * Holds the hash code that the mock map returns by default.  This value is
     * captured after the mock is created (but before any stubbing) and is used
     * in the {@code hashCodeDelegatesToInternalMap()} assertion.
     */
    private int mockHashCode;

    @BeforeEach
    void setupBeforeEach() {
        // Capture the mock's default hash code (no stubbing – this is allowed).
        mockHashCode = mockInternalMap.hashCode();
        // Initialise the mock‑based TrackingMap.
        trackingMapWithMock = new TrackingMap<>(mockInternalMap);
        // Initialise the real‑map based TrackingMap.
        realBackingMap = new HashMap<>();
        trackingMapWithRealMap = new TrackingMap<>(realBackingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid cross‑test contamination.
        trackingMapWithMock = null;
        trackingMapWithRealMap = null;
        realBackingMap = null;
    }

    /* --------------------------------------------------------------
     * Delegation tests – parameterised over a variety of map contents
     * -------------------------------------------------------------- */
    private static Stream<Arguments> delegationMapsProvider() {
        // Empty map
        Map<String, Integer> empty = new HashMap<>();
        // Populated map {"a"=1, "b"=2}
        Map<String, Integer> populated = new HashMap<>();
        populated.put("a", 1);
        populated.put("b", 2);
        // Map with null key and null value
        Map<String, Integer> nulls = new HashMap<>();
        nulls.put(null, null);
        return Stream.of(Arguments.of(empty, empty.hashCode(), "empty map"), Arguments.of(populated, populated.hashCode(), "populated map {a=1,b=2}"), Arguments.of(nulls, nulls.hashCode(), "map with null key/value"));
    }

    @Test
    void hashCodeDelegatesToInternalMap() {
        // Act
        int hash = trackingMapWithMock.hashCode();
        // Assert – the hash must match the mock's default hash code.
        assertEquals(mockHashCode, hash, "TrackingMap.hashCode() should return the wrapped map's hashCode");
        // Verify delegation occurred exactly once.
        verify(mockInternalMap, times(1)).hashCode();
    }

    @Test
    void hashCodeReflectsChangesInWrappedMap() {
        // Arrange
        realBackingMap.put("a", "1");
        int firstHash = trackingMapWithRealMap.hashCode();
        // Act – mutate the backing map
        realBackingMap.put("b", "2");
        int secondHash = trackingMapWithRealMap.hashCode();
        // Assert
        assertNotEquals(firstHash, secondHash, "hashCode should change when the underlying map changes");
    }

    @Test
    void hashCodeIsConsistentWhenMapUnchanged() {
        // Arrange
        realBackingMap.put("key", "value");
        int first = trackingMapWithRealMap.hashCode();
        int second = trackingMapWithRealMap.hashCode();
        // Assert
        assertEquals(first, second, "hashCode should be stable across multiple calls if the map is not modified");
    }

    @ParameterizedTest(name = "hashCode delegation – {2}")
    @MethodSource("delegationMapsProvider")
    void hashCodeDelegatesCorrectlyToVariousInternalMaps(Map<String, Integer> internal, int expectedHash, String description) {
        // Use the public constructor that accepts a map.
        TrackingMap<String, Integer> tm = new TrackingMap<>(internal);
        assertEquals(expectedHash, tm.hashCode(), "TrackingMap.hashCode() should delegate to internal map for " + description);
    }

    @Test
    void hashCodeReflectsAdditionAfterConstruction() {
        // Create a TrackingMap with an initially empty map.
        Map<String, Integer> backing = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(backing);
        // Verify initial hash matches empty map.
        assertEquals(backing.hashCode(), tm.hashCode(), "Initial hash should match empty backing map");
        // Add a new entry via the TrackingMap API.
        tm.put("newKey", 99);
        // The hash should now equal the backing map’s updated hash.
        assertEquals(backing.hashCode(), tm.hashCode(), "hashCode after mutation should reflect the backing map's new hash");
    }

    @Test
    void hashCodeAfterClearMatchesEmptyMap() {
        // Populate the map first.
        realBackingMap.put("x", "1");
        realBackingMap.put("y", "2");
        // clear via TrackingMap API
        trackingMapWithRealMap.clear();
        // Both should now be empty.
        assertTrue(realBackingMap.isEmpty(), "Backing map should be empty after clear()");
        assertEquals(new HashMap<>().hashCode(), trackingMapWithRealMap.hashCode(), "hashCode after clear should equal empty map's hashCode");
    }

    @Test
    void hashCodeDelegatesToCustomMapWithFixedHash() {
        // Custom map whose hashCode() always returns 12345.
        Map<String, String> constantHashMap = new Map<String, String>() {

            @Override
            public int size() {
                return 0;
            }

            @Override
            public boolean isEmpty() {
                return true;
            }

            @Override
            public boolean containsKey(Object key) {
                return false;
            }

            @Override
            public boolean containsValue(Object value) {
                return false;
            }

            @Override
            public String get(Object key) {
                return null;
            }

            @Override
            public String put(String key, String value) {
                return null;
            }

            @Override
            public String remove(Object key) {
                return null;
            }

            @Override
            public void putAll(Map<? extends String, ? extends String> m) {
            }

            @Override
            public void clear() {
            }

            @Override
            public Set<String> keySet() {
                return Collections.emptySet();
            }

            @Override
            public Collection<String> values() {
                return Collections.emptyList();
            }

            @Override
            public Set<Entry<String, String>> entrySet() {
                return Collections.emptySet();
            }

            @Override
            public int hashCode() {
                return 12345;
            }

            @Override
            public boolean equals(Object o) {
                return this == o;
            }
        };
        TrackingMap<String, String> tm = new TrackingMap<>(constantHashMap);
        assertEquals(12345, tm.hashCode(), "TrackingMap should return the constant hash code provided by the custom map");
    }

    /* --------------------------------------------------------------
     * Equality‑based hashCode consistency tests
     * -------------------------------------------------------------- */
    @Test
    void hashCodeEqualWhenInternalMapsIdentical() {
        Map<String, Integer> map1 = new HashMap<>();
        map1.put("x", 10);
        map1.put("y", 20);
        Map<String, Integer> map2 = new HashMap<>();
        map2.put("x", 10);
        map2.put("y", 20);
        TrackingMap<String, Integer> tm1 = new TrackingMap<>(map1);
        TrackingMap<String, Integer> tm2 = new TrackingMap<>(map2);
        assertEquals(tm1.hashCode(), tm2.hashCode(), "Two TrackingMap instances with identical contents must have equal hashCodes");
    }

    @Test
    void hashCodeDiffersWhenInternalMapsDiffer() {
        Map<String, Integer> mapA = new HashMap<>();
        mapA.put("a", 1);
        Map<String, Integer> mapB = new HashMap<>();
        // same key, different value
        mapB.put("a", 2);
        TrackingMap<String, Integer> tmA = new TrackingMap<>(mapA);
        TrackingMap<String, Integer> tmB = new TrackingMap<>(mapB);
        assertNotEquals(tmA.hashCode(), tmB.hashCode(), "TrackingMap instances with differing contents should produce different hashCodes");
    }

    /* --------------------------------------------------------------
     * Exception propagation tests
     * -------------------------------------------------------------- */
    @Test
    void hashCodeThrowsNPEWhenInternalMapIsNull() throws Exception {
        // Create a normal instance then force the private field to null via reflection.
        TrackingMap<String, String> tm = new TrackingMap<>(new HashMap<>());
        Field internalField = TrackingMap.class.getDeclaredField("internalMap");
        internalField.setAccessible(true);
        internalField.set(tm, null);
        assertThrows(NullPointerException.class, tm::hashCode, "Calling hashCode when internalMap is null should throw NullPointerException");
    }

    @Test
    void hashCodePropagatesIllegalStateExceptionFromWrappedMap() {
        // Map whose hashCode throws IllegalStateException.
        Map<String, String> throwingMap = new AbstractMap<String, String>() {

            @Override
            public Set<Entry<String, String>> entrySet() {
                return Collections.emptySet();
            }

            @Override
            public int hashCode() {
                throw new IllegalStateException("boom");
            }
        };
        TrackingMap<String, String> tm = new TrackingMap<>(throwingMap);
        IllegalStateException ex = assertThrows(IllegalStateException.class, tm::hashCode, "hashCode should propagate IllegalStateException from the wrapped map");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void hashCodePropagatesUnsupportedOperationExceptionFromWrappedMap() {
        // Map whose hashCode throws UnsupportedOperationException.
        Map<String, String> unsupportedMap = new AbstractMap<String, String>() {

            @Override
            public Set<Entry<String, String>> entrySet() {
                return Collections.emptySet();
            }

            @Override
            public int hashCode() {
                throw new UnsupportedOperationException("not supported");
            }
        };
        TrackingMap<String, String> tm = new TrackingMap<>(unsupportedMap);
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, tm::hashCode, "hashCode should propagate UnsupportedOperationException from the wrapped map");
        assertEquals("not supported", ex.getMessage());
    }
}
