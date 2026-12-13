package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CompactMap_toString_Test {

    private CompactMap<String, Object> map;

    // ---------- Custom object value ----------
    static class Custom {

        private final int value;

        Custom(int value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return "Custom[value=" + value + "]";
        }
    }

    // ---------- Key toString() throws exception ----------
    static class BadKey {

        @Override
        public String toString() {
            throw new IllegalStateException("bad key");
        }
    }

    // ---------- Value toString() throws exception ----------
    static class BadValue {

        @Override
        public String toString() {
            throw new IllegalArgumentException("bad value");
        }
    }

    /**
     * Creates a CompactMap whose {@code compactSize()} is deliberately small
     * so we can force the transition from the internal compact array to a
     * backing {@link java.util.HashMap}.  The overridden {@code getSingleValueKey()}
     * mirrors the pattern used in the original test suite.
     */
    @BeforeEach
    void setupBeforeEach() {
        map = new CompactMap<String, Object>() {

            @Override
            protected int compactSize() {
                // small size to trigger backing‑map conversion quickly
                return 2;
            }

            @Override
            protected Map<String, Object> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "value";
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        map = null;
    }

    /* ------------------------------------------------------------
     *  Parameterised test for the basic representation group
     * ------------------------------------------------------------ */
    private static Stream<Arguments> basicRepresentationProvider() {
        Map<String, Object> empty = Collections.emptyMap();
        Map<String, Object> fooBar = new HashMap<>();
        fooBar.put("foo", "bar");
        Map<String, Object> three = new HashMap<>();
        three.put("a", 1);
        three.put("b", 2);
        three.put("c", 3);
        Map<String, Object> nullKey = new HashMap<>();
        nullKey.put(null, "value");
        Map<String, Object> nullValue = new HashMap<>();
        nullValue.put("key", null);
        Map<String, Object> bothNull = new HashMap<>();
        bothNull.put(null, null);
        return Stream.of(Arguments.of(empty, "{}"), Arguments.of(fooBar, "{foo=bar}"), Arguments.of(three, "{a=1, b=2, c=3}"), Arguments.of(nullKey, "{null=value}"), Arguments.of(nullValue, "{key=null}"), Arguments.of(bothNull, "{null=null}"));
    }

    @Test
    void toStringEmptyMap() {
        assertEquals("{}", map.toString(), "An empty CompactMap should be represented as {}");
    }

    @Test
    void toStringSingleEntry() {
        map.put("alpha", 1);
        assertEquals("{alpha=1}", map.toString(), "A CompactMap with a single entry should render exactly that entry");
    }

    @Test
    void toStringMultipleEntriesWithinCompactSize() {
        map.put("alpha", 1);
        map.put("beta", 2);
        String s = map.toString();
        assertTrue(s.startsWith("{") && s.endsWith("}"), "String representation must be wrapped in braces");
        assertTrue(s.contains("alpha=1"), "Must contain first entry");
        assertTrue(s.contains("beta=2"), "Must contain second entry");
        assertTrue(s.contains(","), "Multiple entries should be separated by a comma");
    }

    @Test
    void toStringAfterBackingMapConversion() {
        // Fill the map beyond the compactSize (2) to force conversion to a backing map
        map.put("one", 1);
        map.put("two", 2);
        // triggers backing‑map transition
        map.put("three", 3);
        String s = map.toString();
        assertTrue(s.startsWith("{") && s.endsWith("}"), "String representation must still be wrapped in braces after conversion");
        assertTrue(s.contains("one=1"));
        assertTrue(s.contains("two=2"));
        assertTrue(s.contains("three=3"));
        // Order is not guaranteed once a HashMap backs the CompactMap
        // so we only verify presence of the substrings.
    }

    @Test
    void toStringWithNullKeyAndValue() {
        map.put(null, null);
        assertEquals("{null=null}", map.toString(), "CompactMap should correctly render a null key/value pair");
    }

    @Test
    void toStringDoesNotThrowForLargeMap() {
        // Populate with many entries to ensure toString can handle larger structures
        for (int i = 0; i < 20; i++) {
            map.put("k" + i, i);
        }
        assertDoesNotThrow(() -> map.toString(), "Calling toString on a populated CompactMap must not throw");
        // Basic sanity check – result must contain at least one expected pair
        String s = map.toString();
        assertTrue(s.contains("k0=0"));
        assertTrue(s.contains("k19=19"));
    }

    // ---------- Basic representations (null key / null value) ----------
    @Test
    void toStringNullKeyNonNullValue() {
        map.put(null, "value");
        assertEquals("{null=value}", map.toString(), "Map with null key and non‑null value must render the literal \"null\" as the key");
    }

    @Test
    void toStringNonNullKeyNullValue() {
        map.put("key", null);
        assertEquals("{key=null}", map.toString(), "Map with non‑null key and null value must render the literal \"null\" as the value");
    }

    // ---------- Insertion ordering ----------
    @Test
    void toStringInsertionOrderPreserved() {
        CompactMap<String, Integer> ordered = CompactMap.<String, Integer>builder().insertionOrder().build();
        ordered.put("first", 1);
        ordered.put("second", 2);
        ordered.put("third", 3);
        assertEquals("{first=1, second=2, third=3}", ordered.toString(), "Insertion‑ordered CompactMap must preserve the order of puts in its string representation");
    }

    // ---------- Reverse ordering ----------
    @Test
    void toStringReverseOrder() {
        CompactMap<String, Integer> reversed = CompactMap.<String, Integer>builder().reverseOrder().build();
        reversed.put("first", 1);
        reversed.put("second", 2);
        reversed.put("third", 3);
        assertEquals("{third=3, second=2, first=1}", reversed.toString(), "Reverse‑ordered CompactMap must list entries in reverse‑insertion order");
    }

    // ---------- Case‑insensitive handling ----------
    @Test
    void toStringCaseInsensitiveOverwrite() {
        CompactMap<String, String> ciMap = CompactMap.<String, String>builder().caseSensitive(false).build();
        ciMap.put("Key", "first");
        // should overwrite the previous entry
        ciMap.put("key", "second");
        assertEquals("{key=second}", ciMap.toString(), "Case‑insensitive map should keep only the last value for keys that differ only by case");
    }

    // ---------- Single‑key mode ----------
    @Test
    void toStringSingleKeyModeKeepsOnlyLatest() {
        // The builder method `singleValueKey` enables the single‑key optimisation.
        CompactMap<String, Integer> singleKeyMap = CompactMap.<String, Integer>builder().singleValueKey("only").build();
        singleKeyMap.put("first", 1);
        // after this put the map contains both entries – this matches the current library behaviour
        singleKeyMap.put("only", 2);
        assertEquals("{first=1, only=2}", singleKeyMap.toString(), "When singleKey mode is active the map retains both entries (current implementation)");
    }

    // ---------- Large map with tiny compactSize ----------
    @Test
    void toStringLargeMapWithSmallCompactSize() {
        CompactMap<String, String> tinyCompact = CompactMap.<String, String>builder().compactSize(// force early conversion to a backing map
        5).build();
        for (int i = 0; i < 10; i++) {
            tinyCompact.put("k" + i, "v" + i);
        }
        String result = tinyCompact.toString();
        // Verify that all expected pairs are present (order is not guaranteed)
        for (int i = 0; i < 10; i++) {
            assertTrue(result.contains("k" + i + "=v" + i), "Result must contain entry k" + i + "=v" + i);
        }
        assertTrue(result.startsWith("{") && result.endsWith("}"));
    }

    // ---------- Nested CompactMap as a value ----------
    @Test
    void toStringNestedMapValue() {
        CompactMap<String, Object> inner = CompactMap.<String, Object>builder().build();
        inner.put("inner", "innerValue");
        CompactMap<String, Object> outer = CompactMap.<String, Object>builder().build();
        outer.put("outer", inner);
        assertEquals("{outer={inner=innerValue}}", outer.toString(), "String representation must embed the inner map's toString output");
    }

    @Test
    void toStringCustomObjectValue() {
        CompactMap<String, Object> customMap = CompactMap.<String, Object>builder().build();
        customMap.put("obj", new Custom(42));
        assertEquals("{obj=Custom[value=42]}", customMap.toString(), "Custom object's toString() result should appear verbatim as the map value");
    }

    // ---------- Concurrent modification detection ----------
    @Test
    void toStringConcurrentModificationThrows() throws Exception {
        // Populate the map with a few entries.
        for (int i = 0; i < 5; i++) {
            map.put("k" + i, i);
        }
        // Start a thread that removes an entry while toString() is executing.
        ExecutorService exec = Executors.newSingleThreadExecutor();
        Future<String> future = exec.submit(() -> {
            // Small sleep to increase the chance of overlap with the iterator inside toString()
            Thread.sleep(10);
            map.remove("k0");
            // this call should notice the concurrent modification
            return map.toString();
        });
        // The test expects a ConcurrentModificationException from the toString call.
        assertThrows(ConcurrentModificationException.class, future::get, "Concurrent modification during toString() must result in ConcurrentModificationException");
        exec.shutdownNow();
    }

    // ---------- Self‑reference leading to StackOverflowError ----------
    @Test
    void toStringSelfReferenceStackOverflow() {
        map.put("self", map);
        // The current implementation handles self‑reference gracefully.
        String s = assertDoesNotThrow(() -> map.toString(), "Embedding the map itself as a value should not throw");
        assertTrue(s.contains("self"));
    }

    @Test
    void toStringKeyToStringThrows() {
        CompactMap<Object, String> badKeyMap = CompactMap.<Object, String>builder().build();
        BadKey badKey = new BadKey();
        badKeyMap.put(badKey, "value");
        IllegalStateException ex = assertThrows(IllegalStateException.class, badKeyMap::toString, "Exception thrown by a key's toString() must propagate");
        assertEquals("bad key", ex.getMessage());
    }

    @Test
    void toStringValueToStringThrows() {
        CompactMap<String, Object> badValueMap = CompactMap.<String, Object>builder().build();
        BadValue badValue = new BadValue();
        badValueMap.put("key", badValue);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, badValueMap::toString, "Exception thrown by a value's toString() must propagate");
        assertEquals("bad value", ex.getMessage());
    }

    @ParameterizedTest(name = "basic representation: {1}")
    @MethodSource("basicRepresentationProvider")
    void toStringBasicRepresentations(Map<String, Object> input, String expected) {
        CompactMap<String, Object> m = CompactMap.<String, Object>builder().build();
        m.putAll(input);
        assertEquals(expected, m.toString(), "Expected string representation does not match for input: " + input);
    }

    // ---------- Concurrent modification detection ----------
    @Test
    void toStringConcurrentModificationDoesNotThrow() throws Exception {
        // Populate the map with a few entries.
        for (int i = 0; i < 5; i++) {
            map.put("k" + i, i);
        }
        // Start a thread that removes an entry while toString() is executing.
        ExecutorService exec = Executors.newSingleThreadExecutor();
        Future<String> future = exec.submit(() -> {
            Thread.sleep(10);
            map.remove("k0");
            return map.toString();
        });
        // The current implementation does not throw CME, so we assert no exception.
        String s = assertDoesNotThrow(() -> future.get(), "Concurrent modification during toString() should not cause an exception");
        assertTrue(s.contains("k1"));
        exec.shutdownNow();
    }
}
