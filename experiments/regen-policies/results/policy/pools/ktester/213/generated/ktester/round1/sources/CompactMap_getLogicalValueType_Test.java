package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import java.util.AbstractMap;
import java.util.TreeMap;

@DisplayName("CompactMap#getLogicalValueType() tests")
class CompactMap_getLogicalValueType_Test {

    /**
     * Simple concrete subclass that exposes the protected {@code val} field for test setup.
     */
    private static class TestCompactMap<K, V> extends CompactMap<K, V> {

        @Override
        protected int compactSize() {
            // small size – enough for the tests that need array vs map transitions
            return 5;
        }

        @Override
        protected Map<K, V> getNewMap() {
            return new HashMap<>();
        }

        @Override
        protected String getOrdering() {
            return "unordered";
        }

        /**
         * Returns the special key used for the single‑value optimisation.
         * The original method in {@link CompactMap} is declared to return {@code K},
         * so we must honour that contract here.
         */
        @Override
        @SuppressWarnings("unchecked")
        protected K getSingleValueKey() {
            // In all of our tests the key type is {@code String}, so this cast is safe.
            return (K) "id";
        }

        /**
         * Allows the test to inject a specific internal representation.
         */
        public void setVal(Object v) {
            this.val = v;
        }
    }

    @Test
    @DisplayName("Empty map returns LogicalValueType.EMPTY")
    void testLogicalValueTypeEmpty() {
        TestCompactMap<String, Object> map = new TestCompactMap<>();
        // By default a new CompactMap has val == EMPTY_MAP
        assertEquals(CompactMap.LogicalValueType.EMPTY, map.getLogicalValueType(), "Empty map should report EMPTY logical value type");
    }

    @Test
    @DisplayName("Object stored directly returns LogicalValueType.OBJECT")
    void testLogicalValueTypeObject() {
        TestCompactMap<String, Object> map = new TestCompactMap<>();
        map.setVal("just a plain object");
        assertEquals(CompactMap.LogicalValueType.OBJECT, map.getLogicalValueType(), "Direct object storage should be reported as OBJECT");
    }

    @Test
    @DisplayName("Single CompactMapEntry returns LogicalValueType.ENTRY")
    void testLogicalValueTypeEntry() {
        TestCompactMap<String, String> map = new TestCompactMap<>();
        // Create an entry via the inner class; needs an outer instance
        CompactMap<String, String>.CompactMapEntry entry = map.new CompactMapEntry("key", "value");
        map.setVal(entry);
        assertEquals(CompactMap.LogicalValueType.ENTRY, map.getLogicalValueType(), "A CompactMapEntry should be reported as ENTRY");
    }

    @Test
    @DisplayName("Array storage returns LogicalValueType.ARRAY")
    void testLogicalValueTypeArray() {
        TestCompactMap<String, Object> map = new TestCompactMap<>();
        // Simulate the compact array representation (keys and values interleaved)
        Object[] array = new Object[] { "k1", 1, "k2", 2 };
        map.setVal(array);
        assertEquals(CompactMap.LogicalValueType.ARRAY, map.getLogicalValueType(), "Object[] storage should be reported as ARRAY");
    }

    @Test
    @DisplayName("Backing Map storage returns LogicalValueType.MAP")
    void testLogicalValueTypeMap() {
        TestCompactMap<String, Integer> map = new TestCompactMap<>();
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 1);
        backing.put("b", 2);
        map.setVal(backing);
        assertEquals(CompactMap.LogicalValueType.MAP, map.getLogicalValueType(), "Backing Map storage should be reported as MAP");
    }

    @Test
    @DisplayName("Null internal value is treated as OBJECT")
    void testLogicalValueTypeNull() {
        TestCompactMap<String, Object> map = new TestCompactMap<>();
        // explicitly set internal value to null
        map.setVal(null);
        assertEquals(CompactMap.LogicalValueType.OBJECT, map.getLogicalValueType(), "null internal value should fall through to OBJECT");
    }

    @Test
    @DisplayName("Primitive array (int[]) is not an Object[] → OBJECT")
    void testLogicalValueTypePrimitiveArray() {
        TestCompactMap<String, Object> map = new TestCompactMap<>();
        // primitive int array
        map.setVal(new int[] { 1, 2, 3 });
        assertEquals(CompactMap.LogicalValueType.OBJECT, map.getLogicalValueType(), "Primitive arrays are not instance of Object[] and should be OBJECT");
    }

    @Test
    @DisplayName("Subclass of Map (TreeMap) is recognized as MAP")
    void testLogicalValueTypeTreeMapSubclass() {
        TestCompactMap<String, Integer> map = new TestCompactMap<>();
        TreeMap<String, Integer> treeMap = new TreeMap<>();
        treeMap.put("x", 10);
        map.setVal(treeMap);
        assertEquals(CompactMap.LogicalValueType.MAP, map.getLogicalValueType(), "A TreeMap (subclass of Map) should be reported as MAP");
    }

    @Test
    @DisplayName("Single put via public API results in ENTRY logical type")
    void testLogicalValueTypeAfterSinglePut() {
        // Use the real public API – no direct manipulation of 'val'
        TestCompactMap<String, Integer> map = new TestCompactMap<>();
        map.put("onlyKey", 42);
        assertEquals(CompactMap.LogicalValueType.ENTRY, map.getLogicalValueType(), "After a single put, internal state should be ENTRY");
    }

    @Test
    @DisplayName("Multiple puts via public API results in MAP logical type")
    void testLogicalValueTypeAfterMultiplePuts() {
        TestCompactMap<String, Integer> map = new TestCompactMap<>();
        map.put("first", 1);
        // second insertion forces transition to backing Map
        map.put("second", 2);
        assertEquals(CompactMap.LogicalValueType.MAP, map.getLogicalValueType(), "After two puts, internal state should be MAP");
    }

    @Test
    @DisplayName("Standard AbstractMap.SimpleEntry is treated as OBJECT")
    void testLogicalValueTypeStandardSimpleEntry() {
        TestCompactMap<String, String> map = new TestCompactMap<>();
        // AbstractMap.SimpleEntry is NOT the inner CompactMapEntry
        AbstractMap.SimpleEntry<String, String> simpleEntry = new AbstractMap.SimpleEntry<>("k", "v");
        map.setVal(simpleEntry);
        assertEquals(CompactMap.LogicalValueType.OBJECT, map.getLogicalValueType(), "A plain SimpleEntry should be considered OBJECT");
    }
}
