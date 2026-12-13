import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TrackingMap_getWrappedMap_Test {

    /**
     * The map that will be wrapped by the {@link TrackingMap} under test.
     */
    private Map<String, Integer> backingMap;

    /**
     * The {@link TrackingMap} instance under test.
     */
//     private TrackingMap<String, Integer> trackingMap;

    class FlagMap<K, V> extends HashMap<K, V> {

        final AtomicBoolean putCalled = new AtomicBoolean(false);

        @Override
        public V put(K key, V value) {
            putCalled.set(true);
            return super.put(key, value);
        }
    }

//     class FlagMap<K, V> extends HashMap<K, V> {

        final AtomicBoolean putCalled = new AtomicBoolean(false);

        @Override
        public V put(K key, V value) {
            putCalled.set(true);
            return super.put(key, value);
        }
    }

    /**
     * Helper map that records whether {@code put} has been called.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh backing map for each test to guarantee isolation.
        backingMap = new HashMap<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        // Construct the TrackingMap with the non‑null backing map.
//         trackingMap = new TrackingMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental cross‑test contamination.
        backingMap = null;
        trackingMap = null;
    }

    @Test
    @DisplayName("getWrappedMap() returns the exact map supplied to the constructor")
    void getWrappedMap_returnsSuppliedMap() {
        // WHEN
        Map<String, Integer> result = trackingMap.getWrappedMap();
        // THEN
        assertSame(backingMap, result, "The map returned by getWrappedMap() should be the exact instance passed to the constructor");
    }

    @Test
    @DisplayName("Modifications to the wrapped map are reflected in the TrackingMap")
    void modificationsToWrappedMap_areVisibleThroughTrackingMap() {
        // GIVEN
        Map<String, Integer> wrapped = trackingMap.getWrappedMap();
        // WHEN
        wrapped.put("three", 3);
        // THEN
        assertTrue(trackingMap.containsKey("three"), "TrackingMap should reflect changes made directly to the wrapped map");
        assertEquals(3, trackingMap.get("three"));
    }

//     @Test
//     @DisplayName("Constructor throws IllegalArgumentException when supplied map is null")
//     void constructor_nullMap_throwsIllegalArgumentException() {
//         // GIVEN
//         Map<String, Integer> nullMap = null;
//         // WHEN / THEN
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new TrackingMap<>(nullMap), "Constructing TrackingMap with a null map should throw IllegalArgumentException");
//         assertEquals("Cannot construct a TrackingMap() with null", ex.getMessage());
//     }

//     @Test
//     @DisplayName("Empty HashMap – getWrappedMap() returns the same empty instance")
//     void emptyMap_returnsSameInstance() {
//         Map<String, Integer> empty = new HashMap<>();
//         TrackingMap<String, Integer> tm = new TrackingMap<>(empty);
//         assertSame(empty, tm.getWrappedMap(), "The returned map should be the exact empty HashMap supplied to the constructor");
//         assertTrue(tm.isEmpty(), "TrackingMap should also report being empty");
//     }

//     @Test
//     @DisplayName("Pre‑filled LinkedHashMap – identity and content are preserved")
//     void linkedHashMap_preservesIdentityAndEntries() {
//         LinkedHashMap<String, Integer> linked = new LinkedHashMap<>();
//         linked.put("a", 10);
//         linked.put("b", 20);
//         linked.put("c", 30);
//         TrackingMap<String, Integer> tm = new TrackingMap<>(linked);
//         Map<String, Integer> wrapped = tm.getWrappedMap();
//         assertSame(linked, wrapped, "Wrapped map should be the same LinkedHashMap instance");
//         assertEquals(linked, wrapped, "Content of the wrapped map must match the original");
//         assertEquals(3, tm.size(), "TrackingMap size should reflect the pre‑filled entries");
//     }

    @Test
    @DisplayName("Bidirectional visibility – add via wrapped map, remove via TrackingMap")
    void bidirectionalVisibility_addAndRemove() {
        Map<String, Integer> wrapped = trackingMap.getWrappedMap();
        // add via wrapped map
        wrapped.put("newKey", 99);
        assertTrue(trackingMap.containsKey("newKey"));
        assertEquals(99, trackingMap.get("newKey"));
        // remove via TrackingMap
        trackingMap.remove("one");
        assertFalse(wrapped.containsKey("one"));
        assertEquals(2, wrapped.size(), "Wrapped map size should reflect the removal performed through TrackingMap");
    }

//     @Test
//     @DisplayName("Multiple calls – synchronized map instance identity is stable")
//     void synchronizedMap_multipleCallsReturnSameInstance() {
//         Map<String, Integer> syncMap = Collections.synchronizedMap(new HashMap<>());
//         syncMap.put("x", 1);
//         TrackingMap<String, Integer> tm = new TrackingMap<>(syncMap);
//         Map<String, Integer> first = tm.getWrappedMap();
//         Map<String, Integer> second = tm.getWrappedMap();
//         assertSame(first, second, "Both calls to getWrappedMap() must return the identical synchronized map");
//         assertSame(syncMap, first, "Returned map must be the original synchronized map supplied to the constructor");
//     }

//     @Test
//     @DisplayName("Null key and null value are preserved")
//     void mapWithNullKeyAndValue_preserved() {
//         Map<String, Integer> mapWithNulls = new HashMap<>();
//         mapWithNulls.put(null, 42);
//         mapWithNulls.put("notNull", null);
//         TrackingMap<String, Integer> tm = new TrackingMap<>(mapWithNulls);
//         Map<String, Integer> wrapped = tm.getWrappedMap();
//         assertTrue(wrapped.containsKey(null), "Wrapped map must contain the null key");
//         assertEquals(42, wrapped.get(null));
//         assertTrue(wrapped.containsKey("notNull"));
//         assertNull(wrapped.get("notNull"));
//     }

//     @Test
//     @DisplayName("Custom Map subclass – overridden behavior is retained")
//     void customMapSubclass_behaviorRetained() {
//         class FlagMap<K, V> extends HashMap<K, V> {
// 
//             final AtomicBoolean putCalled = new AtomicBoolean(false);
// 
//             @Override
//             public V put(K key, V value) {
//                 putCalled.set(true);
//                 return super.put(key, value);
//             }
//         }
//         FlagMap<String, Integer> custom = new FlagMap<>();
//         TrackingMap<String, Integer> tm = new TrackingMap<>(custom);
//         Map<String, Integer> wrapped = tm.getWrappedMap();
//         wrapped.put("flag", 1);
//         assertTrue(custom.putCalled.get(), "The overridden put() method of the custom map should have been invoked");
//         assertEquals(1, custom.get("flag"));
//     }

//     @Test
//     @DisplayName("clear() empties the wrapped map but retains the same instance")
//     void clearEmptiesWrappedMap_retainsInstance() {
//         TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>(backingMap));
//         Map<String, Integer> original = tm.getWrappedMap();
//         tm.clear();
//         assertTrue(original.isEmpty(), "Wrapped map should be empty after TrackingMap.clear()");
//         assertSame(original, tm.getWrappedMap(), "getWrappedMap() must still return the original map instance after clear()");
//     }

//     @Test
//     @DisplayName("putAll() merges entries into the wrapped map preserving identity")
//     void putAllMergesIntoWrappedMap_preservesIdentity() {
//         Map<String, Integer> empty = new HashMap<>();
//         TrackingMap<String, Integer> tm = new TrackingMap<>(empty);
//         Map<String, Integer> source = new HashMap<>();
//         source.put("alpha", 1);
//         source.put("beta", 2);
//         tm.putAll(source);
//         Map<String, Integer> wrapped = tm.getWrappedMap();
//         assertSame(empty, wrapped, "Wrapped map instance must stay the same after putAll()");
//         assertEquals(source, wrapped, "Wrapped map should contain all entries from the source map");
//     }

//     @Test
//     @DisplayName("TreeMap – identity and natural ordering are preserved")
//     void treeMap_preservesIdentityAndOrdering() {
//         TreeMap<String, Integer> tree = new TreeMap<>();
//         tree.put("b", 2);
//         tree.put("c", 3);
//         // insertion order is irrelevant for TreeMap
//         tree.put("a", 1);
//         TrackingMap<String, Integer> tm = new TrackingMap<>(tree);
//         Map<String, Integer> wrapped = tm.getWrappedMap();
//         assertSame(tree, wrapped, "The wrapped map must be the original TreeMap instance");
//         // Verify natural ordering
//         Iterator<String> iterator = wrapped.keySet().iterator();
//         assertEquals("a", iterator.next());
//         assertEquals("b", iterator.next());
//         assertEquals("c", iterator.next());
//     }
}