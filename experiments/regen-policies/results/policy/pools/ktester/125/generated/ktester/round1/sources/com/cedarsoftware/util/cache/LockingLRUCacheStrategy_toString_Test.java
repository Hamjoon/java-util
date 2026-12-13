import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Objects;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class LockingLRUCacheStrategy_toString_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
//     private LockingLRUCacheStrategy<String, String> cache;

    /**
     * Capacity used for all tests – large enough to avoid eviction.
     */
    private static final int CAPACITY = 10;

    class Weird {

        private final String repr;

        Weird(String r) {
            this.repr = r;
        }

        @Override
        public String toString() {
            return repr;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof Weird) && Objects.equals(repr, ((Weird) o).repr);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(repr);
        }
    }

    /**
     * Helper class used in a few tests.
     */
//     class Weird {

        private final String repr;

        Weird(String r) {
            this.repr = r;
        }

        @Override
        public String toString() {
            return repr;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof Weird) && Objects.equals(repr, ((Weird) o).repr);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(repr);
        }
    }

    /**
     * Helper class that throws from {@code toString()} – used in exception‑propagation tests.
     */
    class BadKey {

        @Override
        public String toString() {
            throw new IllegalStateException("bad key");
        }
    }

    /**
     * Helper class that throws from {@code toString()} – used in exception‑propagation tests.
     */
    class BadValue {

        @Override
        public String toString() {
            throw new IllegalStateException("bad value");
        }
    }

//     class Weird {

        private final String repr;

        Weird(String r) {
            this.repr = r;
        }

        @Override
        public String toString() {
            return repr;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof Weird) && Objects.equals(repr, ((Weird) o).repr);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(repr);
        }
    }

    /**
     * Helper class used in a few tests.
     */
    @BeforeEach
    void setupBeforeEach() {
//         cache = new LockingLRUCacheStrategy<>(CAPACITY);
    }

    @AfterEach
    void teardownAfterEach() {
        cache = null;
    }

    @Test
    void toString_EmptyCache_ReturnsEmptyBraces() {
        String result = cache.toString();
        assertEquals("{}", result, "An empty cache should be represented as {}");
    }

    @Test
    void toString_SingleEntry_ReturnsCorrectRepresentation() {
        cache.put("key1", "value1");
        String result = cache.toString();
        assertEquals("{key1=value1}", result, "A cache with a single entry should be formatted without trailing commas");
    }

    @Test
    void toString_MultipleEntries_ReturnsEntriesInInsertionOrder() {
        cache.put("a", "1");
        cache.put("b", "2");
        cache.put("c", "3");
        String result = cache.toString();
        assertEquals("{a=1, b=2, c=3}", result, "Multiple entries should be listed in the order they are stored (LRU order)");
    }

    @Test
    void toString_NullKeyAndValue_AreHandledGracefully() {
        cache.put(null, null);
        cache.put("k", null);
        cache.put(null, "v");
        String result = cache.toString();
        assertEquals("{null=null, k=null, null=v}", result, "Null keys and values should appear as the string \"null\" in the output");
    }

    @Test
    void toString_AfterAccesses_UpdatesOrderAccordingToLRU() {
        cache.put("first", "1");
        cache.put("second", "2");
        cache.put("third", "3");
        // Access "first" to move it to the most‑recent position
        cache.get("first");
        String result = cache.toString();
        assertEquals("{second=2, third=3, first=1}", result, "Accessing an entry should move it to the tail of the LRU list, affecting toString order");
    }

    @Test
    void toString_MultipleEntries_ExactKeyOrder() {
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        cache.put("key3", "value3");
        String result = cache.toString();
        assertEquals("{key1=value1, key2=value2, key3=value3}", result, "The string must contain entries in insertion order with proper commas");
    }

    @Test
    void toString_MixedNulls_HandlesNullKeyAndNullValueSeparately() {
        cache.put(null, "value1");
        cache.put("key2", null);
        String result = cache.toString();
        assertEquals("{null=value1, key2=null}", result, "Mixed null key/value should be rendered as the literal \"null\"");
    }

    @Test
    void toString_OverwriteExistingKey_ReflectsLatestValueOnly() {
        cache.put("k", "v1");
        // overwrite
        cache.put("k", "v2");
        String result = cache.toString();
        assertEquals("{k=v2}", result, "Overwriting a key must replace the old value and not duplicate the entry");
    }

    @Test
    void toString_LRUOrderChangesOnAccess_ComplexScenario() {
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        cache.put("k3", "v3");
        // Access k1 to move it to most‑recent
        cache.get("k1");
        String result = cache.toString();
        assertEquals("{k2=v2, k3=v3, k1=v1}", result, "After accessing the first inserted key, it should become the most‑recent entry");
    }

    @Test
    void toString_RemovalOfEntry_UpdatesRepresentation() {
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        cache.remove("k1");
        String result = cache.toString();
        assertEquals("{k2=v2}", result, "Removing an entry must eliminate it from the toString output");
    }

    @Test
    void toString_NonStringObjects_WithSpecialChars_AreRenderedRaw() {
        // Objects whose toString includes commas and braces
        class Weird {

            private final String repr;

            Weird(String r) {
                this.repr = r;
            }

            @Override
            public String toString() {
                return repr;
            }

            @Override
            public boolean equals(Object o) {
                return (o instanceof Weird) && Objects.equals(repr, ((Weird) o).repr);
            }

            @Override
            public int hashCode() {
                return Objects.hashCode(repr);
            }
        }
        Weird key = new Weird("A,B");
        Weird value = new Weird("C{D}");
        // Store using the cache's Map view (raw strings)
        cache.put(key.toString(), value.toString());
        // Directly put the objects via the Map API (cache implements Map)
        @SuppressWarnings("unchecked")
        Map<Object, Object> rawMap = (Map<Object, Object>) cache;
        rawMap.put(key, value);
        String result = cache.toString();
        // The cache's formatElement simply calls Objects.toString(...),
        // so we expect the raw representations to appear unchanged.
        assertTrue(result.contains("A,B=C{D}") || result.contains("A,B=C{D}"), "Objects with commas/braces should appear unchanged in the toString output");
    }

//     @Test
//     void toString_HeadIsNull_ThrowsNullPointerException() throws Exception {
//         Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
//         headField.setAccessible(true);
//         headField.set(cache, null);
//         assertThrows(NullPointerException.class, cache::toString, "If the internal head pointer is null, toString() should throw NPE");
//     }

//     @Test
//     void toString_LockIsNull_ThrowsNullPointerException() throws Exception {
//         Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
//         lockField.setAccessible(true);
//         lockField.set(cache, null);
//         assertThrows(NullPointerException.class, cache::toString, "If the internal lock reference is null, invoking toString() should throw NPE");
//     }

    @Test
    void toString_KeyToStringThrows_PropagatesIllegalStateException() {
        BadKey badKey = new BadKey();
        // ensure cache not empty
        cache.put(null, "value");
        @SuppressWarnings("unchecked")
        Map<Object, Object> rawMap = (Map<Object, Object>) cache;
        rawMap.put(badKey, "v");
        IllegalStateException ex = assertThrows(IllegalStateException.class, cache::toString, "Exception from key.toString() must propagate");
        assertEquals("bad key", ex.getMessage());
    }

    @Test
    void toString_ValueToStringThrows_PropagatesIllegalStateException() {
        BadValue badValue = new BadValue();
        // ensure cache not empty
        cache.put("k", "v");
        @SuppressWarnings("unchecked")
        Map<Object, Object> rawMap = (Map<Object, Object>) cache;
        rawMap.put("badKey", badValue);
        IllegalStateException ex = assertThrows(IllegalStateException.class, cache::toString, "Exception from value.toString() must propagate");
        assertEquals("bad value", ex.getMessage());
    }

//     @Test
//     void toString_CorruptedLinkedList_ThrowsNullPointerException() throws Exception {
//         // Populate cache with two entries
//         cache.put("k1", "v1");
//         cache.put("k2", "v2");
//         // Obtain reference to the first real node (head.next)
//         Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
//         headField.setAccessible(true);
//         Object headNode = headField.get(cache);
//         Field nextField = headNode.getClass().getDeclaredField("next");
//         nextField.setAccessible(true);
//         Object firstNode = nextField.get(headNode);
//         // Break the list: set firstNode.next = null (so iteration hits null before tail)
//         nextField.set(firstNode, null);
//         assertThrows(NullPointerException.class, cache::toString, "A broken linked list should cause NPE during iteration in toString()");
//     }
}