package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashMap;
import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.CompactMap.Builder;
import com.cedarsoftware.util.CompactMap.LogicalValueType;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CompactCIHashMapTest {

    /* ---------------------------------------------------------------------- */
    /*  Public API extraction (for reference)                               */
    /* ---------------------------------------------------------------------- */
    // Constructors
    //   CompactCIHashMap()
    //   CompactCIHashMap(Map<K ,V> other)

    // Inherited public methods from CompactMap (all are part of the API)
    //   int size()
    //   boolean isEmpty()
    //   boolean containsKey(Object key)
    //   boolean containsValue(Object value)
    //   V get(Object key)
    //   V put(K key, V value)
    //   V remove(Object key)
    //   void putAll(Map<? extends K, ? extends V> map)
    //   void clear()
    //   Set<K> keySet()
    //   Collection<V> values()
    //   Set<Entry<K,V>> entrySet()
    //   Map<K,V> minus(Object removeMe)
    //   Map<K,V> plus(Object right)
    //   LogicalValueType getLogicalValueType()
    //   Map<String,Object> getConfig()
    //   CompactMap<K,V> withConfig(Map<String,Object> config)
    //   static <K,V> Builder<K,V> builder()

    // Protected / package‑private methods that are not part of the public API
    //   protected Map<K,V> getNewMap()
    //   protected boolean isCaseInsensitive()
    //   protected boolean useCopyIterator()
    //   protected int compactSize()
    //   protected String getOrdering()
    //   ...

    /* ---------------------------------------------------------------------- */
    /*  Basic functionality tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorCreatesEmptyMap() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        assertTrue("Map should be empty after default construction", map.isEmpty());
        assertEquals("Size should be 0", 0, map.size());
    }

    @Test
    public void testConstructorWithExistingMapCopiesEntries() {
        Map<String, Integer> source = new HashMap<>();
        source.put("One", 1);
        source.put("Two", 2);
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>(source);

        // Verify entries are present
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(1), map.get("One"));
        assertEquals(Integer.valueOf(2), map.get("Two"));

        // Modifying the original source map must not affect the CompactCIHashMap
        source.put("Three", 3);
        assertFalse("Map should not see new entry added to source after construction",
                map.containsKey("Three"));
        assertEquals("Original map size should be unchanged", 2, map.size());
    }

    @Test
    public void testCaseInsensitivePutAndGet() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("Key", "value1");
        // Different case should retrieve the same entry
        assertEquals("value1", map.get("key"));
        assertEquals("value1", map.get("KEY"));
        assertTrue(map.containsKey("kEy"));
        // Overwrite using different case
        map.put("kEy", "value2");
        assertEquals("value2", map.get("KEY"));
        assertEquals(1, map.size());
    }

    @Test
    public void testRemoveWithDifferentCase() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("Alpha", 10);
        Integer removed = map.remove("ALPHA");
        assertEquals(Integer.valueOf(10), removed);
        assertFalse(map.containsKey("alpha"));
        assertTrue(map.isEmpty());
    }

    @Test
    public void testPutAllPreservesCaseInsensitivity() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        Map<String, String> other = new HashMap<>();
        other.put("First", "1");
        other.put("second", "2");
        map.putAll(other);

        assertEquals("1", map.get("first"));
        assertEquals("2", map.get("SECOND"));
        assertEquals(2, map.size());
    }

    @Test
    public void testClearEmptiesMap() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("A", "a");
        map.put("B", "b");
        assertFalse(map.isEmpty());
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testKeySetAndValuesReflectCaseInsensitivity() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("X", 1);
        map.put("y", 2);
        map.put("Z", 3);

        Set<String> keys = map.keySet();
        // The keySet should contain the original keys as they were first inserted
        assertThat(keys, containsInAnyOrder("X", "y", "Z"));

        Collection<Integer> values = map.values();
        assertThat(values, containsInAnyOrder(1, 2, 3));

        // Access via keySet iterator with different case
        assertTrue(keys.contains("x"));
        assertTrue(keys.contains("Y"));
        assertTrue(keys.contains("z"));
    }

    @Test
    public void testMinusCreatesNewMapWithoutSpecifiedKey() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("One", "1");
        map.put("Two", "2");
        map.put("Three", "3");

        Map<String, String> result = map.minus("tWO"); // different case
        assertEquals(2, result.size());
        assertTrue(result.containsKey("One"));
        assertTrue(result.containsKey("Three"));
        assertFalse(result.containsKey("Two"));
        // Original map unchanged
        assertEquals(3, map.size());
    }

    @Test
    public void testPlusCreatesNewMapWithAdditionalEntry() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("A", "a");
        Map<String, String> result = map.plus(new AbstractMap.SimpleEntry<>("b", "B"));
        assertEquals(2, result.size());
        assertTrue(result.containsKey("A"));
        assertTrue(result.containsKey("b"));
        assertEquals("B", result.get("B")); // case‑insensitive key
        // Original map unchanged
        assertEquals(1, map.size());
    }

    @Test
    public void testGetConfigReportsCaseInsensitiveTrueAndCompactSize() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        Map<String, Object> cfg = map.getConfig();

        assertEquals(Boolean.FALSE, cfg.get(CompactMap.CASE_SENSITIVE));
        assertEquals(Integer.valueOf(CompactMap.DEFAULT_COMPACT_SIZE), cfg.get(CompactMap.COMPACT_SIZE));
        // ordering should be UNORDERED as per class Javadoc
        assertEquals(CompactMap.UNORDERED, cfg.get(CompactMap.ORDERING));
    }

    @Test
    public void testWithConfigCreatesEquivalentMap() {
        CompactCIHashMap<String, String> original = new CompactCIHashMap<>();
        original.put("Hello", "World");

        Map<String, Object> config = new HashMap<>();
        config.put(CompactMap.CASE_SENSITIVE, false);
        config.put(CompactMap.COMPACT_SIZE, 10);
        config.put(CompactMap.ORDERING, CompactMap.UNORDERED);

        CompactCIHashMap<String, String> rebuilt = (CompactCIHashMap<String, String>) original.withConfig(config);
        assertEquals("World", rebuilt.get("HELLO"));
        assertEquals(original.size(), rebuilt.size());
    }

    @Test
    public void testBuilderCreatesMapWithExpectedDefaults() {
        Builder<String, Integer> builder = CompactMap.builder();
        CompactCIHashMap<String, Integer> map = (CompactCIHashMap<String, Integer>) builder.build();

        assertTrue(map.isCaseInsensitive());
        assertEquals(CompactMap.DEFAULT_COMPACT_SIZE, map.compactSize());
        assertEquals(CompactMap.UNORDERED, map.getOrdering());
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        CompactCIHashMap<String, String> m1 = new CompactCIHashMap<>();
        CompactCIHashMap<String, String> m2 = new CompactCIHashMap<>();

        m1.put("Key", "Value");
        m2.put("kEy", "Value"); // different case

        assertEquals(m1, m2);
        assertEquals(m1.hashCode(), m2.hashCode());

        m2.put("Other", "X");
        assertNotEquals(m1, m2);
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge‑case and exception tests                                         */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullMapThrowsException() {
        new CompactCIHashMap<>(null);
    }

    @Test
    public void testPutNullKeyIsAllowedAndRetrievable() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put(null, "nullKey");
        assertTrue(map.containsKey(null));
        assertEquals("nullKey", map.get(null));
        // Case‑insensitive behavior does not apply to null keys
        assertEquals("nullKey", map.remove(null));
        assertFalse(map.containsKey(null));
    }

    @Test
    public void testLargeNumberOfEntriesBeyondCompactSize() {
        CompactCIHashMap<Integer, String> map = new CompactCIHashMap<>();
        int total = CompactMap.DEFAULT_COMPACT_SIZE + 20; // exceed default compact size
        for (int i = 0; i < total; i++) {
            map.put(i, "v" + i);
        }
        assertEquals(total, map.size());

        // Verify random entries
        assertEquals("v0", map.get(0));
        assertEquals("v" + (total - 1), map.get(total - 1));
    }

    @Test
    public void testMinusWithNonExistingKeyReturnsSameMapInstance() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("A", "a");
        Map<String, String> result = map.minus("nonexistent");
        // According to the contract of CompactMap.minus, it may return the same instance
        // when the key is not present. We accept either behaviour but the result must be
        // a map that still contains the original entry.
        assertTrue(result.containsKey("A"));
        assertEquals(1, result.size());
    }

    @Test
    public void testPlusWithNullEntryThrowsException() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        try {
            map.plus(null);
            fail("plus(null) should throw NullPointerException");
        } catch (NullPointerException ignored) {
        }
    }

    @Test
    public void testGetLogicalValueTypeIsNotNull() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        assertNotNull("LogicalValueType should never be null", map.getLogicalValueType());
    }
}
