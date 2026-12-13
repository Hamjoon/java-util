package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map.Entry;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class MapUtilities_mapOf_3_Test {

    /**
     * Simple key class with a readable toString for debugging.
     */
    private static final class DummyKey {

        private final String name;

        DummyKey(String name) {
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof DummyKey) && Objects.equals(name, ((DummyKey) o).name);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(name);
        }

        @Override
        public String toString() {
            return "DummyKey(" + name + ')';
        }
    }

    /**
     * Simple value class with a readable toString for debugging.
     */
    private static final class DummyValue {

        private final int id;

        DummyValue(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof DummyValue) && id == ((DummyValue) o).id;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }

        @Override
        public String toString() {
            return "DummyValue(" + id + ')';
        }
    }

    /**
     * Key whose hashCode() deliberately throws an exception.
     */
    private static final class BadHashKey {

        @Override
        public int hashCode() {
            throw new RuntimeException("BadHashKey.hashCode() failure");
        }

        @Override
        public boolean equals(Object o) {
            return false;
        }
    }

    /**
     * Key whose equals() deliberately throws an exception.
     */
    private static final class BadEqualsKey {

        @Override
        public int hashCode() {
            return 42;
        }

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("BadEqualsKey.equals() failure");
        }
    }

    /**
     * Two distinct keys that share the same hashCode but are not equal.
     */
    private static final class SameHashKey {

        private final String id;

        SameHashKey(String id) {
            this.id = id;
        }

        // constant hash
        @Override
        public int hashCode() {
            return 12345;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof SameHashKey) && Objects.equals(id, ((SameHashKey) o).id);
        }

        @Override
        public String toString() {
            return "SameHashKey(" + id + ')';
        }
    }

    /**
     * Functional interface for a mutating map operation.
     */
    @FunctionalInterface
    private interface MutatingOperation {

        void apply(Map<String, Integer> map);
    }

    /**
     * Supplies all mutating operations that should be prohibited.
     */
    private static Stream<Arguments> mutatingOperations() {
        return Stream.of(Arguments.of("remove(key) should be unsupported", (MutatingOperation) m -> m.remove("a")), Arguments.of("clear() should be unsupported", (MutatingOperation) Map::clear), Arguments.of("putAll() should be unsupported", (MutatingOperation) m -> m.putAll(Map.of("c", 3))), Arguments.of("replace(key, value) should be unsupported", (MutatingOperation) m -> m.replace("a", 99)), Arguments.of("compute() should be unsupported", (MutatingOperation) m -> m.compute("a", (k, v) -> 42)), Arguments.of("computeIfAbsent() should be unsupported", (MutatingOperation) m -> m.computeIfAbsent("c", k -> 5)), Arguments.of("merge() should be unsupported", (MutatingOperation) m -> m.merge("a", 10, Integer::sum)), Arguments.of("replaceAll() should be unsupported", (MutatingOperation) m -> m.replaceAll((k, v) -> v + 1)));
    }

    @Test
    void mapOfCreatesMapWithTwoEntries() {
        Map<String, Integer> result = MapUtilities.mapOf("first", 1, "second", 2);
        assertEquals(2, result.size(), "Map should contain exactly two entries");
        assertEquals(1, result.get("first"));
        assertEquals(2, result.get("second"));
    }

    @Test
    void mapOfPreservesInsertionOrder() {
        Map<String, Integer> result = MapUtilities.mapOf("alpha", 10, "beta", 20);
        Iterator<Map.Entry<String, Integer>> it = result.entrySet().iterator();
        Map.Entry<String, Integer> first = it.next();
        Map.Entry<String, Integer> second = it.next();
        assertEquals("alpha", first.getKey());
        assertEquals(10, first.getValue());
        assertEquals("beta", second.getKey());
        assertEquals(20, second.getValue());
    }

    @Test
    void mapOfReturnsUnmodifiableMap() {
        Map<String, Integer> result = MapUtilities.mapOf("k1", 100, "k2", 200);
        assertThrows(UnsupportedOperationException.class, () -> result.put("k3", 300), "Map should be unmodifiable");
        assertThrows(UnsupportedOperationException.class, () -> result.remove("k1"), "Map should be unmodifiable");
    }

    @Test
    void mapOfAllowsNullKeyAndValue() {
        Map<String, String> result = MapUtilities.mapOf(null, "value1", "key2", null);
        assertEquals(2, result.size());
        assertTrue(result.containsKey(null));
        assertEquals("value1", result.get(null));
        assertTrue(result.containsKey("key2"));
        assertNull(result.get("key2"));
    }

    @Test
    void mapOfResultIsUnmodifiableImplementation() {
        Map<String, Integer> result = MapUtilities.mapOf("a", 1, "b", 2);
        // The concrete class name for an unmodifiable map created via Collections.unmodifiableMap
        // typically contains "UnmodifiableMap". This check is defensive and does not rely on internal APIs.
        assertTrue(result.getClass().getName().contains("UnmodifiableMap"), "Resulting map should be an unmodifiable wrapper");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void basicFunctionality() {
        Map<String, String> map = MapUtilities.mapOf("firstKey", "firstValue", "secondKey", "secondValue");
        assertEquals(2, map.size(), "Map should contain exactly two entries");
        // order preservation (LinkedHashMap)
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        Map.Entry<String, String> e1 = it.next();
        Map.Entry<String, String> e2 = it.next();
        assertEquals("firstKey", e1.getKey());
        assertEquals("firstValue", e1.getValue());
        assertEquals("secondKey", e2.getKey());
        assertEquals("secondValue", e2.getValue());
        // unmodifiable wrapper check
        assertTrue(map.getClass().getName().contains("UnmodifiableMap"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nullHandling() {
        Map<String, String> map = MapUtilities.mapOf(null, "valueForNullKey", "nonNullKey", null);
        assertEquals(2, map.size());
        assertTrue(map.containsKey(null));
        assertEquals("valueForNullKey", map.get(null));
        assertTrue(map.containsKey("nonNullKey"));
        assertNull(map.get("nonNullKey"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void duplicateKeyHandling() {
        Map<String, String> map = MapUtilities.mapOf("duplicateKey", "firstValue", "duplicateKey", "secondValue");
        assertEquals(1, map.size(), "Duplicate key should result in a single entry");
        assertEquals("secondValue", map.get("duplicateKey"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void orderPreservationWithDuplicateOverwrite() {
        Map<String, String> map = MapUtilities.mapOf("firstKey", "firstValue", "firstKey", "secondValue");
        assertEquals(1, map.size());
        assertEquals("secondValue", map.get("firstKey"));
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        Map.Entry<String, String> entry = it.next();
        assertEquals("firstKey", entry.getKey());
        assertEquals("secondValue", entry.getValue());
        assertFalse(it.hasNext(), "Only one entry should be present after overwrite");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void allNullParameters() {
        Map<String, String> map = MapUtilities.mapOf(null, null, null, null);
        assertEquals(1, map.size());
        assertTrue(map.containsKey(null));
        assertNull(map.get(null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void customObjectKeysAndValues() {
        DummyKey k1 = new DummyKey("A");
        DummyValue v1 = new DummyValue(1);
        DummyKey k2 = new DummyKey("B");
        DummyValue v2 = new DummyValue(2);
        Map<DummyKey, DummyValue> map = MapUtilities.mapOf(k1, v1, k2, v2);
        assertEquals(2, map.size());
        assertSame(v1, map.get(k1));
        assertSame(v2, map.get(k2));
        // order check
        Iterator<Map.Entry<DummyKey, DummyValue>> it = map.entrySet().iterator();
        Map.Entry<DummyKey, DummyValue> e1 = it.next();
        Map.Entry<DummyKey, DummyValue> e2 = it.next();
        assertEquals(k1, e1.getKey());
        assertEquals(v1, e1.getValue());
        assertEquals(k2, e2.getKey());
        assertEquals(v2, e2.getValue());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void immutabilityViaEntrySetIteratorRemoval() {
        Map<String, Integer> map = MapUtilities.mapOf("k1", 1, "k2", 2);
        Iterator<Map.Entry<String, Integer>> it = map.entrySet().iterator();
        // advance to first entry
        it.next();
        assertThrows(UnsupportedOperationException.class, it::remove, "Iterator.remove() must not be supported on an unmodifiable map");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void sizeContainsKeyAndContainsValueChecks() {
        Map<String, String> map = MapUtilities.mapOf("alpha", "A", "beta", "B");
        assertEquals(2, map.size());
        assertTrue(map.containsKey("alpha"));
        assertTrue(map.containsKey("beta"));
        assertTrue(map.containsValue("A"));
        assertTrue(map.containsValue("B"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void equalityAndHashCodeSemantics() {
        Map<String, String> map = MapUtilities.mapOf("x", "1", "y", "2");
        Map<String, String> reference = Map.of("x", "1", "y", "2");
        assertEquals(reference, map, "Map should be equal to a standard immutable map with same entries");
        assertEquals(reference.hashCode(), map.hashCode(), "Hash codes should match for maps with identical entries");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void keyObjectsWithSameHashCodeButNotEqual() {
        SameHashKey k1 = new SameHashKey("first");
        SameHashKey k2 = new SameHashKey("second");
        Map<SameHashKey, String> map = MapUtilities.mapOf(k1, "value1", k2, "value2");
        assertEquals(2, map.size());
        assertEquals("value1", map.get(k1));
        assertEquals("value2", map.get(k2));
        // order preservation
        Iterator<Map.Entry<SameHashKey, String>> it = map.entrySet().iterator();
        Map.Entry<SameHashKey, String> e1 = it.next();
        Map.Entry<SameHashKey, String> e2 = it.next();
        assertEquals(k1, e1.getKey());
        assertEquals("value1", e1.getValue());
        assertEquals(k2, e2.getKey());
        assertEquals("value2", e2.getValue());
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("mutatingOperations")
    void unsupportedMutatingOperations(String description, MutatingOperation op) {
        Map<String, Integer> map = MapUtilities.mapOf("a", 1, "b", 2);
        assertThrows(UnsupportedOperationException.class, () -> op.apply(map), description);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void exceptionPropagationFromKeyHashCode() {
        BadHashKey badKey = new BadHashKey();
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> MapUtilities.mapOf(badKey, "val1", "normalKey", "val2"), "Exception from BadHashKey.hashCode() should propagate");
        assertTrue(thrown.getMessage().contains("BadHashKey.hashCode"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void exceptionPropagationFromKeyEquals() {
        BadEqualsKey badEqualsKey = new BadEqualsKey();
        // The second key triggers equals() when the map tries to detect duplicate.
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> MapUtilities.mapOf("normalKey", "val1", badEqualsKey, "val2"), "Exception from BadEqualsKey.equals() should propagate");
        assertTrue(thrown.getMessage().contains("BadEqualsKey.equals"));
    }
}