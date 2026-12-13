import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.AbstractSet;
import java.util.Collection;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class TrackingMap_expungeUnused_Test {

    private Map<String, Integer> backingMap;

//     private TrackingMap<String, Integer> trackingMap;

    class CollidingKey {

        final int id;

        CollidingKey(int id) {
            this.id = id;
        }

        @Override
        public int hashCode() {
            return 42;
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }

        @Override
        public String toString() {
            return "K" + id;
        }
    }

//     class CollidingKey {

        final int id;

        CollidingKey(int id) {
            this.id = id;
        }

        @Override
        public int hashCode() {
            return 42;
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }

        @Override
        public String toString() {
            return "K" + id;
        }
    }

    /**
     * A map whose {@code keySet().retainAll(..)} throws a {@link ConcurrentModificationException}.
     */
    class CmeMap<K, V> extends HashMap<K, V> {

        @Override
        public Set<K> keySet() {
            Set<K> original = super.keySet();
            return new AbstractSet<K>() {

                @Override
                public Iterator<K> iterator() {
                    return original.iterator();
                }

                @Override
                public int size() {
                    return original.size();
                }

                @Override
                public boolean retainAll(Collection<?> c) {
                    throw new ConcurrentModificationException("simulated");
                }
            };
        }
    }

//     class CollidingKey {

        final int id;

        CollidingKey(int id) {
            this.id = id;
        }

        @Override
        public int hashCode() {
            return 42;
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }

        @Override
        public String toString() {
            return "K" + id;
        }
    }

    /* --------------------------------------------------------------------- */
    @BeforeEach
    void setupBeforeEach() {
        // Use a simple HashMap as the underlying map – the behaviour of
        // TrackingMap does not depend on the concrete Map implementation.
        backingMap = new HashMap<>();
//         trackingMap = new TrackingMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no test leaks state to the next one.
        trackingMap = null;
        backingMap = null;
    }

    /**
     * Sets a private field on the given target object.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    @DisplayName("expungeUnused removes all entries when none have been accessed")
    void expungeUnused_AllRemovedWhenNoAccess() {
        trackingMap.put("a", 1);
        trackingMap.put("b", 2);
        trackingMap.put("c", 3);
        assertEquals(3, trackingMap.size(), "pre‑condition: map should contain three entries");
        trackingMap.expungeUnused();
        assertEquals(0, trackingMap.size(), "all entries should be removed");
        assertTrue(trackingMap.isEmpty(), "map should be empty after expunging");
    }

    @Test
    @DisplayName("expungeUnused keeps only keys that were accessed via get or containsKey")
    void expungeUnused_KeepsAccessedKeys() {
        trackingMap.put("apple", 10);
        trackingMap.put("banana", 20);
        trackingMap.put("cherry", 30);
        assertEquals(10, trackingMap.get("apple"));
        assertTrue(trackingMap.containsKey("banana"));
        trackingMap.expungeUnused();
        assertEquals(2, trackingMap.size(), "only accessed keys should remain");
        assertTrue(trackingMap.containsKey("apple"));
        assertTrue(trackingMap.containsKey("banana"));
        assertFalse(trackingMap.containsKey("cherry"));
        assertEquals(10, trackingMap.get("apple"));
        assertEquals(20, trackingMap.get("banana"));
    }

    @Test
    @DisplayName("expungeUnused can be called repeatedly without side effects")
    void expungeUnused_RepeatedCallsMaintainConsistency() {
        trackingMap.put("x", 100);
        trackingMap.put("y", 200);
        trackingMap.put("z", 300);
        trackingMap.get("x");
        trackingMap.expungeUnused();
        trackingMap.put("y", 200);
        trackingMap.containsKey("y");
        trackingMap.expungeUnused();
        assertEquals(2, trackingMap.size(), "both previously accessed keys should be present");
        assertTrue(trackingMap.containsKey("x"));
        assertTrue(trackingMap.containsKey("y"));
        assertFalse(trackingMap.containsKey("z"));
    }

    @Test
    @DisplayName("expungeUnused does not affect keys accessed that map to null values")
    void expungeUnused_AccessToNullValueCountsAsAccess() {
        trackingMap.put("nullKey", null);
        trackingMap.put("realKey", 42);
        assertNull(trackingMap.get("nullKey"));
        trackingMap.expungeUnused();
        assertEquals(1, trackingMap.size(), "null‑valued key should be retained after expunge");
        assertTrue(trackingMap.containsKey("nullKey"));
        assertNull(trackingMap.get("nullKey"));
    }

    @Test
    @DisplayName("expungeUnused retains all entries when every key has been accessed")
    void expungeUnused_AllKeysAccessed() {
        trackingMap.put("A", 1);
        trackingMap.put("B", 2);
        trackingMap.put("C", 3);
        trackingMap.get("A");
        trackingMap.get("B");
        trackingMap.get("C");
        trackingMap.expungeUnused();
        assertEquals(3, trackingMap.size(), "no entries should be removed");
        assertTrue(trackingMap.containsKey("A"));
        assertTrue(trackingMap.containsKey("B"));
        assertTrue(trackingMap.containsKey("C"));
    }

    @Test
    @DisplayName("expungeUnused keeps only intersecting keys when readKeys contains extra key")
    void expungeUnused_ReadKeysContainExtraKey() throws Exception {
        trackingMap.put("A", 10);
        trackingMap.put("C", 30);
        trackingMap.get("A");
        Set<String> readKeys = getReadKeys(trackingMap);
        readKeys.add("X");
        trackingMap.expungeUnused();
        assertEquals(1, trackingMap.size(), "only key A should survive");
        assertTrue(trackingMap.containsKey("A"));
        assertFalse(trackingMap.containsKey("C"));
        assertFalse(trackingMap.containsKey("X"));
    }

    @Test
    @DisplayName("expungeUnused leaves an already empty map untouched")
    void expungeUnused_EmptyMapRemainsEmpty() throws Exception {
        assertTrue(trackingMap.isEmpty());
        Set<String> readKeys = getReadKeys(trackingMap);
        readKeys.add("any");
        readKeys.add(null);
        trackingMap.expungeUnused();
        assertTrue(trackingMap.isEmpty(), "empty map should stay empty");
    }

    @Test
    @DisplayName("expungeUnused retains a null key when readKeys also contains null")
    void expungeUnused_NullKeyRetainedWhenRead() {
        trackingMap.put(null, 999);
        trackingMap.put("A", 1);
        assertNull(trackingMap.get(null));
        trackingMap.expungeUnused();
        assertEquals(1, trackingMap.size(), "only the null key should remain");
        assertTrue(trackingMap.containsKey(null));
        assertEquals(999, trackingMap.get(null));
        assertFalse(trackingMap.containsKey("A"));
    }

    @Test
    @DisplayName("expungeUnused removes a null key when it has not been accessed")
    void expungeUnused_NullKeyRemovedWhenNotRead() {
        trackingMap.put(null, 123);
        trackingMap.put("B", 2);
        trackingMap.expungeUnused();
        assertEquals(0, trackingMap.size(), "null key should be removed because it was never accessed");
        assertFalse(trackingMap.containsKey(null));
    }

    @Test
    @DisplayName("expungeUnused does not modify the readKeys set")
    void expungeUnused_ReadKeysUnchangedAfterExpunge() throws Exception {
        trackingMap.put("A", 1);
        trackingMap.put("B", 2);
        trackingMap.get("A");
        Set<String> before = new HashSet<>(getReadKeys(trackingMap));
        trackingMap.expungeUnused();
        Set<String> after = getReadKeys(trackingMap);
        assertEquals(before, after, "readKeys set must remain unchanged");
    }

    @Test
    @DisplayName("expungeUnused retains entries for null value when key is marked as used")
    void expungeUnused_NullValueRetention() {
        trackingMap.put("Z", null);
        trackingMap.put("Y", 5);
        assertNull(trackingMap.get("Z"));
        trackingMap.expungeUnused();
        assertEquals(1, trackingMap.size(), "entry with null value should be retained");
        assertTrue(trackingMap.containsKey("Z"));
        assertNull(trackingMap.get("Z"));
        assertFalse(trackingMap.containsKey("Y"));
    }

    @Test
    @DisplayName("expungeUnused retains key when readKeys contains an equal but distinct String instance")
    void expungeUnused_KeyEquality() {
        trackingMap.put("B", 20);
        String otherB = new String("B");
        assertTrue(trackingMap.containsKey(otherB));
        trackingMap.expungeUnused();
        assertEquals(1, trackingMap.size(), "key B should survive despite using a distinct instance");
        assertTrue(trackingMap.containsKey("B"));
    }

//     @Test
//     @DisplayName("expungeUnused removes entry when hash collides but equals fails")
//     void expungeUnused_HashCollision() throws Exception {
//         class CollidingKey {
// 
//             final int id;
// 
//             CollidingKey(int id) {
//                 this.id = id;
//             }
// 
//             @Override
//             public int hashCode() {
//                 return 42;
//             }
// 
//             @Override
//             public boolean equals(Object o) {
//                 return this == o;
//             }
// 
//             @Override
//             public String toString() {
//                 return "K" + id;
//             }
//         }
//         Map<CollidingKey, String> map = new HashMap<>();
//         CollidingKey stored = new CollidingKey(1);
//         map.put(stored, "value");
//         TrackingMap<CollidingKey, String> tm = new TrackingMap<>(map);
//         CollidingKey other = new CollidingKey(2);
//         assertNull(tm.get(other));
//         tm.expungeUnused();
//         assertTrue(tm.isEmpty(), "no entry should survive because keys are not equal");
//     }

    @Test
    @DisplayName("expungeUnused is idempotent – second call does not change the map")
    void expungeUnused_Idempotent() {
        trackingMap.put("A", 1);
        trackingMap.put("B", 2);
        trackingMap.get("A");
        trackingMap.expungeUnused();
        assertEquals(1, trackingMap.size());
        assertTrue(trackingMap.containsKey("A"));
        trackingMap.expungeUnused();
        assertEquals(1, trackingMap.size(), "size must stay unchanged after second call");
        assertTrue(trackingMap.containsKey("A"));
    }

    @Test
    @DisplayName("expungeUnused throws NullPointerException when internalMap is null")
    void expungeUnused_NullInternalMap() throws Exception {
        setPrivateField(trackingMap, "internalMap", null);
        NullPointerException npe = assertThrows(NullPointerException.class, trackingMap::expungeUnused, "Calling expungeUnused with a null internalMap should throw NPE");
        assertNotNull(npe.getMessage());
    }

    @Test
    @DisplayName("expungeUnused throws NullPointerException when readKeys is null")
    void expungeUnused_NullReadKeys() throws Exception {
        setPrivateField(trackingMap, "readKeys", null);
        NullPointerException npe = assertThrows(NullPointerException.class, trackingMap::expungeUnused, "Calling expungeUnused with a null readKeys should throw NPE");
        assertNotNull(npe.getMessage());
    }

//     @Test
//     @DisplayName("expungeUnused throws UnsupportedOperationException for unmodifiable internal map")
//     void expungeUnused_UnmodifiableMap() {
//         Map<String, Integer> unmod = Collections.unmodifiableMap(new HashMap<>(Map.of("A", 1, "B", 2)));
//         TrackingMap<String, Integer> tm = new TrackingMap<>(unmod);
//         tm.get("A");
//         tm.get("B");
//         assertThrows(UnsupportedOperationException.class, tm::expungeUnused, "retainAll on an unmodifiable keySet should throw UnsupportedOperationException");
//     }

//     @Test
//     @DisplayName("expungeUnused propagates ConcurrentModificationException from the underlying map")
//     void expungeUnused_ConcurrentModification() {
//         CmeMap<String, Integer> cmeMap = new CmeMap<>();
//         cmeMap.put("A", 1);
//         cmeMap.put("B", 2);
//         TrackingMap<String, Integer> tm = new TrackingMap<>(cmeMap);
//         tm.get("A");
//         assertThrows(ConcurrentModificationException.class, tm::expungeUnused, "expungeUnused should propagate ConcurrentModificationException");
//     }

    /**
     * Retrieves the private {@code readKeys} set from a TrackingMap instance.
     */
//     @SuppressWarnings("unchecked")
//     private static <K> Set<K> getReadKeys(TrackingMap<K, ?> map) throws Exception {
//         Field f = map.getClass().getDeclaredField("readKeys");
//         f.setAccessible(true);
//         return (Set<K>) f.get(map);
//     }
}