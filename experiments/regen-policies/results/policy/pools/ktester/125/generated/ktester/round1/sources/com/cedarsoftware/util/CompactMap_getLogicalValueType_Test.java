package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Collections;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CompactMap_getLogicalValueType_Test {

    /**
     * Simple subclass that gives us write‑access to the protected {@code val}
     * field and a public wrapper for the protected {@code getLogicalValueType()}
     * method.
     *
     * Made generic so it can be used with any key/value types while still
     * exposing the protected members we need for the tests.
     */
    private static class TestCompactMap<K, V> extends CompactMap<K, V> {

        /**
         * expose the protected enum for assertions
         */
        public LogicalValueType exposeLogicalValueType() {
            return super.getLogicalValueType();
        }

        /**
         * allow test code to set the internal storage directly
         */
        public void setVal(Object v) {
            this.val = v;
        }
    }

    /**
     * Supplies the arguments for {@link #edgeCases_usingParameterizedTest(Object, CompactMap.LogicalValueType)}.
     */
    private static Stream<Arguments> provideEdgeCaseValues() {
        return Stream.of(// null → OBJECT (falls through to default branch)
        Arguments.of(null, CompactMap.LogicalValueType.OBJECT), // empty Object[] → ARRAY (still an Object[])
        Arguments.of(new Object[0], CompactMap.LogicalValueType.ARRAY), // immutable empty map → MAP
        Arguments.of(Collections.emptyMap(), CompactMap.LogicalValueType.MAP), // Integer value → OBJECT
        Arguments.of(Integer.valueOf(42), CompactMap.LogicalValueType.OBJECT), // Plain Object instance → OBJECT
        Arguments.of(new Object(), CompactMap.LogicalValueType.OBJECT));
    }

    @Test
    void whenValIsEmptyMap_thenLogicalValueTypeIsEMPTY() {
        // A freshly‑created CompactMap is already in the EMPTY state,
        // so we simply instantiate the test subclass without altering its storage.
        TestCompactMap<Object, Object> map = new TestCompactMap<>();
        assertEquals(CompactMap.LogicalValueType.EMPTY, map.exposeLogicalValueType(), "EMPTY sentinel should be reported as EMPTY");
    }

    @Test
    void whenValIsPlainObject_thenLogicalValueTypeIsOBJECT() {
        TestCompactMap<Object, Object> map = new TestCompactMap<>();
        map.setVal("just a string");
        assertEquals(CompactMap.LogicalValueType.OBJECT, map.exposeLogicalValueType(), "Non‑array, non‑map, non‑entry value should be OBJECT");
    }

    @Test
    void whenValIsCompactMapEntry_thenLogicalValueTypeIsENTRY() {
        TestCompactMap<Object, Object> outer = new TestCompactMap<>();
        // CompactMapEntry is a non‑static inner class; it needs an outer instance.
        CompactMap<Object, Object>.CompactMapEntry entry = outer.new CompactMapEntry("key", "value");
        TestCompactMap<Object, Object> map = new TestCompactMap<>();
        map.setVal(entry);
        assertEquals(CompactMap.LogicalValueType.ENTRY, map.exposeLogicalValueType(), "Instance of CompactMapEntry should be reported as ENTRY");
    }

    @Test
    void whenValIsArray_thenLogicalValueTypeIsARRAY() {
        TestCompactMap<Object, Object> map = new TestCompactMap<>();
        Object[] array = new Object[] { "k1", "v1", "k2", "v2" };
        map.setVal(array);
        assertEquals(CompactMap.LogicalValueType.ARRAY, map.exposeLogicalValueType(), "Object[] storage should be reported as ARRAY");
    }

    @Test
    void whenValIsMap_thenLogicalValueTypeIsMAP() {
        TestCompactMap<Object, Object> map = new TestCompactMap<>();
        Map<Object, Object> backing = new HashMap<>();
        backing.put("a", 1);
        map.setVal(backing);
        assertEquals(CompactMap.LogicalValueType.MAP, map.exposeLogicalValueType(), "Backing Map should be reported as MAP");
    }

    @Test
    void logicalValueTypeReflectsRealUsageScenario() {
        // Build a real CompactMap (default configuration) and verify the type
        // after each operation that changes the internal representation.
        TestCompactMap<String, Integer> map = new TestCompactMap<String, Integer>() {

            // force a small compact size so we can trigger the array state quickly
            @Override
            protected int compactSize() {
                return 3;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new HashMap<>();
            }
        };
        // Initially empty
        assertEquals(CompactMap.LogicalValueType.EMPTY, map.exposeLogicalValueType(), "New map should start as EMPTY");
        // Add first entry – should become OBJECT (single value storage)
        map.put("one", 1);
        assertEquals(CompactMap.LogicalValueType.OBJECT, map.exposeLogicalValueType(), "Single entry should be OBJECT");
        // Add second entry – should transition to ARRAY (size <= compactSize)
        map.put("two", 2);
        assertEquals(CompactMap.LogicalValueType.ARRAY, map.exposeLogicalValueType(), "Two entries should be stored in an array");
        // Add third entry – still ARRAY (size == compactSize)
        map.put("three", 3);
        assertEquals(CompactMap.LogicalValueType.ARRAY, map.exposeLogicalValueType(), "Three entries (at compactSize) should still be ARRAY");
        // Add fourth entry – should switch to MAP (size > compactSize)
        map.put("four", 4);
        assertEquals(CompactMap.LogicalValueType.MAP, map.exposeLogicalValueType(), "Exceeding compactSize should switch to MAP");
    }

    /**
     * Parameterised test for edge cases where the expected type is obvious
     * without needing a special outer instance (e.g. null, empty array, empty map,
     * plain Integer, generic Object).
     */
    @ParameterizedTest(name = "[{index}] val={0} → expected={1}")
    @MethodSource("provideEdgeCaseValues")
    void edgeCases_usingParameterizedTest(Object val, CompactMap.LogicalValueType expected) {
        TestCompactMap<Object, Object> map = new TestCompactMap<>();
        map.setVal(val);
        assertEquals(expected, map.exposeLogicalValueType(), () -> "val of type " + (val == null ? "null" : val.getClass().getSimpleName()) + " should be reported as " + expected);
    }

    /**
     * Special case where the internal value is a {@code CompactMapEntry} whose
     * key and value are both {@code null}.  We need an outer instance to create
     * the inner class, therefore this test is separate from the parameterised
     * suite.
     */
    @Test
    void whenValIsCompactMapEntryWithNulls_thenLogicalValueTypeIsENTRY() {
        TestCompactMap<Object, Object> outer = new TestCompactMap<>();
        CompactMap<Object, Object>.CompactMapEntry entry = outer.new CompactMapEntry(null, null);
        TestCompactMap<Object, Object> map = new TestCompactMap<>();
        map.setVal(entry);
        assertEquals(CompactMap.LogicalValueType.ENTRY, map.exposeLogicalValueType(), "CompactMapEntry with null key/value should be reported as ENTRY");
    }
}
