package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.CompactMap.Builder;
import com.cedarsoftware.util.CompactMap.LogicalValueType;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CompactLinkedMapTest {

    /*** Helper to invoke protected methods via reflection ***/
    private static Object invokeProtected(Object target, String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    @Test
    public void testEmptyMapBehavior() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        assertTrue("Map should be empty", map.isEmpty());
        assertEquals("Size should be 0", 0, map.size());
        assertNull("Getting any key returns null", map.get("any"));
        assertFalse("containsKey on empty map", map.containsKey("any"));
        assertFalse("containsValue on empty map", map.containsValue(1));
    }

    @Test
    public void testPutAndGetPreservesInsertionOrder() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put("first", "1");
        map.put("second", "2");
        map.put("third", "3");

        // Verify order via keySet iterator
        Iterator<String> keyIter = map.keySet().iterator();
        assertEquals("first", keyIter.next());
        assertEquals("second", keyIter.next());
        assertEquals("third", keyIter.next());
        assertFalse(keyIter.hasNext());

        // Verify order via entrySet iterator
        Iterator<Map.Entry<String, String>> entryIter = map.entrySet().iterator();
        Map.Entry<String, String> e1 = entryIter.next();
        assertEquals("first", e1.getKey());
        assertEquals("1", e1.getValue());
        Map.Entry<String, String> e2 = entryIter.next();
        assertEquals("second", e2.getKey());
        assertEquals("2", e2.getValue());
        Map.Entry<String, String> e3 = entryIter.next();
        assertEquals("third", e3.getKey());
        assertEquals("3", e3.getValue());
        assertFalse(entryIter.hasNext());
    }

    @Test
    public void testOverwriteExistingKey() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put("key", "old");
        assertEquals("old", map.get("key"));
        map.put("key", "new");
        assertEquals("new", map.get("key"));
        assertEquals(1, map.size());

        // order should still contain the single key only once
        Iterator<String> it = map.keySet().iterator();
        assertEquals("key", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testNullKeyAndValueSupport() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put(null, "nullKey");
        map.put("nullValue", null);
        assertEquals("nullKey", map.get(null));
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));

        assertEquals(2, map.size());

        // remove null key
        map.remove(null);
        assertFalse(map.containsKey(null));
        assertEquals(1, map.size());
    }

    @Test
    public void testRemoveAndClear() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        assertEquals(Integer.valueOf(2), map.remove("b"));
        assertFalse(map.containsKey("b"));
        assertEquals(2, map.size());

        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testPutAllCopiesAllEntries() {
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("x", 10);
        source.put("y", 20);
        source.put("z", 30);

        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.putAll(source);
        assertEquals(3, map.size());
        assertEquals(Integer.valueOf(10), map.get("x"));
        assertEquals(Integer.valueOf(20), map.get("y"));
        assertEquals(Integer.valueOf(30), map.get("z"));
    }

    @Test
    public void testMinusCreatesNewMapWithoutKey() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put("keep", "yes");
        map.put("remove", "no");
        Map<String, String> result = map.minus("remove");

        // original map unchanged
        assertTrue(map.containsKey("remove"));
        // result map does not contain the removed key
        assertFalse(result.containsKey("remove"));
        assertTrue(result.containsKey("keep"));
        assertEquals(1, result.size());
    }

    @Test
    public void testPlusCreatesNewMapWithAdditionalEntry() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("one", 1);
        Map<String, Integer> result = map.plus("two");

        // 'plus' adds a key with a null value (per CompactMap contract)
        assertTrue(result.containsKey("one"));
        assertTrue(result.containsKey("two"));
        assertEquals(Integer.valueOf(1), result.get("one"));
        assertNull(result.get("two"));
        assertEquals(2, result.size());

        // original map unchanged
        assertFalse(map.containsKey("two"));
    }

    @Test
    public void testEqualsAndHashCode() {
        CompactLinkedMap<String, String> map1 = new CompactLinkedMap<>();
        CompactLinkedMap<String, String> map2 = new CompactLinkedMap<>();

        map1.put("a", "A");
        map1.put("b", "B");

        map2.put("a", "A");
        map2.put("b", "B");

        assertEquals(map1, map2);
        assertEquals(map1.hashCode(), map2.hashCode());

        // change order – LinkedHashMap preserves order, but equals is order‑independent for Map
        CompactLinkedMap<String, String> map3 = new CompactLinkedMap<>();
        map3.put("b", "B");
        map3.put("a", "A");
        assertEquals(map1, map3);
    }

    @Test
    public void testToStringContainsEntries() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("one", 1);
        map.put("two", 2);
        String s = map.toString();
        assertThat(s, allOf(containsString("one=1"), containsString("two=2")));
        // The string should start with a brace and end with a brace (standard Map toString)
        assertTrue(s.startsWith("{"));
        assertTrue(s.endsWith("}"));
    }

    @Test
    public void testLogicalValueTypeIsNotNull() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        LogicalValueType type = map.getLogicalValueType();
        assertNotNull("LogicalValueType should never be null", type);
    }

    @Test
    public void testIsCaseInsensitiveReturnsFalse() throws Exception {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        Boolean result = (Boolean) invokeProtected(map, "isCaseInsensitive", new Class<?>[0]);
        assertFalse("CompactLinkedMap must be case‑sensitive", result);
    }

    @Test
    public void testComputeKeyAndValueHashCodes() throws Exception {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        int keyHash = (int) invokeProtected(map, "computeKeyHashCode", new Class<?>[]{Object.class}, "myKey");
        int valueHash = (int) invokeProtected(map, "computeValueHashCode", new Class<?>[]{Object.class}, "myValue");

        // Should be consistent with Object.hashCode (null yields 0)
        assertEquals("myKey".hashCode(), keyHash);
        assertEquals("myValue".hashCode(), valueHash);
        assertEquals(0, invokeProtected(map, "computeKeyHashCode", new Class<?>[]{Object.class}, (Object) null));
        assertEquals(0, invokeProtected(map, "computeValueHashCode", new Class<?>[]{Object.class}, (Object) null));
    }

    @Test
    public void testGetSingleValueKeyWhenOnlyOneEntry() throws Exception {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("only", 42);
        String key = (String) invokeProtected(map, "getSingleValueKey", new Class<?>[0]);
        assertEquals("only", key);
    }

    @Test
    public void testGetSingleValueKeyWhenEmptyOrMultiple() throws Exception {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        // empty map – should return null
        assertNull(invokeProtected(map, "getSingleValueKey", new Class<?>[0]));

        map.put("first", 1);
        map.put("second", 2);
        // more than one entry – should return null
        assertNull(invokeProtected(map, "getSingleValueKey", new Class<?>[0]));
    }

    @Test
    public void testConfigAndWithConfig() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        Map<String, Object> cfg = map.getConfig();

        // The config map should contain known keys (e.g., COMPACT_SIZE)
        assertTrue(cfg.containsKey(CompactMap.COMPACT_SIZE));
        assertTrue(cfg.containsKey(CompactMap.CASE_SENSITIVE));
        assertTrue(cfg.containsKey(CompactMap.ORDERING));

        // Change a config value via withConfig and verify the new map reflects it
        Map<String, Object> newCfg = new HashMap<>(cfg);
        newCfg.put(CompactMap.CASE_SENSITIVE, Boolean.TRUE);
        CompactLinkedMap<String, String> newMap = (CompactLinkedMap<String, String>) map.withConfig(newCfg);

        // The original map's config remains unchanged
        assertEquals(Boolean.FALSE, map.getConfig().get(CompactMap.CASE_SENSITIVE));

        // The new map reports the changed config
        assertEquals(Boolean.TRUE, newMap.getConfig().get(CompactMap.CASE_SENSITIVE));
    }

    @Test
    public void testBuilderCreatesMapWithProvidedEntries() {
        Builder<String, Integer> builder = CompactMap.builder();
        CompactLinkedMap<String, Integer> map = builder.put("a", 1).put("b", 2).build(CompactLinkedMap::new);

        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));
    }

    @Test
    public void testCompactSizeBoundaryBehaviour() {
        // Use the default compact size defined by CompactMap
        int compactSize = CompactMap.DEFAULT_COMPACT_SIZE;
        CompactLinkedMap<Integer, String> map = new CompactLinkedMap<>();

        // Fill exactly to the compact size – the internal representation should still work
        for (int i = 0; i < compactSize; i++) {
            map.put(i, "v" + i);
        }
        assertEquals(compactSize, map.size());

        // Add one more entry to force the map to switch to the LinkedHashMap representation
        map.put(compactSize, "extra");
        assertEquals(compactSize + 1, map.size());

        // Verify order is still preserved after the switch
        int expectedKey = 0;
        for (Integer key : map.keySet()) {
            assertEquals(Integer.valueOf(expectedKey), key);
            expectedKey++;
        }
    }
}
