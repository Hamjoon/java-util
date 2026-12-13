package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

class CompactMap_hashCode_Test {

    /**
     * A CompactMap that uses a very small compactSize so we can force the internal Map representation.
     */
    private static class SmallCompactMap<K, V> extends CompactMap<K, V> {

        @Override
        protected int compactSize() {
            // after 2 entries the implementation switches to a Map
            return 2;
        }
    }

    /**
     * A key whose {@code hashCode()} method deliberately throws a
     * {@link RuntimeException}. The exception should propagate out of
     * {@code CompactMap#hashCode()}.
     */
    private static final class FaultyKey {

        @Override
        public int hashCode() {
            throw new RuntimeException("faulty key hashCode");
        }
    }

    /**
     * A value whose {@code hashCode()} method deliberately throws a
     * {@link RuntimeException}. The exception should propagate out of
     * {@code CompactMap#hashCode()}.
     */
    private static final class FaultyValue {

        @Override
        public int hashCode() {
            throw new RuntimeException("faulty value hashCode");
        }
    }

    /**
     * Helper that reproduces the hash‑code algorithm used by CompactMap.
     */
    private static <K, V> int expectedHashCode(Map<K, V> map) {
        int h = 0;
        for (Map.Entry<K, V> e : map.entrySet()) {
            h += Objects.hashCode(e.getKey()) ^ Objects.hashCode(e.getValue());
        }
        return h;
    }

    @Test
    void emptyMapHashCode_isZero() {
        CompactMap<String, Integer> map = new CompactMap<>();
        assertEquals(0, map.hashCode(), "Empty CompactMap should have hashCode 0");
    }

    @Test
    void singleEntryHashCode_matchesExpected() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        int expected = Objects.hashCode("one") ^ Objects.hashCode(1);
        assertEquals(expected, map.hashCode(), "CompactMap with a single entry should return the XOR of key and value hash codes");
    }

    @Test
    void multipleEntriesHashCode_matchesExpected() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 10);
        map.put("b", 20);
        // still below default compactSize (80)
        map.put("c", 30);
        // compute expected using the same algorithm – each pair is XOR‑ed first,
        // then the results are summed.
        int expected = (Objects.hashCode("a") ^ Objects.hashCode(10)) + (Objects.hashCode("b") ^ Objects.hashCode(20)) + (Objects.hashCode("c") ^ Objects.hashCode(30));
        assertEquals(expected, map.hashCode(), "CompactMap with several entries should sum the XORs of each key/value pair");
    }

    @Test
    void largeMapDelegatesToUnderlyingMapHashCode() {
        // Using the subclass with compactSize = 2 forces a backing Map after 3 entries.
        SmallCompactMap<String, Integer> map = new SmallCompactMap<>();
        map.put("x", 100);
        map.put("y", 200);
        // now internal representation is a regular Map
        map.put("z", 300);
        // The underlying Map's hashCode should be identical to CompactMap's hashCode.
        int expected = expectedHashCode(map);
        assertEquals(expected, map.hashCode(), "When CompactMap switches to a backing Map, hashCode should delegate to that Map");
    }

    @Test
    void constructorFromOtherMap_hasSameHashCode() {
        Map<String, Integer> source = new HashMap<>();
        source.put("alpha", 1);
        source.put("beta", 2);
        source.put("gamma", 3);
        CompactMap<String, Integer> map = new CompactMap<>(source);
        assertEquals(expectedHashCode(source), map.hashCode(), "CompactMap created from another map should produce the same hashCode");
    }

    /**
     * Verify that an odd‑length internal Object[] causes an
     * {@link ArrayIndexOutOfBoundsException} when {@code hashCode()} iterates
     * over the array with a step of two.
     */
    @Test
    void hashCode_malformedObjectArray_throwsArrayIndexOutOfBounds() throws Exception {
        CompactMap<String, String> map = new CompactMap<>();
        // Build an odd‑length array: ["k1", "v1", "orphanKey"]
        Object[] malformed = new Object[] { "k1", "v1", "orphanKey" };
        // Inject the malformed array into the private 'val' field via reflection.
        Field valField = CompactMap.class.getDeclaredField("val");
        valField.setAccessible(true);
        valField.set(map, malformed);
        // The call should throw ArrayIndexOutOfBoundsException.
        assertThrows(ArrayIndexOutOfBoundsException.class, map::hashCode, "hashCode() should throw ArrayIndexOutOfBoundsException for odd‑length internal array");
    }

    @Test
    void hashCode_keyHashCodeThrows_propagatesException() throws Exception {
        CompactMap<Object, String> map = new CompactMap<>();
        FaultyKey badKey = new FaultyKey();
        Object[] entries = new Object[] { badKey, "value" };
        // Inject the array directly.
        Field valField = CompactMap.class.getDeclaredField("val");
        valField.setAccessible(true);
        valField.set(map, entries);
        // Expect the same RuntimeException to bubble up.
        RuntimeException thrown = assertThrows(RuntimeException.class, map::hashCode, "hashCode() should propagate exception thrown by key.hashCode()");
        assertEquals("faulty key hashCode", thrown.getMessage());
    }

    @Test
    void hashCode_valueHashCodeThrows_propagatesException() throws Exception {
        CompactMap<String, Object> map = new CompactMap<>();
        FaultyValue badValue = new FaultyValue();
        Object[] entries = new Object[] { "key", badValue };
        // Inject the array directly.
        Field valField = CompactMap.class.getDeclaredField("val");
        valField.setAccessible(true);
        valField.set(map, entries);
        // Expect the same RuntimeException to bubble up.
        RuntimeException thrown = assertThrows(RuntimeException.class, map::hashCode, "hashCode() should propagate exception thrown by value.hashCode()");
        assertEquals("faulty value hashCode", thrown.getMessage());
    }

    /**
     * A Map implementation whose {@code hashCode()} throws a
     * {@link RuntimeException}. When {@code CompactMap#hashCode()} detects that
     * {@code val} is a Map, it should delegate directly and the exception must
     * propagate.
     */
    @Test
    void hashCode_underlyingMapHashCodeThrows_propagatesException() throws Exception {
        // Create a Map that deliberately throws from its hashCode().
        Map<Object, Object> throwingMap = new HashMap<>() {

            @Override
            public int hashCode() {
                throw new RuntimeException("map hashCode fail");
            }
        };
        CompactMap<Object, Object> map = new CompactMap<>();
        // Inject the throwing map into the private 'val' field.
        Field valField = CompactMap.class.getDeclaredField("val");
        valField.setAccessible(true);
        valField.set(map, throwingMap);
        // The exception should propagate.
        RuntimeException thrown = assertThrows(RuntimeException.class, map::hashCode, "hashCode() should propagate exception thrown by underlying map.hashCode()");
        assertEquals("map hashCode fail", thrown.getMessage());
    }

    /**
     * Verify that a single‑entry map where the key is {@code null} still
     * computes the hash code as {@code 0 ^ Objects.hashCode(value)}.
     */
    @Test
    void hashCode_singleEntry_nullKey() {
        CompactMap<String, Integer> map = new CompactMap<>();
        // single entry, key is null
        map.put(null, 42);
        int expected = 0 ^ Objects.hashCode(42);
        assertEquals(expected, map.hashCode(), "Single entry with null key should hash as 0 XOR value hash");
    }

    /**
     * Verify that a single‑entry map where the value is {@code null} still
     * computes the hash code as {@code Objects.hashCode(key) ^ 0}.
     */
    @Test
    void hashCode_singleEntry_nullValue() {
        CompactMap<String, Integer> map = new CompactMap<>();
        // single entry, value is null
        map.put("answer", null);
        int expected = Objects.hashCode("answer") ^ 0;
        assertEquals(expected, map.hashCode(), "Single entry with null value should hash as key hash XOR 0");
    }
}
