package com.cedarsoftware.util;

import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class TrackingMap_getWrappedMap_Test {

    /**
     * Backing map for the {@link TrackingMap} that wraps a plain {@link HashMap}.
     */
    private Map<String, Integer> hashMap;

    /**
     * TrackingMap that wraps {@link #hashMap}.
     */
    private TrackingMap<String, Integer> trackingMap;

    /**
     * Backing map for the {@link TrackingMap} that wraps a {@link CaseInsensitiveMap}.
     */
    private CaseInsensitiveMap<String, Integer> ciMap;

    /**
     * TrackingMap that wraps {@link #ciMap}.
     */
    private TrackingMap<String, Integer> trackingMapCI;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise fresh backing maps before each test to avoid cross‑test interference.
        hashMap = new HashMap<>();
        trackingMap = new TrackingMap<>(hashMap);
        ciMap = new CaseInsensitiveMap<>();
        trackingMapCI = new TrackingMap<>(ciMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the maps so that any lingering state does not affect subsequent tests.
        if (hashMap != null) {
            hashMap.clear();
        }
        if (ciMap != null) {
            ciMap.clear();
        }
    }

    private static Stream<TrackingMap<String, Integer>> trackingMapProvider() {
        Map<String, Integer> map1 = new HashMap<>();
        map1.put("x", 1);
        TrackingMap<String, Integer> tm1 = new TrackingMap<>(map1);
        Map<String, Integer> map2 = new ConcurrentHashMap<>();
        map2.put("y", 2);
        TrackingMap<String, Integer> tm2 = new TrackingMap<>(map2);
        return Stream.of(tm1, tm2);
    }

    @Test
    void getWrappedMapReturnsOriginalHashMapInstance() {
        // The wrapped map should be the exact instance supplied to the constructor.
        assertSame(hashMap, trackingMap.getWrappedMap(), "TrackingMap should return the original HashMap supplied at construction");
    }

    @Test
    void getWrappedMapReturnsOriginalCaseInsensitiveMapInstance() {
        // The same expectation holds for a CaseInsensitiveMap backing.
        assertSame(ciMap, trackingMapCI.getWrappedMap(), "TrackingMap should return the original CaseInsensitiveMap supplied at construction");
    }

    @Test
    void modificationsThroughWrappedMapAreVisibleInTrackingMap() {
        // Populate the backing map directly.
        hashMap.put("alpha", 10);
        hashMap.put("beta", 20);
        // The TrackingMap should see those entries.
        assertEquals(10, trackingMap.get("alpha"));
        assertEquals(20, trackingMap.get("beta"));
    }

    @Test
    void modificationsThroughTrackingMapAreVisibleInWrappedMap() {
        // Add entries via the TrackingMap.
        trackingMap.put("gamma", 30);
        trackingMap.put("delta", 40);
        // The underlying HashMap should reflect the same entries.
        assertEquals(Integer.valueOf(30), hashMap.get("gamma"));
        assertEquals(Integer.valueOf(40), hashMap.get("delta"));
    }

    @Test
    void getWrappedMapNeverReturnsNull() {
        // The constructor forbids a null backing map, therefore getWrappedMap must never be null.
        assertNotNull(trackingMap.getWrappedMap(), "getWrappedMap() should never return null for a properly constructed TrackingMap");
        assertNotNull(trackingMapCI.getWrappedMap(), "getWrappedMap() should never return null for a properly constructed TrackingMap");
    }

    @Test
    void getWrappedMapReturnsEmptyMapWhenConstructedWithEmptyBackingMap() {
        // The map supplied to the constructor is empty.
        assertTrue(hashMap.isEmpty(), "Backing HashMap should be empty before test");
        // The wrapped map should also be empty and be the same instance.
        Map<String, Integer> wrapped = trackingMap.getWrappedMap();
        assertSame(hashMap, wrapped, "Wrapped map must be the original backing map");
        assertTrue(wrapped.isEmpty(), "Wrapped map should be empty");
    }

    @Test
    void getWrappedMapReturnsPrepopulatedEntries() {
        // Prepare a map with data before constructing the TrackingMap.
        Map<String, Integer> prepopulated = new HashMap<>();
        prepopulated.put("a", 1);
        prepopulated.put("b", 2);
        TrackingMap<String, Integer> tm = new TrackingMap<>(prepopulated);
        // Verify that the wrapped map contains the same entries.
        Map<String, Integer> wrapped = tm.getWrappedMap();
        assertSame(prepopulated, wrapped, "Wrapped map must be the exact instance supplied");
        assertEquals(2, wrapped.size());
        assertEquals(Integer.valueOf(1), wrapped.get("a"));
        assertEquals(Integer.valueOf(2), wrapped.get("b"));
    }

    @Test
    void returnedMapReferenceIsLiveAndMutationsAreReflectedInTrackingMap() {
        // Obtain the wrapped map and mutate it directly.
        Map<String, Integer> wrapped = trackingMap.getWrappedMap();
        wrapped.put("c", 3);
        wrapped.put("d", 4);
        // The TrackingMap should see the new entries.
        assertTrue(trackingMap.containsKey("c"));
        assertTrue(trackingMap.containsKey("d"));
        assertEquals(Integer.valueOf(3), trackingMap.get("c"));
        assertEquals(Integer.valueOf(4), trackingMap.get("d"));
    }

    @Test
    void repeatedCallsReturnSameInstance() {
        Map<String, Integer> first = trackingMap.getWrappedMap();
        Map<String, Integer> second = trackingMap.getWrappedMap();
        Map<String, Integer> third = trackingMap.getWrappedMap();
        assertSame(first, second, "Second call should return the same instance as first");
        assertSame(second, third, "Third call should return the same instance as second");
    }

    @Test
    void clearOperationIsReflectedInWrappedMap() {
        // Populate map first.
        trackingMap.put("x", 100);
        trackingMap.put("y", 200);
        assertFalse(trackingMap.isEmpty());
        // Clear via TrackingMap.
        trackingMap.clear();
        // The wrapped map must now be empty.
        Map<String, Integer> wrapped = trackingMap.getWrappedMap();
        assertTrue(wrapped.isEmpty(), "Wrapped map should be empty after clear()");
        assertEquals(0, wrapped.size(), "Wrapped map size should be 0 after clear()");
    }

    @Test
    void putAllOperationUpdatesWrappedMap() {
        Map<String, Integer> toPut = new HashMap<>();
        toPut.put("x", 10);
        toPut.put("y", 20);
        trackingMap.putAll(toPut);
        Map<String, Integer> wrapped = trackingMap.getWrappedMap();
        assertEquals(2, wrapped.size(), "Wrapped map should contain both entries after putAll");
        assertEquals(Integer.valueOf(10), wrapped.get("x"));
        assertEquals(Integer.valueOf(20), wrapped.get("y"));
    }

    @Test
    void removeOperationIsReflectedInWrappedMap() {
        trackingMap.put("key", 123);
        trackingMap.put("other", 456);
        assertTrue(trackingMap.containsKey("key"));
        trackingMap.remove("key");
        Map<String, Integer> wrapped = trackingMap.getWrappedMap();
        assertFalse(wrapped.containsKey("key"), "Wrapped map should not contain removed key");
        assertEquals(1, wrapped.size(), "Wrapped map size should decrease by one after removal");
    }

    @Test
    void customMapImplementationIsPreserved() {
        ConcurrentHashMap<String, Integer> concurrentMap = new ConcurrentHashMap<>();
        concurrentMap.put("alpha", 1);
        TrackingMap<String, Integer> tm = new TrackingMap<>(concurrentMap);
        Map<String, Integer> wrapped = tm.getWrappedMap();
        assertSame(concurrentMap, wrapped, "Wrapped map must be the exact ConcurrentHashMap instance supplied");
        assertTrue(wrapped instanceof ConcurrentHashMap, "Wrapped map should retain its concrete type");
        // Verify that mutations via TrackingMap affect the ConcurrentHashMap.
        tm.put("beta", 2);
        assertEquals(Integer.valueOf(2), concurrentMap.get("beta"));
    }

    @Test
    void unmodifiableBackingMapIsReturnedUnchangedAndRemainsUnmodifiable() {
        Map<String, Integer> mutable = new HashMap<>();
        mutable.put("a", 1);
        Map<String, Integer> unmodifiable = Collections.unmodifiableMap(mutable);
        TrackingMap<String, Integer> tm = new TrackingMap<>(unmodifiable);
        Map<String, Integer> wrapped = tm.getWrappedMap();
        assertSame(unmodifiable, wrapped, "Wrapped map must be the same unmodifiable map supplied");
        assertThrows(UnsupportedOperationException.class, () -> wrapped.put("b", 2), "Attempting to modify the unmodifiable map should throw UnsupportedOperationException");
        // Ensure that TrackingMap itself also respects the immutability contract.
        assertThrows(UnsupportedOperationException.class, () -> tm.put("b", 2), "TrackingMap.put() should propagate the UnsupportedOperationException from the backing map");
    }

    @Test
    void expungeUnusedDoesNotReplaceInternalMap() {
        Map<String, Integer> original = new HashMap<>();
        original.put("k1", 1);
        TrackingMap<String, Integer> tm = new TrackingMap<>(original);
        Map<String, Integer> before = tm.getWrappedMap();
        // Access a key to mark it as used.
        tm.get("k1");
        // Call expungeUnused (should remove nothing in this simple case).
        tm.expungeUnused();
        Map<String, Integer> after = tm.getWrappedMap();
        assertSame(before, after, "expungeUnused must not replace the internal map instance");
    }

    @Test
    void informAdditionalUsageDoesNotReplaceInternalMap() {
        Map<String, Integer> original = new HashMap<>();
        original.put("a", 1);
        original.put("b", 2);
        TrackingMap<String, Integer> tm = new TrackingMap<>(original);
        TrackingMap<String, Integer> other = new TrackingMap<>(new HashMap<>());
        Map<String, Integer> before = tm.getWrappedMap();
        // Call the two overloads.
        tm.informAdditionalUsage(other);
        tm.informAdditionalUsage(Collections.singleton("a"));
        Map<String, Integer> after = tm.getWrappedMap();
        assertSame(before, after, "informAdditionalUsage must not replace the internal map instance");
    }

    @ParameterizedTest
    @MethodSource("trackingMapProvider")
    void repeatedCallsAlwaysReturnSameInstance(TrackingMap<String, Integer> tm) {
        Map<String, Integer> first = tm.getWrappedMap();
        Map<String, Integer> second = tm.getWrappedMap();
        Map<String, Integer> third = tm.getWrappedMap();
        assertSame(first, second);
        assertSame(second, third);
    }
}
