package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CompactMap_hashCode_Test {

    /**
     * Simple subclass that makes the protected helpers public for the tests.
     */
    private static class TestCompactMap<K, V> extends CompactMap<K, V> {

        TestCompactMap() {
            super();
        }

        TestCompactMap(Map<K, V> other) {
            super(other);
        }

        /**
         * Expose key‑hash computation.  The default implementation in {@link CompactMap}
         * uses {@code Objects.hashCode(key)} (or a case‑insensitive variant).  For the
         * purposes of these tests we simply delegate to {@code Objects.hashCode}.
         */
        public int computeKeyHashCode(Object key) {
            return Objects.hashCode(key);
        }

        /**
         * Expose value‑hash computation.
         */
        public int computeValueHashCode(Object value) {
            return Objects.hashCode(value);
        }
        // The logical‑single‑key/value helpers are private in CompactMap and are not needed
        // for the current test suite, so they are omitted.
    }

    /* -------------------------------------------------------------------------
     * Helper classes for custom‑object tests.
     * -------------------------------------------------------------------------
     */
    private static final class CustomKey {

        private final String id;

        CustomKey(String id) {
            this.id = id;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof CustomKey) && Objects.equals(id, ((CustomKey) o).id);
        }

        @Override
        public String toString() {
            return "CustomKey{" + id + '}';
        }
    }

    private static final class CustomValue {

        private final int number;

        CustomValue(int number) {
            this.number = number;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(number);
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof CustomValue) && number == ((CustomValue) o).number;
        }

        @Override
        public String toString() {
            return "CustomValue{" + number + '}';
        }
    }

    /**
     * Utility to set the private {@code val} field of a CompactMap instance.
     */
    private static void setInternalVal(CompactMap<?, ?> map, Object newVal) throws Exception {
        Field f = CompactMap.class.getDeclaredField("val");
        f.setAccessible(true);
        f.set(map, newVal);
    }

    private static Stream<Arguments> objectArrayEdgeCases() {
        TestCompactMap<String, Integer> helper = new TestCompactMap<>() {

            @Override
            protected int compactSize() {
                return 10;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }
        };
        // empty array
        Object[] empty = new Object[0];
        int expectedEmpty = 0;
        // {null, null}
        Object[] nullPair = new Object[] { null, null };
        int expectedNullPair = helper.computeKeyHashCode(null) ^ helper.computeValueHashCode(null);
        // {"k", null, null, "v"}
        Object[] mixed = new Object[] { "k", null, null, "v" };
        int expectedMixed = (helper.computeKeyHashCode("k") ^ helper.computeValueHashCode(null)) + (helper.computeKeyHashCode(null) ^ helper.computeValueHashCode("v"));
        // {"a",1,"b",2,"c",3}
        Object[] threePairs = new Object[] { "a", 1, "b", 2, "c", 3 };
        int expectedThreePairs = (helper.computeKeyHashCode("a") ^ helper.computeValueHashCode(1)) + (helper.computeKeyHashCode("b") ^ helper.computeValueHashCode(2)) + (helper.computeKeyHashCode("c") ^ helper.computeValueHashCode(3));
        return Stream.of(Arguments.of(empty, expectedEmpty, "Object[] empty – loop runs zero times, hashCode should be 0"), Arguments.of(nullPair, expectedNullPair, "Object[] {null, null} – both key and value are null, result should be 0"), Arguments.of(mixed, expectedMixed, "Object[] {\"k\",null,null,\"v\"} – mixed null key/value handling"), Arguments.of(threePairs, expectedThreePairs, "Object[] with three key/value pairs – full iteration"));
    }

    /**
     * Empty map – internal state is the sentinel {@code EMPTY_MAP}.
     * Expected hashCode is 0.
     */
    @Test
    void testHashCodeEmpty() {
        TestCompactMap<String, Integer> map = new TestCompactMap<>() {

            @Override
            protected int compactSize() {
                return 3;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "key";
            }
        };
        assertTrue(map.isEmpty(), "Map should be empty");
        assertEquals(0, map.hashCode(), "Empty map must have hashCode 0");
    }

    /**
     * Single entry – the map stores the entry directly (not as an array or backing map).
     * Expected hashCode is {@code computeKeyHashCode(key) ^ computeValueHashCode(value)}.
     */
    @Test
    void testHashCodeSingleEntry() {
        TestCompactMap<String, Integer> map = new TestCompactMap<>() {

            @Override
            protected int compactSize() {
                return 4;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "key";
            }
        };
        String key = "alpha";
        Integer value = 42;
        map.put(key, value);
        int expected = map.computeKeyHashCode(key) ^ map.computeValueHashCode(value);
        assertEquals(1, map.size(), "Map should contain exactly one entry");
        assertEquals(expected, map.hashCode(), "Hash code for single entry is incorrect");
    }

    /**
     * Compact array representation – the internal {@code val} is an {@code Object[]}
     * because the number of entries is between 2 and {@code compactSize()}.
     * Expected hashCode is the sum of {@code computeKeyHashCode(k) ^ computeValueHashCode(v)}
     * for each entry.
     */
    @Test
    void testHashCodeCompactArray() {
        // small size to force array representation
        final int compactSize = 5;
        TestCompactMap<String, Integer> map = new TestCompactMap<>() {

            @Override
            protected int compactSize() {
                return compactSize;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "key";
            }
        };
        // add exactly compactSize entries (still array, because transition to backing map occurs > compactSize)
        for (int i = 0; i < compactSize; i++) {
            map.put("k" + i, i);
        }
        // compute expected hash manually
        int expected = 0;
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            expected += map.computeKeyHashCode(e.getKey()) ^ map.computeValueHashCode(e.getValue());
        }
        assertEquals(compactSize, map.size(), "Map size should equal compactSize");
        assertEquals(expected, map.hashCode(), "Hash code for compact array representation is incorrect");
    }

    /**
     * Backing map representation – when the number of entries exceeds {@code compactSize()},
     * the internal {@code val} becomes a regular {@link Map}. The hashCode should delegate
     * to that map's {@code hashCode()} implementation.
     */
    @Test
    void testHashCodeBackingMap() {
        // small size to trigger backing map quickly
        final int compactSize = 3;
        TestCompactMap<String, Integer> map = new TestCompactMap<>() {

            @Override
            protected int compactSize() {
                return compactSize;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "key";
            }
        };
        // Add more entries than compactSize to force transition to a backing map
        for (int i = 0; i < compactSize + 2; i++) {
            map.put("k" + i, i);
        }
        // Expected hash is the hash code of the underlying map (as defined by Map.hashCode())
        Map<String, Integer> backing = new LinkedHashMap<>(map);
        int expected = backing.hashCode();
        assertTrue(map.size() > compactSize, "Map should have transitioned to backing map");
        assertEquals(expected, map.hashCode(), "Hash code for backing map representation is incorrect");
    }

    /**
     * Object[] representation with two concrete entries.
     * Verifies the first branch (val instanceof Object[]) and the XOR‑sum logic.
     */
    @Test
    void testHashCodeObjectArrayTwoEntries() throws Exception {
        TestCompactMap<String, Integer> map = new TestCompactMap<>() {

            @Override
            protected int compactSize() {
                return 10;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }
        };
        Object[] internal = new Object[] { "k1", 10, "k2", 20 };
        setInternalVal(map, internal);
        int expected = map.computeKeyHashCode("k1") ^ map.computeValueHashCode(10) + map.computeKeyHashCode("k2") ^ map.computeValueHashCode(20);
        assertEquals(expected, map.hashCode(), "Hash code for Object[] with two entries does not match expected XOR‑sum");
    }

    /**
     * Parameterized tests for the various Object[] edge cases described in the JSON.
     */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("objectArrayEdgeCases")
    void testHashCodeObjectArrayEdgeCases(Object[] internalArray, int expected, String description) throws Exception {
        TestCompactMap<String, Integer> map = new TestCompactMap<>() {

            @Override
            protected int compactSize() {
                return 10;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }
        };
        setInternalVal(map, internalArray);
        assertEquals(expected, map.hashCode(), description);
    }

    /**
     * Map representation edge cases.
     */
    @Test
    void testHashCodeMapEmpty() throws Exception {
        TestCompactMap<String, Integer> map = new TestCompactMap<>();
        Map<String, Integer> emptyMap = new HashMap<>();
        setInternalVal(map, emptyMap);
        assertEquals(0, map.hashCode(), "Empty backing map should produce hashCode 0");
    }

    @Test
    void testHashCodeMapTreeMapWithComparator() throws Exception {
        TestCompactMap<String, Integer> map = new TestCompactMap<>();
        TreeMap<String, Integer> treeMap = new TreeMap<>(Comparator.reverseOrder());
        treeMap.put("x", 5);
        treeMap.put("y", 10);
        setInternalVal(map, treeMap);
        assertEquals(treeMap.hashCode(), map.hashCode(), "TreeMap with reverse comparator should delegate hashCode unchanged");
    }

    /**
     * Single‑entry fallback branch – key is non‑null, value is null.
     */
    @Test
    void testHashCodeSingleEntryNullValue() {
        TestCompactMap<String, Integer> map = new TestCompactMap<>() {

            @Override
            protected int compactSize() {
                return 10;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }
        };
        String key = "onlyKey";
        // single entry, value null
        map.put(key, null);
        int expected = map.computeKeyHashCode(key) ^ map.computeValueHashCode(null);
        assertEquals(1, map.size(), "Map should contain exactly one entry");
        assertEquals(expected, map.hashCode(), "Hash code for single entry with null value is incorrect");
    }

    /**
     * Single‑entry fallback branch – key is null, value is non‑null.
     */
    @Test
    void testHashCodeSingleEntryNullKey() {
        TestCompactMap<String, Integer> map = new TestCompactMap<>() {

            @Override
            protected int compactSize() {
                return 10;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }
        };
        Integer value = 123;
        // single entry, key null
        map.put(null, value);
        int expected = map.computeKeyHashCode(null) ^ map.computeValueHashCode(value);
        assertEquals(1, map.size(), "Map should contain exactly one entry");
        assertEquals(expected, map.hashCode(), "Hash code for single entry with null key is incorrect");
    }

    /**
     * Single‑entry fallback branch – custom key/value objects with overridden hashCode().
     */
    @Test
    void testHashCodeSingleEntryCustomObjects() {
        TestCompactMap<CustomKey, CustomValue> map = new TestCompactMap<>() {

            @Override
            protected int compactSize() {
                return 10;
            }

            @Override
            protected Map<CustomKey, CustomValue> getNewMap() {
                return new LinkedHashMap<>();
            }
        };
        CustomKey ck = new CustomKey("ck");
        CustomValue cv = new CustomValue(99);
        map.put(ck, cv);
        // computeKey/ValueHashCode delegate to Objects.hashCode()
        int expected = ck.hashCode() ^ cv.hashCode();
        assertEquals(1, map.size(), "Map should contain exactly one entry");
        assertEquals(expected, map.hashCode(), "Hash code for single entry with custom objects is incorrect");
    }
}
