import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;

class ThreadedLRUCacheStrategy_toString_Test {

    /**
     * Cache instance used in the tests
     */
//     private ThreadedLRUCacheStrategy<String, Integer> cache;

    class FooKey {

        @Override
        public String toString() {
            return "FooKey";
        }
    }

    class BarVal {

        @Override
        public String toString() {
            return "BarVal";
        }
    }

    /**
     * Simple key class used by a few tests.
     */
//     class FooKey {

        @Override
        public String toString() {
            return "FooKey";
        }
    }

    /**
     * Simple value class used by a few tests.
     */
//     class BarVal {

        @Override
        public String toString() {
            return "BarVal";
        }
    }

    /**
     * Helper holder for parameterised null‑case tests.
     */
    private static final class NullCase {

        final String key;

        final Integer value;

        final String expected;

        NullCase(String key, Integer value, String expected) {
            this.key = key;
            this.value = value;
            this.expected = expected;
        }
    }

//     class FooKey {

        @Override
        public String toString() {
            return "FooKey";
        }
    }

//     class BarVal {

        @Override
        public String toString() {
            return "BarVal";
        }
    }

    /**
     * Create a fresh cache before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        // capacity = 5, cleanupDelayMillis = 50 (both satisfy constructor validation)
//         cache = new ThreadedLRUCacheStrategy<>(5, 50);
    }

    /**
     * Clear the cache after each test to avoid cross‑test interference.
     */
    @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            cache.clear();
        }
    }

//     private static Stream<NullCase> nullCasesProvider() {
//         return Stream.of(new NullCase(null, null, "{null=null}"), new NullCase(null, 42, "{null=42}"), new NullCase("key", null, "{key=null}"));
//     }

    /**
     * Verify that an empty cache produces an empty‑map representation.
     */
    @Test
    void toString_ShouldReturnEmptyBraces_WhenCacheIsEmpty() {
        // given – cache is freshly created and therefore empty
        // when
        String result = cache.toString();
        // then
        Assertions.assertEquals("{}", result, "Empty cache should be represented as {}");
    }

    /**
     * Verify that the string representation contains all key‑value pairs that were
     * put into the cache. The exact ordering is not guaranteed, so we check for
     * the presence of each expected fragment.
     */
    @Test
    void toString_ShouldContainAllEntries_WhenCacheHasElements() {
        // given
        cache.put("alpha", 1);
        cache.put("beta", 2);
        cache.put("gamma", 3);
        // when
        String result = cache.toString();
        // then – each entry must appear somewhere in the result string
        Assertions.assertAll(() -> Assertions.assertTrue(result.contains("alpha=1"), "Result should contain \"alpha=1\""), () -> Assertions.assertTrue(result.contains("beta=2"), "Result should contain \"beta=2\""), () -> Assertions.assertTrue(result.contains("gamma=3"), "Result should contain \"gamma=3\""));
    }

    /**
     * Verify that a null key and a null value are handled correctly in the string
     * representation. The underlying implementation permits nulls, and
     * {@code MapUtilities.mapToString} renders them as the literal string “null”.
     */
    @Test
    void toString_ShouldRepresentNullKeyAndValue() {
        // given
        cache.put(null, null);
        // when
        String result = cache.toString();
        // then
        Assertions.assertEquals("{null=null}", result, "Cache containing a null key/value should be rendered as {null=null}");
    }

    /**
     * Single entry – after putting one pair the map string must contain that entry.
     */
    @Test
    void toString_ShouldContainSingleEntry() {
        // given
        cache.put("foo", 0);
        // when
        String result = cache.toString();
        // then
        Assertions.assertEquals("{foo=0}", result, "Single entry should be rendered exactly");
    }

    /**
     * Multiple entries – verify that all entries appear (order not asserted).
     */
    @Test
    void toString_ShouldListAllMultipleEntries() {
        // given
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);
        // when
        String result = cache.toString();
        // then
        Assertions.assertAll(() -> Assertions.assertTrue(result.contains("a=1")), () -> Assertions.assertTrue(result.contains("b=2")), () -> Assertions.assertTrue(result.contains("c=3")));
    }

//     @ParameterizedTest(name = "{index}: key={0}, value={1}")
//     @MethodSource("nullCasesProvider")
//     void toString_ShouldRepresentVariousNullScenarios(NullCase c) {
//         // given
//         cache.put(c.key, c.value);
//         // when
//         String result = cache.toString();
//         // then
//         Assertions.assertEquals(c.expected, result);
//     }

    /**
     * Overwrite existing key – the later value must win.
     */
    @Test
    void toString_ShouldReflectOverwriteOfExistingKey() {
        // given
        cache.put("x", 1);
        // overwrite
        cache.put("x", 2);
        // when
        String result = cache.toString();
        // then
        Assertions.assertEquals("{x=2}", result);
    }

    /**
     * Capacity eviction – with capacity 2, the least‑recently‑used entry should be removed.
     */
//     @Test
//     void toString_ShouldEvictLeastRecentlyUsed_WhenCapacityExceeded() throws InterruptedException {
//         // create a cache with capacity 2 (cleanup delay 50 ms)
//         ThreadedLRUCacheStrategy<String, Integer> smallCache = new ThreadedLRUCacheStrategy<>(2, 50);
//         try {
//             // will become LRU
//             smallCache.put("a", 1);
//             smallCache.put("b", 2);
//             // triggers eviction of "a"
//             smallCache.put("c", 3);
//             // give the background cleanup task time to run
//             Thread.sleep(200);
//             String result = smallCache.toString();
//             // order is not guaranteed, so we just check presence
//             Assertions.assertAll(() -> Assertions.assertTrue(result.contains("b=2")), () -> Assertions.assertTrue(result.contains("c=3")), () -> Assertions.assertFalse(result.contains("a=1")));
//         } finally {
//             smallCache.clear();
//         }
//     }

    /**
     * After removal – map should contain only the remaining entry.
     */
    @Test
    void toString_ShouldReflectStateAfterRemoval() {
        // given
        cache.put("p", 10);
        cache.put("q", 20);
        cache.remove("p");
        // when
        String result = cache.toString();
        // then
        Assertions.assertEquals("{q=20}", result);
    }

    /**
     * After clear – representation must be empty.
     */
    @Test
    void toString_ShouldBeEmptyAfterClear() {
        // given
        cache.put("any", 1);
        cache.put("another", 2);
        cache.clear();
        // when
        String result = cache.toString();
        // then
        Assertions.assertEquals("{}", result);
    }

    /**
     * putAll integration – entries from a regular map should appear in insertion order.
     */
    @Test
    void toString_ShouldIncludeAllEntriesFromPutAll_InInsertionOrder() {
        // given
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("m", 5);
        source.put("n", 6);
        cache.putAll(source);
        // when
        String result = cache.toString();
        // then
        Assertions.assertEquals("{m=5, n=6}", result);
    }

    /**
     * Complex object keys/values – their own toString() should be used.
     */
//     @Test
//     void toString_ShouldRenderCustomObjectKeyAndValue() {
//         // given
//         class FooKey {
// 
//             @Override
//             public String toString() {
//                 return "FooKey";
//             }
//         }
//         class BarVal {
// 
//             @Override
//             public String toString() {
//                 return "BarVal";
//             }
//         }
//         ThreadedLRUCacheStrategy<Object, Object> objCache = new ThreadedLRUCacheStrategy<>(5, 50);
//         try {
//             objCache.put(new FooKey(), new BarVal());
//             // when
//             String result = objCache.toString();
//             // then
//             Assertions.assertEquals("{FooKey=BarVal}", result);
//         } finally {
//             objCache.clear();
//         }
//     }

    /**
     * Special characters in keys/values – they must appear verbatim.
     */
//     @Test
//     void toString_ShouldPreserveSpecialCharactersInKeyAndValue() {
//         // given
//         // value will be printed as integer 0, but we need a value containing '='
//         cache.put("a,b", 0);
//         // replace with null to test value with '='
//         cache.put("a,b", null);
//         // Instead we use a String value containing '='
//         ThreadedLRUCacheStrategy<String, String> strCache = new ThreadedLRUCacheStrategy<>(5, 50);
//         try {
//             strCache.put("a,b", "c=d");
//             // when
//             String result = strCache.toString();
//             // then
//             Assertions.assertEquals("{a,b=c=d}", result);
//         } finally {
//             strCache.clear();
//         }
//     }
}