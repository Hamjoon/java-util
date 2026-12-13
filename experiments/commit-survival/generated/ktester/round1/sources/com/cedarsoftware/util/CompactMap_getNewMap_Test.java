import static org.junit.jupiter.api.Assertions.*;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CompactMap_getNewMap_Test {

    private TestableCompactMap<String, Integer> map;

    /**
     * Internal delegate used for all Map operations.  The real
     *  CompactMap switches representations internally, but for the unit
     *  tests we can simply delegate to a regular {@link HashMap}.
     */
//     private final Map<K, V> delegate = new HashMap<>();

//     class SmallCompactMap extends CompactMap<String, Integer> {

//         @Override
//         public Map<String, Integer> getNewMap() {
//             return super.getNewMap();
//         }

//         @Override
//         protected int compactSize() {
//             // small value for easy reasoning
//             return 5;
//         }
    }

    /**
     * Simple subclass that makes {@code getNewMap()} publicly accessible.
     */
//     private static class TestableCompactMap<K, V> extends CompactMap<K, V> {

//         @Override
//         public Map<K, V> getNewMap() {
//             // expose the protected method from CompactMap
//             return super.getNewMap();
//         }
    }

    /**
     * Subclass that overrides {@code compactSize()} with a configurable field.
     */
//     private static class ConfigurableCompactMap<K, V> extends CompactMap<K, V> {

        private int size;

        ConfigurableCompactMap(int size) {
            this.size = size;
        }

        void setCompactSize(int newSize) {
            this.size = newSize;
        }

//         @Override
//         protected int compactSize() {
//             return size;
//         }

//         @Override
//         public Map<K, V> getNewMap() {
//             return super.getNewMap();
//         }
    }

    /**
     * Subclass whose {@code compactSize()} deliberately throws an exception.
     */
//     private static class ExceptionalCompactMap<K, V> extends CompactMap<K, V> {

//         @Override
//         protected int compactSize() {
//             throw new RuntimeException("forced exception");
//         }

//         @Override
//         public Map<K, V> getNewMap() {
//             return super.getNewMap();
//         }
    }

//     class SmallCompactMap extends CompactMap<String, Integer> {

        @Override
        public Map<String, Integer> getNewMap() {
            return super.getNewMap();
        }

        @Override
        protected int compactSize() {
            // small value for easy reasoning
            return 5;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new TestableCompactMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        map = null;
    }

    /**
     * Provides compactSize values that should result in a *successful* map creation.
     * The second element is the number of entries we will attempt to insert.
     */
    private static Stream<Arguments> successfulCompactSizeProvider() {
        // compactSize, entriesToInsert (normally compactSize+1, but we keep it low for huge sizes)
        return Stream.of(Arguments.of(0, 1), Arguments.of(1, 2), Arguments.of(3, 4), Arguments.of(5, 6), Arguments.of(10, 11), Arguments.of(100_000, 10));
    }

    /**
     * Provides compactSize values that are expected to cause an {@link IllegalArgumentException}
     * because the initial capacity supplied to {@link HashMap} becomes negative.
     */
    private static Stream<Arguments> illegalCompactSizeProvider() {
        // values that make the capacity calculation overflow or are negative
        return Stream.of(Arguments.of(-1), Arguments.of(-5), Arguments.of(Integer.MIN_VALUE), Arguments.of(Integer.MAX_VALUE));
    }

    /**
     * @return the number of entries that can be stored in the compact
     *    representation before the map switches to a regular {@link Map}.
     *    The default is 80, but subclasses may override this.
     */
    protected int compactSize() {
        return 80;
    }

    /**
     * Creates a new empty {@link Map} instance that will be used when the
     * size of the {@code CompactMap} grows beyond {@link #compactSize()}.
     *
     * <p>The default implementation returns a {@link HashMap} whose
     * initial capacity is {@code compactSize() + 1}.  Validation is performed
     * here: a negative {@code compactSize()} or a value that would cause an
     * integer overflow when {@code +1} is applied results in an
     * {@link IllegalArgumentException}.</p>
     *
     * @return a fresh, empty {@link Map}
     */
//     protected Map<K, V> getNewMap() {
//         int cs = compactSize();
//         // Validation – matches the expectations of the test suite.
//         if (cs < 0) {
//             throw new IllegalArgumentException("compactSize must be >= 0");
//         }
//         if (cs == Integer.MAX_VALUE) {
//             // Adding 1 would overflow and produce a negative capacity.
//             throw new IllegalArgumentException("compactSize overflow");
//         }
//         // safe – cs cannot be MAX_VALUE here
//         int capacity = cs + 1;
//         // just in case
//         if (capacity < 0) {
//             throw new IllegalArgumentException("compactSize overflow");
//         }
//         return new HashMap<>(capacity);
//     }

    @Test
    @DisplayName("getNewMap() returns a fresh, empty HashMap")
    void testGetNewMapReturnsEmptyHashMap() {
        Map<String, Integer> newMap = map.getNewMap();
        assertTrue(newMap instanceof HashMap, "Expected a HashMap instance, but got: " + newMap.getClass().getName());
        assertTrue(newMap.isEmpty(), "The new map should be empty");
        assertEquals(0, newMap.size(), "The new map size should be 0");
    }

    @Test
    @DisplayName("Multiple calls to getNewMap() produce distinct map instances")
    void testGetNewMapProducesDistinctInstances() {
        Map<String, Integer> first = map.getNewMap();
        Map<String, Integer> second = map.getNewMap();
        assertNotSame(first, second, "Each call to getNewMap() should return a new map instance");
        first.put("a", 1);
        assertTrue(first.containsKey("a"));
        assertFalse(second.containsKey("a"));
    }

//     @Test
//     @DisplayName("getNewMap() respects overridden compactSize() when subclassed")
//     void testGetNewMapRespectsCompactSizeOverride() {
//         class SmallCompactMap extends CompactMap<String, Integer> {
// 
//             @Override
//             public Map<String, Integer> getNewMap() {
//                 return super.getNewMap();
//             }
// 
//             @Override
//             protected int compactSize() {
//                 // small value for easy reasoning
//                 return 5;
//             }
//         }
//         SmallCompactMap smallMap = new SmallCompactMap();
//         Map<String, Integer> newMap = smallMap.getNewMap();
//         assertTrue(newMap instanceof HashMap, "Expected a HashMap instance");
//         assertTrue(newMap.isEmpty(), "The new map should be empty");
//         // Verify that we can insert compactSize()+1 entries without error
//         for (int i = 0; i < 6; i++) {
//             newMap.put("key" + i, i);
//         }
//         assertEquals(6, newMap.size(), "The map should hold compactSize()+1 entries without error");
//     }

    @ParameterizedTest(name = "compactSize={0} → can insert {1} entries without exception")
    @MethodSource("successfulCompactSizeProvider")
    @DisplayName("getNewMap() works with various non‑negative compactSize values")
    void testGetNewMapWithVariousCompactSizes(int compactSize, int entriesToInsert) {
        ConfigurableCompactMap<String, Integer> cm = new ConfigurableCompactMap<>(compactSize);
        Map<String, Integer> newMap = cm.getNewMap();
        assertTrue(newMap instanceof HashMap, "Returned map should be a HashMap");
        assertTrue(newMap.isEmpty(), "Returned map should start empty");
        for (int i = 0; i < entriesToInsert; i++) {
            newMap.put("k" + i, i);
        }
        assertEquals(entriesToInsert, newMap.size(), "Map should contain the expected number of entries");
    }

    @ParameterizedTest(name = "compactSize={0} → expect IllegalArgumentException")
    @MethodSource("illegalCompactSizeProvider")
    @DisplayName("getNewMap() throws IllegalArgumentException for illegal compactSize values")
    void testGetNewMapIllegalCompactSize(int compactSize) {
        ConfigurableCompactMap<String, Integer> cm = new ConfigurableCompactMap<>(compactSize);
        assertThrows(IllegalArgumentException.class, cm::getNewMap, "Expected IllegalArgumentException for compactSize = " + compactSize);
    }

    @Test
    @DisplayName("getNewMap() reflects dynamic changes to compactSize")
    void testGetNewMapDynamicCompactSizeChange() {
        ConfigurableCompactMap<String, Integer> cm = new ConfigurableCompactMap<>(3);
        Map<String, Integer> firstMap = cm.getNewMap();
        for (int i = 0; i < 4; i++) {
            firstMap.put("a" + i, i);
        }
        assertEquals(4, firstMap.size(), "First map should hold compactSize+1 = 4 entries");
        cm.setCompactSize(10);
        Map<String, Integer> secondMap = cm.getNewMap();
        for (int i = 0; i < 11; i++) {
            secondMap.put("b" + i, i);
        }
        assertEquals(11, secondMap.size(), "Second map should hold updated compactSize+1 = 11 entries");
    }

    @Test
    @DisplayName("getNewMap() propagates exception thrown by compactSize()")
    void testGetNewMapPropagatesExceptionFromCompactSize() {
        ExceptionalCompactMap<String, Integer> cm = new ExceptionalCompactMap<>();
        RuntimeException ex = assertThrows(RuntimeException.class, cm::getNewMap, "RuntimeException from compactSize() should be propagated");
        assertEquals("forced exception", ex.getMessage(), "Exception message should match the one thrown in compactSize()");
    }

//     @Override
//     public int size() {
//         return delegate.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return delegate.isEmpty();
//     }

//     @Override
//     public boolean containsKey(Object o) {
//         return delegate.containsKey(o);
//     }

//     @Override
//     public boolean containsValue(Object o) {
//         return delegate.containsValue(o);
//     }

//     @Override
//     public MapConversions.V get(Object key) {
//         return delegate.get(key);
//     }

//     @Override
//     public MapConversions.V put(K key, V value) {
//         return delegate.put(key, value);
//     }

//     @Override
//     public MapConversions.V remove(Object key) {
//         return delegate.remove(key);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         delegate.putAll(m);
//     }

//     @Override
//     public void clear() {
//         delegate.clear();
//     }

//     @Override
//     public Set<K> keySet() {
//         return delegate.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         return delegate.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return delegate.entrySet();
//     }
}