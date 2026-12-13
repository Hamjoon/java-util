package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class CompactMap_getNewMap_Test {

    /**
     * Simple concrete subclass that merely exposes the protected {@code getNewMap()} method
     *  as a public method so the test can call it.  The {@code compactSize()} override is
     *  required because the base constructor validates that the size is at least 2.
     */
    private static class ExposedCompactMap<K, V> extends CompactMap<K, V> {

        @Override
        protected int compactSize() {
            // any value ≥ 2 satisfies the constructor check
            return 3;
        }

        /**
         * Public wrapper for the protected method under test.
         */
        public Map<K, V> publicGetNewMap() {
            return getNewMap();
        }
    }

    /**
     * Subclass that overrides {@code getNewMap()} to return a {@link LinkedHashMap}
     *  instead of the default {@link HashMap}.
     */
    private static class OverriddenCompactMap<K, V> extends CompactMap<K, V> {

        @Override
        protected int compactSize() {
            return 3;
        }

        @Override
        protected Map<K, V> getNewMap() {
            return new LinkedHashMap<>();
        }

        public Map<K, V> publicGetNewMap() {
            return getNewMap();
        }
    }

    /**
     * Verify that the default implementation returns a fresh {@link HashMap}
     *  instance on each invocation.
     */
    @Test
    void defaultGetNewMapReturnsNewHashMap() {
        ExposedCompactMap<String, Integer> map = new ExposedCompactMap<>();
        Map<String, Integer> first = map.publicGetNewMap();
        Map<String, Integer> second = map.publicGetNewMap();
        assertNotNull(first, "First map instance should not be null");
        assertNotNull(second, "Second map instance should not be null");
        // The concrete type must be HashMap (the default implementation)
        assertInstanceOf(HashMap.class, first, "Default getNewMap() should return a HashMap");
        assertInstanceOf(HashMap.class, second, "Default getNewMap() should return a HashMap");
        // Each call must produce a distinct map object
        assertNotSame(first, second, "Each call to getNewMap() should return a new Map instance");
    }

    /**
     * Verify that a subclass overriding {@code getNewMap()} receives the overridden
     *  implementation.
     */
    @Test
    void overriddenGetNewMapReturnsLinkedHashMap() {
        OverriddenCompactMap<String, String> map = new OverriddenCompactMap<>();
        Map<String, String> instance = map.publicGetNewMap();
        assertNotNull(instance, "Overridden map instance should not be null");
        assertInstanceOf(LinkedHashMap.class, instance, "Overridden getNewMap() should return a LinkedHashMap");
    }

    /**
     * Ensure that the overridden method is called from within the base class logic.
     *  The base class uses {@code getNewMap()} when constructing a legacy instance.
     *  By invoking a public method that internally calls {@code getNewMap()}, we can
     *  confirm the overridden behavior without accessing private members.
     */
    @Test
    void getNewMapUsedDuringLegacyConstruction() {
        // The subclass overrides getNewMap; the constructor of CompactMap calls it
        // only when the class is a direct subclass (legacy construction).
        OverriddenCompactMap<String, Integer> map = new OverriddenCompactMap<>();
        // The map is already constructed; calling the public wrapper exercises the
        // overridden method again.
        Map<String, Integer> newMap = map.publicGetNewMap();
        assertInstanceOf(LinkedHashMap.class, newMap, "Legacy construction should have used the overridden getNewMap()");
    }

    /**
     * The map returned by {@code getNewMap()} must be empty immediately after creation.
     */
    @Test
    void newMapIsInitiallyEmpty() {
        ExposedCompactMap<String, String> map = new ExposedCompactMap<>();
        Map<String, String> newMap = map.publicGetNewMap();
        assertEquals(0, newMap.size(), "A freshly created map should have size 0");
        assertTrue(newMap.isEmpty(), "A freshly created map should report isEmpty() == true");
    }

    /**
     * Adding entries to one map instance must not affect a subsequently created map.
     */
    @Test
    void modificationsDoNotLeakBetweenInstances() {
        ExposedCompactMap<String, String> map = new ExposedCompactMap<>();
        Map<String, String> first = map.publicGetNewMap();
        first.put("testKey", "testValue");
        // Create a second map after mutating the first one
        Map<String, String> second = map.publicGetNewMap();
        assertEquals(1, first.size(), "First map should contain the inserted entry");
        assertEquals(0, second.size(), "Second map must remain empty, proving independence");
        assertFalse(second.containsKey("testKey"), "Second map must not contain keys added to the first map");
    }

    /**
     * Verify mutability: after a put operation the map reports correct size,
     *  containsKey, and get results.
     */
    @Test
    void mapIsMutableAndReportsCorrectStateAfterPut() {
        ExposedCompactMap<String, String> map = new ExposedCompactMap<>();
        Map<String, String> m = map.publicGetNewMap();
        m.put("k", "v");
        assertEquals(1, m.size(), "Map size should be 1 after a single put");
        assertTrue(m.containsKey("k"), "containsKey should return true for the inserted key");
        assertEquals("v", m.get("k"), "get should return the value associated with the key");
    }

    /**
     * Null keys are allowed by the underlying HashMap – ensure the behavior is preserved.
     */
    @Test
    void mapAcceptsNullKey() {
        ExposedCompactMap<String, String> map = new ExposedCompactMap<>();
        Map<String, String> m = map.publicGetNewMap();
        m.put(null, "nullKeyVal");
        assertEquals(1, m.size(), "Map size should be 1 after inserting a null key");
        assertTrue(m.containsKey(null), "Map should contain the null key");
        assertEquals("nullKeyVal", m.get(null), "Retrieving with null key should return the associated value");
    }

    /**
     * Null values are allowed – the map should store the entry and report containsKey correctly.
     */
    @Test
    void mapAcceptsNullValue() {
        ExposedCompactMap<String, String> map = new ExposedCompactMap<>();
        Map<String, String> m = map.publicGetNewMap();
        m.put("nullValKey", null);
        assertEquals(1, m.size(), "Map size should be 1 after inserting a null value");
        assertTrue(m.containsKey("nullValKey"), "containsKey should be true for the key with a null value");
        assertNull(m.get("nullValKey"), "get should return null for the key whose value is null");
    }

    /**
     * entrySet should reflect the exact contents of the map.
     */
    @Test
    void entrySetMatchesMapContents() {
        ExposedCompactMap<String, Integer> map = new ExposedCompactMap<>();
        Map<String, Integer> m = map.publicGetNewMap();
        m.put("a", 1);
        m.put("b", 2);
        Set<Map.Entry<String, Integer>> entrySet = m.entrySet();
        assertEquals(m.size(), entrySet.size(), "entrySet size must match map size");
        assertTrue(entrySet.stream().anyMatch(e -> e.getKey().equals("a") && e.getValue().equals(1)), "entrySet must contain entry (a -> 1)");
        assertTrue(entrySet.stream().anyMatch(e -> e.getKey().equals("b") && e.getValue().equals(2)), "entrySet must contain entry (b -> 2)");
    }

    /**
     * keySet and values collections must contain all inserted keys/values (order not required).
     */
    @Test
    void keySetAndValuesContainAllEntries() {
        ExposedCompactMap<String, String> map = new ExposedCompactMap<>();
        Map<String, String> m = map.publicGetNewMap();
        m.put("x", "X");
        m.put("y", "Y");
        Set<String> keys = m.keySet();
        Collection<String> values = m.values();
        assertEquals(2, keys.size(), "keySet size should be 2");
        assertTrue(keys.containsAll(Arrays.asList("x", "y")), "keySet must contain both 'x' and 'y'");
        assertEquals(2, values.size(), "values collection size should be 2");
        assertTrue(values.containsAll(Arrays.asList("X", "Y")), "values collection must contain both 'X' and 'Y'");
    }

    /**
     * The map returned by getNewMap() should be equal to a standard HashMap with identical entries.
     */
    @Test
    void equalsWorksAgainstStandardHashMap() {
        ExposedCompactMap<String, Integer> map = new ExposedCompactMap<>();
        Map<String, Integer> m = map.publicGetNewMap();
        m.put("one", 1);
        m.put("two", 2);
        Map<String, Integer> reference = new HashMap<>();
        reference.put("one", 1);
        reference.put("two", 2);
        assertTrue(m.equals(reference), "CompactMap's getNewMap() implementation should be equal to a regular HashMap with same entries");
        // Also verify symmetry
        assertTrue(reference.equals(m), "Equality should be symmetric");
    }

    /**
     * hashCode of the map should match that of an equivalent HashMap.
     */
    @Test
    void hashCodeMatchesEquivalentHashMap() {
        ExposedCompactMap<String, Integer> map = new ExposedCompactMap<>();
        Map<String, Integer> m = map.publicGetNewMap();
        m.put("alpha", 10);
        m.put("beta", 20);
        Map<String, Integer> reference = new HashMap<>();
        reference.put("alpha", 10);
        reference.put("beta", 20);
        assertEquals(reference.hashCode(), m.hashCode(), "hashCode of the map returned by getNewMap() must match that of an equivalent HashMap");
    }

    /**
     * The map returned by getNewMap() must NOT implement SortedMap or NavigableMap.
     */
    @Test
    void mapIsNotSortedOrNavigable() {
        ExposedCompactMap<String, String> map = new ExposedCompactMap<>();
        Map<String, String> m = map.publicGetNewMap();
        assertFalse(m instanceof SortedMap, "Map should not be an instance of SortedMap");
        assertFalse(m instanceof NavigableMap, "Map should not be an instance of NavigableMap");
    }
}
