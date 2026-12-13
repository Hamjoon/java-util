import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.AbstractSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import com.cedarsoftware.util.MapUtilities;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_toString_Test {

    private TestMap<String, String> map;

    /**
     * Simple concrete implementation used only for testing.
     */
//     private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    /**
     * Concrete implementation that uses a sorted map to guarantee deterministic order.
     */
//     private static class SortedTestMap<K extends Comparable<K>, V> extends AbstractConcurrentNullSafeMap<K, V> {

        SortedTestMap() {
            super(new ConcurrentSkipListMap<>());
        }
    }

    /**
     * Subclass that deliberately passes a null backing map – used to provoke NPE.
     */
//     private static class NullBackingMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        NullBackingMap() {
            super(null);
        }
    }

    /**
     * Subclass that returns a custom entrySet whose iterator throws an exception.
     */
//     private static class BadIteratorMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        BadIteratorMap() {
            super(new ConcurrentHashMap<>());
        }

        // Override entrySet to provide a failing iterator.
        public Set<Map.Entry<K, V>> entrySet() {
            return new AbstractSet<>() {

                @Override
                public Iterator<Map.Entry<K, V>> iterator() {
                    return new Iterator<>() {

                        @Override
                        public boolean hasNext() {
                            throw new RuntimeException("iterator failure");
                        }

                        @Override
                        public Map.Entry<K, V> next() {
                            throw new NoSuchElementException();
                        }
                    };
                }

                @Override
                public int size() {
                    // size is irrelevant; iterator always fails.
                    return 1;
                }
            };
        }
    }

    class BadKey {

        @Override
        public String toString() {
            throw new RuntimeException("bad key");
        }
    }

    class BadValue {

        @Override
        public String toString() {
            throw new RuntimeException("bad value");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new TestMap<>();
        // Populate with a few entries, including null key/value to verify that the
        // underlying MapUtilities correctly handles the sentinel objects.
//         map.put("alpha", "first");
//         map.put(null, "nullKey");
//         map.put("beta", null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to avoid cross‑test contamination.
//         map.clear();
    }

    private static List<Arguments> mixedSingleEntryProvider() {
        Map<String, String> nullKeyMap = new HashMap<>();
        nullKeyMap.put(null, "value");
        Map<String, String> nullValueMap = new HashMap<>();
        nullValueMap.put("key", null);
        return List.of(Arguments.of("null key with non‑null value", nullKeyMap, "{null=value}"), Arguments.of("non‑null key with null value", nullValueMap, "{key=null}"));
    }

    /**
     * Verifies that {@code toString()} delegates to {@link MapUtilities#mapToString(Map)}.
     * The static method is mocked so the test does not depend on its actual implementation.
     */
//     @Test
//     void toString_delegatesToMapUtilities() {
//         try (MockedStatic<MapUtilities> mocked = mockStatic(MapUtilities.class)) {
//             // Arrange – define the mock behaviour.
//             mocked.when(() -> MapUtilities.mapToString(map)).thenReturn("mockedString");
//             // Act – call the method under test.
//             String result = map.toString();
//             // Assert – the result must be the value supplied by the mock.
//             assertEquals("mockedString", result);
//             // Verify that the static method was invoked exactly once with the map instance.
//             mocked.verify(() -> MapUtilities.mapToString(map), times(1));
//         }
//     }

    /**
     * A sanity check that the string representation contains the expected entries.
     * This test uses the real {@code MapUtilities.mapToString} implementation.
     */
//     @Test
//     void toString_containsAllEntries() {
//         // Act
//         String result = map.toString();
//         // Assert – the result should contain each key/value pair (order is not guaranteed).
//         assertAll(() -> assertTrue(result.contains("alpha=first"), "should contain alpha=first"), () -> assertTrue(result.contains("nullKey"), "should contain the value for a null key"), () -> assertTrue(result.contains("beta=null"), "should contain beta=null"));
//     }

    /**
     * An empty map should be rendered as "{}".
     */
//     @Test
//     void testToStringEmptyMap() {
//         map.clear();
//         assertEquals("{}", map.toString(), "Empty map must produce {}");
//     }

    /**
     * A map with a single non‑null entry.
     */
//     @Test
//     void testToStringSingleEntry() {
//         map.clear();
//         map.put("a", "1");
//         assertEquals("{a=1}", map.toString(), "Single entry map representation is incorrect");
//     }

    /**
     * Multiple entries on a sorted backing map must appear in key order.
     */
//     @Test
//     void testToStringMultipleEntriesSorted() {
//         SortedTestMap<String, Integer> sortedMap = new SortedTestMap<>();
//         // Insert in unsorted order to prove sorting is performed by the map itself.
//         sortedMap.put("c", 3);
//         sortedMap.put("a", 1);
//         sortedMap.put("b", 2);
//         assertEquals("{a=1, b=2, c=3}", sortedMap.toString(), "Sorted map should produce deterministic ordering");
//     }

    /**
     * Null key should be displayed as the literal string "null".
     */
//     @Test
//     void testToStringNullKey() {
//         map.clear();
//         map.put(null, "value");
//         assertEquals("{null=value}", map.toString(), "Null key not rendered correctly");
//     }

    /**
     * Null value should be displayed as the literal string "null".
     */
//     @Test
//     void testToStringNullValue() {
//         map.clear();
//         map.put("key", null);
//         assertEquals("{key=null}", map.toString(), "Null value not rendered correctly");
//     }

    /**
     * Both key and value are null.
     */
//     @Test
//     void testToStringNullKeyAndValue() {
//         map.clear();
//         map.put(null, null);
//         assertEquals("{null=null}", map.toString(), "Map with null key and null value should render as {null=null}");
//     }

    /**
     * Mixed single‑entry cases (null key / null value).
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("mixedSingleEntryProvider")
//     void testToStringMixedSingleEntries(String description, Map<String, String> input, String expected) {
//         map.clear();
//         input.forEach(map::put);
//         assertEquals(expected, map.toString(), description);
//     }

    /**
     * When the backing map is null, a NullPointerException should be thrown.
     */
//     @Test
//     void testToStringInternalMapNull() {
//         NullBackingMap<String, String> badMap = new NullBackingMap<>();
//         assertThrows(NullPointerException.class, badMap::toString, "Calling toString on a map with a null internalMap must throw NPE");
//     }

    /**
     * Propagation of a RuntimeException thrown by a key's toString().
     */
//     @Test
//     void testToStringKeyToStringException() {
//         map.clear();
//         // Insert a harmless entry so the map is non‑empty.
//         map.put("placeholder", "value");
//         // Directly insert a BadKey object into the internal map to trigger the exception during toString().
//         map.internalMap.put(new BadKey(), "value");
//         assertThrows(RuntimeException.class, map::toString, "Exception from key.toString() should propagate");
//     }

    /**
     * Propagation of a RuntimeException thrown by a value's toString().
     */
//     @Test
//     void testToStringValueToStringException() {
//         map.clear();
//         // placeholder to ensure map is not empty
//         map.put("key", "temp");
//         // Directly insert the BadValue object into the internal map to trigger exception during toString()
//         map.internalMap.put("key", new BadValue());
//         assertThrows(RuntimeException.class, map::toString, "Exception from value.toString() should propagate");
//     }

    /**
     * An entrySet whose iterator throws a RuntimeException must surface that exception.
     */
//     @Test
//     void testToStringEntrySetIteratorException() {
//         BadIteratorMap<String, String> badIterMap = new BadIteratorMap<>();
//         // Even an empty map will cause the iterator to be requested; we add a dummy entry to be safe.
//         badIterMap.put("dummy", "value");
//         assertThrows(RuntimeException.class, badIterMap::toString, "Iterator exception should be propagated by toString()");
//     }
}