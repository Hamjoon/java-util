package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;

@ExtendWith(MockitoExtension.class)
class MapUtilities_mapOf_7_Test {

    /* ---------- Key equality with different instances ---------- */
    private static final class Key {

        private final int id;

        Key(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof Key) && ((Key) o).id == this.id;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }

        @Override
        public String toString() {
            return "Key(" + id + ')';
        }
    }

    static Stream<Arguments> standardBehaviorProvider() {
        return Stream.of(Arguments.of("A", 1, "B", 2, "C", 3, "D", 4, "E", 5, "F", 6));
    }

    static Stream<Arguments> immutabilityOperationsProvider() {
        return Stream.of(Arguments.of("put", (Executable) () -> MapUtilities.mapOf("A", 1, "B", 2, "C", 3, "D", 4, "E", 5, "F", 6).put("X", 99)), Arguments.of("remove", (Executable) () -> MapUtilities.mapOf("A", 1, "B", 2, "C", 3, "D", 4, "E", 5, "F", 6).remove("A")), Arguments.of("clear", (Executable) () -> MapUtilities.mapOf("A", 1, "B", 2, "C", 3, "D", 4, "E", 5, "F", 6).clear()), Arguments.of("putAll", (Executable) () -> MapUtilities.mapOf("A", 1, "B", 2, "C", 3, "D", 4, "E", 5, "F", 6).putAll(Collections.singletonMap("X", 99))), Arguments.of("replace(key, newValue)", (Executable) () -> MapUtilities.mapOf("A", 1, "B", 2, "C", 3, "D", 4, "E", 5, "F", 6).replace("A", 99)), Arguments.of("replace(key, oldValue, newValue)", (Executable) () -> MapUtilities.mapOf("A", 1, "B", 2, "C", 3, "D", 4, "E", 5, "F", 6).replace("A", 1, 99)), Arguments.of("replaceAll", (Executable) () -> MapUtilities.mapOf("A", 1, "B", 2, "C", 3, "D", 4, "E", 5, "F", 6).replaceAll((k, v) -> v)), Arguments.of("compute", (Executable) () -> MapUtilities.mapOf("A", 1, "B", 2, "C", 3, "D", 4, "E", 5, "F", 6).compute("A", (k, v) -> v)), Arguments.of("computeIfAbsent", (Executable) () -> MapUtilities.mapOf("A", 1, "B", 2, "C", 3, "D", 4, "E", 5, "F", 6).computeIfAbsent("X", k -> 99)), Arguments.of("computeIfPresent", (Executable) () -> MapUtilities.mapOf("A", 1, "B", 2, "C", 3, "D", 4, "E", 5, "F", 6).computeIfPresent("A", (k, v) -> v)), Arguments.of("merge", (Executable) () -> MapUtilities.mapOf("A", 1, "B", 2, "C", 3, "D", 4, "E", 5, "F", 6).merge("A", 99, (oldV, newV) -> oldV)), Arguments.of("putIfAbsent", (Executable) () -> MapUtilities.mapOf("A", 1, "B", 2, "C", 3, "D", 4, "E", 5, "F", 6).putIfAbsent("X", 99)));
    }

    @Test
    void testMapOfCreatesCorrectMap() {
        // GIVEN
        String k1 = "one";
        Integer v1 = 1;
        String k2 = "two";
        Integer v2 = 2;
        String k3 = "three";
        Integer v3 = 3;
        String k4 = "four";
        Integer v4 = 4;
        String k5 = "five";
        Integer v5 = 5;
        String k6 = "six";
        Integer v6 = 6;
        // WHEN
        Map<String, Integer> result = MapUtilities.mapOf(k1, v1, k2, v2, k3, v3, k4, v4, k5, v5, k6, v6);
        // THEN
        assertEquals(6, result.size(), "Map should contain exactly six entries");
        assertEquals(v1, result.get(k1));
        assertEquals(v2, result.get(k2));
        assertEquals(v3, result.get(k3));
        assertEquals(v4, result.get(k4));
        assertEquals(v5, result.get(k5));
        assertEquals(v6, result.get(k6));
    }

    @Test
    void testMapIsUnmodifiable() {
        // GIVEN
        Map<String, Integer> map = MapUtilities.mapOf("a", 1, "b", 2, "c", 3, "d", 4, "e", 5, "f", 6);
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> map.put("g", 7), "Attempting to modify the returned map should throw UnsupportedOperationException");
        assertThrows(UnsupportedOperationException.class, () -> map.remove("a"), "Attempting to remove from the returned map should throw UnsupportedOperationException");
        assertThrows(UnsupportedOperationException.class, () -> map.clear(), "Attempting to clear the returned map should throw UnsupportedOperationException");
    }

    @Test
    void testInsertionOrderPreserved() {
        // GIVEN
        String k1 = "first";
        String k2 = "second";
        String k3 = "third";
        String k4 = "fourth";
        String k5 = "fifth";
        String k6 = "sixth";
        // WHEN
        Map<String, Integer> map = MapUtilities.mapOf(k1, 1, k2, 2, k3, 3, k4, 4, k5, 5, k6, 6);
        // THEN
        List<String> expectedOrder = List.of(k1, k2, k3, k4, k5, k6);
        List<String> actualOrder = new ArrayList<>(map.keySet());
        assertEquals(expectedOrder, actualOrder, "The map should preserve insertion order (LinkedHashMap semantics)");
    }

    @Test
    void testNullKeyAndValueAllowed() {
        // GIVEN
        String key = null;
        String value = null;
        // WHEN
        Map<String, String> map = MapUtilities.mapOf(key, "val1", "k2", value, "k3", "v3", "k4", "v4", "k5", "v5", "k6", "v6");
        // THEN
        assertTrue(map.containsKey(null), "Map should contain the null key");
        assertEquals("val1", map.get(null));
        assertEquals(value, map.get("k2"));
    }

    /* ---------- Standard behavior ---------- */
    @ParameterizedTest(name = "[{index}] Standard behavior")
    @MethodSource("standardBehaviorProvider")
    void testStandardBehavior(String k1, Integer v1, String k2, Integer v2, String k3, Integer v3, String k4, Integer v4, String k5, Integer v5, String k6, Integer v6) {
        Map<String, Integer> map = MapUtilities.mapOf(k1, v1, k2, v2, k3, v3, k4, v4, k5, v5, k6, v6);
        assertEquals(6, map.size(), "Map should contain six entries");
        assertEquals(v1, map.get(k1));
        assertEquals(v2, map.get(k2));
        assertEquals(v3, map.get(k3));
        assertEquals(v4, map.get(k4));
        assertEquals(v5, map.get(k5));
        assertEquals(v6, map.get(k6));
        // insertion order
        List<String> expected = List.of(k1, k2, k3, k4, k5, k6);
        assertEquals(expected, new ArrayList<>(map.keySet()));
    }

    /* ---------- Null handling (first pair null) ---------- */
    @Test
    void testNullHandlingFirstPair() {
        Map<String, String> map = MapUtilities.mapOf(null, null, "key2", "val2", "key3", "val3", "key4", "val4", "key5", "val5", "key6", "val6");
        assertEquals(6, map.size());
        assertTrue(map.containsKey(null));
        assertNull(map.get(null));
        assertEquals("val2", map.get("key2"));
    }

    /* ---------- Duplicate keys ---------- */
    @Test
    void testDuplicateKeyOverwrites() {
        Map<String, Integer> map = MapUtilities.mapOf("dup", 1, "B", 2, "dup", 3, "D", 4, "E", 5, "F", 6);
        // later value (3) overwrites earlier (1)
        assertEquals(5, map.size());
        assertEquals(3, map.get("dup"));
        // order: first occurrence of "dup" stays at position 0
        List<String> expectedOrder = List.of("dup", "B", "D", "E", "F");
        assertEquals(expectedOrder, new ArrayList<>(map.keySet()));
    }

    /* ---------- All null entries ---------- */
    @Test
    void testAllNullEntriesCollapseToSingle() {
        Map<String, String> map = MapUtilities.mapOf(null, null, null, null, null, null, null, null, null, null, null, null);
        // only one null key allowed, later entries overwrite earlier ones
        assertEquals(1, map.size());
        assertTrue(map.containsKey(null));
        assertNull(map.get(null));
    }

    /* ---------- Duplicate null key with later non‑null value ---------- */
    @Test
    void testDuplicateNullKeyLaterValueOverrides() {
        Map<String, Integer> map = MapUtilities.mapOf(null, 1, "A", 2, null, 3, "B", 4, "C", 5, "D", 6);
        assertEquals(5, map.size());
        // later value wins
        assertEquals(3, map.get(null));
        List<String> expectedOrder = List.of(null, "A", "B", "C", "D");
        assertEquals(expectedOrder, new ArrayList<>(map.keySet()));
    }

    @Test
    void testKeyEqualityDifferentInstances() {
        Key k1 = new Key(1);
        // equal to k1
        Key k3 = new Key(1);
        Map<Object, String> map = MapUtilities.mapOf(k1, "one", "B", "2", k3, "uno", "D", "4", "E", "5", "F", "6");
        // later entry overwrites earlier because keys are equal
        assertEquals(5, map.size());
        assertEquals("uno", map.get(k1));
        // order: first occurrence of the logical key stays at position 0
        List<Object> expectedOrder = List.of(k1, "B", "D", "E", "F");
        assertEquals(expectedOrder, new ArrayList<>(map.keySet()));
        assertEquals("2", map.get("B"));
        assertEquals("4", map.get("D"));
        assertEquals("5", map.get("E"));
        assertEquals("6", map.get("F"));
    }

    /* ---------- Immutability enforcement (basic mutating ops) ---------- */
    @ParameterizedTest(name = "[{index}] Immutability – {0}")
    @MethodSource("immutabilityOperationsProvider")
    void testImmutabilityEnforcement(String operationDescription, Executable mutatingCall) {
        Map<String, Integer> map = MapUtilities.mapOf("A", 1, "B", 2, "C", 3, "D", 4, "E", 5, "F", 6);
        assertThrows(UnsupportedOperationException.class, mutatingCall, "Operation '" + operationDescription + "' must throw UnsupportedOperationException");
    }

    /* ---------- EntrySet removal ---------- */
    @Test
    void testEntrySetRemovalUnsupported() {
        Map<String, Integer> map = MapUtilities.mapOf("A", 1, "B", 2, "C", 3, "D", 4, "E", 5, "F", 6);
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        assertThrows(UnsupportedOperationException.class, () -> entrySet.remove(entrySet.iterator().next()), "Removing via entrySet.remove should throw UnsupportedOperationException");
    }

    /* ---------- EntrySet iterator remove ---------- */
    @Test
    void testEntrySetIteratorRemoveUnsupported() {
        Map<String, Integer> map = MapUtilities.mapOf("A", 1, "B", 2, "C", 3, "D", 4, "E", 5, "F", 6);
        Iterator<Map.Entry<String, Integer>> it = map.entrySet().iterator();
        assertTrue(it.hasNext());
        // advance to first entry
        it.next();
        assertThrows(UnsupportedOperationException.class, it::remove, "Iterator.remove on entrySet should throw UnsupportedOperationException");
    }

    /* ---------- Entry value mutation via setValue ---------- */
    @Test
    void testEntrySetEntrySetValueUnsupported() {
        Map<String, Integer> map = MapUtilities.mapOf("A", 1, "B", 2, "C", 3, "D", 4, "E", 5, "F", 6);
        Map.Entry<String, Integer> entry = map.entrySet().iterator().next();
        assertThrows(UnsupportedOperationException.class, () -> entry.setValue(99), "Map.Entry.setValue on an unmodifiable map must throw UnsupportedOperationException");
    }

    /* ---------- KeySet removal ---------- */
    @Test
    void testKeySetRemovalUnsupported() {
        Map<String, Integer> map = MapUtilities.mapOf("A", 1, "B", 2, "C", 3, "D", 4, "E", 5, "F", 6);
        Set<String> keySet = map.keySet();
        assertThrows(UnsupportedOperationException.class, () -> keySet.remove("A"), "keySet.remove must throw UnsupportedOperationException");
    }

    /* ---------- Values collection removal ---------- */
    @Test
    void testValuesRemovalUnsupported() {
        Map<String, Integer> map = MapUtilities.mapOf("A", 1, "B", 2, "C", 3, "D", 4, "E", 5, "F", 6);
        Collection<Integer> values = map.values();
        assertThrows(UnsupportedOperationException.class, () -> values.remove(1), "values.remove must throw UnsupportedOperationException");
    }
}
