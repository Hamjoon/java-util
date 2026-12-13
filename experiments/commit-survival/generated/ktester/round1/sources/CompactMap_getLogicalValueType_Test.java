package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CompactMap_getLogicalValueType_Test {

    /**
     * Subclass that lets us control the single‑value key and the compact size.
     * All other behaviour (e.g., {@code getNewMap()}) is inherited from
     * {@link CompactMap}.
     */
    private static class TestCompactMap<K, V> extends CompactMap<K, V> {

        private final K singleKey;

        private final int compactSize;

        TestCompactMap(K singleKey, int compactSize) {
            this.singleKey = singleKey;
            this.compactSize = compactSize;
        }

        @Override
        protected K getSingleValueKey() {
            return singleKey;
        }

        @Override
        protected int compactSize() {
            return compactSize;
        }

        // Use the default map implementation (HashMap) for the MAP case.
        @Override
        protected Map<K, V> getNewMap() {
            return super.getNewMap();
        }
    }

    /**
     * Subclass that lets us control the single‑value key while using the default
     * {@code compactSize()} (80).  All other behaviour is inherited from
     * {@link CompactMap}.
     */
    private static class DefaultTestCompactMap<K, V> extends CompactMap<K, V> {

        private final K singleKey;

        DefaultTestCompactMap(K singleKey) {
            this.singleKey = singleKey;
        }

        @Override
        protected K getSingleValueKey() {
            return singleKey;
        }

        // Use the default map implementation (HashMap) for the MAP case.
        @Override
        protected Map<K, V> getNewMap() {
            return super.getNewMap();
        }
    }

    /**
     * Subclass that forces a very small {@code compactSize()} (2) so that the
     * map will switch to a {@code Map} after three entries.  The single‑value key
     * is still configurable.
     */
    private static class SmallTestCompactMap<K, V> extends CompactMap<K, V> {

        private final K singleKey;

        SmallTestCompactMap(K singleKey) {
            this.singleKey = singleKey;
        }

        @Override
        protected K getSingleValueKey() {
            return singleKey;
        }

        @Override
        protected int compactSize() {
            // must be >= 2 – satisfies the constructor check
            return 2;
        }

        @Override
        protected Map<K, V> getNewMap() {
            return super.getNewMap();
        }
    }

    /**
     * Helper that uses reflection to call the protected getLogicalValueType()
     */
    private static Enum<?> getLogicalValueType(CompactMap<?, ?> map) throws Exception {
        Method m = CompactMap.class.getDeclaredMethod("getLogicalValueType");
        m.setAccessible(true);
        return (Enum<?>) m.invoke(map);
    }

    @Test
    void emptyMapReturnsEMPTY() throws Exception {
        CompactMap<String, String> map = new CompactMap<>();
        Enum<?> type = getLogicalValueType(map);
        assertEquals("EMPTY", type.name(), "A newly created CompactMap should report LogicalValueType.EMPTY");
    }

    @Test
    void singleEntryWithMatchingSingleKeyReturnsOBJECT() throws Exception {
        // The map is configured so that the single‑value key is "single".
        DefaultTestCompactMap<String, String> map = new DefaultTestCompactMap<>("single");
        // matches the singleKey
        map.put("single", "value");
        Enum<?> type = getLogicalValueType(map);
        assertEquals("OBJECT", type.name(), "When the only entry's key matches getSingleValueKey(), the type should be OBJECT");
    }

    @Test
    void singleEntryWithNonMatchingKeyReturnsENTRY() throws Exception {
        DefaultTestCompactMap<String, String> map = new DefaultTestCompactMap<>("single");
        // does NOT match the singleKey
        map.put("other", "value");
        Enum<?> type = getLogicalValueType(map);
        assertEquals("ENTRY", type.name(), "When the only entry's key differs from getSingleValueKey(), the type should be ENTRY");
    }

    @Test
    void twoEntriesStayInArrayAndReturnARRAY() throws Exception {
        // compactSize is large enough (default 80) that 2 entries stay in the internal array.
        DefaultTestCompactMap<String, String> map = new DefaultTestCompactMap<>("single");
        map.put("k1", "v1");
        map.put("k2", "v2");
        Enum<?> type = getLogicalValueType(map);
        assertEquals("ARRAY", type.name(), "Two entries under compactSize should be stored in an array and report ARRAY");
    }

    @Test
    void manyEntriesExceedCompactSizeAndReturnMAP() throws Exception {
        // Force compactSize to a small number (2) so that > compactSize triggers a Map.
        SmallTestCompactMap<String, String> map = new SmallTestCompactMap<>("single");
        map.put("k1", "v1");
        map.put("k2", "v2");
        // size now 3 > compactSize (2)
        map.put("k3", "v3");
        Enum<?> type = getLogicalValueType(map);
        assertEquals("MAP", type.name(), "When the number of entries exceeds compactSize, the internal representation switches to a Map");
    }

    @ParameterizedTest(name = "[{index}] key={0} expected={1}")
    @CsvSource({ // key, expected logical type name
    // matches getSingleValueKey()
    // does not match
    "'single', OBJECT", "'different', ENTRY" })
    void singleEntryKeyVariations(String key, String expected) throws Exception {
        DefaultTestCompactMap<String, String> map = new DefaultTestCompactMap<>("single");
        map.put(key, "value");
        Enum<?> type = getLogicalValueType(map);
        assertEquals(expected, type.name(), () -> "Key '" + key + "' should result in LogicalValueType." + expected);
    }
}
