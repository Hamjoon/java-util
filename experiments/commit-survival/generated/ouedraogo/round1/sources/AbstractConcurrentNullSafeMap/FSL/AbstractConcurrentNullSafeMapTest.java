package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.*;
import java.util.function.*;

public class AbstractConcurrentNullSafeMapTest {

    /** Simple concrete implementation using a ConcurrentHashMap as the internal storage. */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {
        TestMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    @Test
    public void testPutAndGetWithNulls() {
        TestMap map = new TestMap();

        // null key, non‑null value
        assertNull(map.put(null, "v1"));
        assertEquals("v1", map.get(null));

        // non‑null key, null value
        assertNull(map.put("k1", null));
        assertNull(map.get("k1"));

        // replace existing mapping
        assertEquals("v1", map.put(null, "v2"));
        assertEquals("v2", map.get(null));
    }

    @Test
    public void testContainsKeyAndContainsValue() {
        TestMap map = new TestMap();
        map.put(null, "val");
        map.put("k", null);

        assertTrue(map.containsKey(null));
        assertTrue(map.containsKey("k"));
        assertTrue(map.containsValue(null));
        assertTrue(map.containsValue("val"));
        assertFalse(map.containsKey("missing"));
        assertFalse(map.containsValue("missing"));
    }

    @Test
    public void testSizeAndIsEmpty() {
        TestMap map = new TestMap();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        map.put("a", "1");
        map.put(null, null);
        assertFalse(map.isEmpty());
        assertEquals(2, map.size());
    }

    @Test
    public void testRemove() {
        TestMap map = new TestMap();
        map.put(null, "v");
        map.put("k", null);

        assertEquals("v", map.remove(null));
        assertNull(map.get(null));
        assertNull(map.remove("k"));
        assertFalse(map.containsKey("k"));
    }

    @Test
    public void testPutAllAndClear() {
        TestMap map = new TestMap();
        Map<String, String> src = new HashMap<>();
        src.put(null, "nullKey");
        src.put("nullVal", null);
        src.put("both", "bothVal");

        map.putAll(src);
        assertEquals(3, map.size());
        assertEquals("nullKey", map.get(null));
        assertNull(map.get("nullVal"));
        assertEquals("bothVal", map.get("both"));

        map.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    public void testGetOrDefault() {
        TestMap map = new TestMap();
        map.put("present", "yes");
        assertEquals("yes", map.getOrDefault("present", "no"));
        assertEquals("no", map.getOrDefault("absent", "no"));
        assertEquals("defaultNull", map.getOrDefault(null, "defaultNull"));
    }

    @Test
    public void testPutIfAbsent() {
        TestMap map = new TestMap();
        map.put("a", "1");
        assertEquals("1", map.putIfAbsent("a", "2"));
        assertEquals("1", map.get("a"));

        assertNull(map.putIfAbsent("b", "2"));
        assertEquals("2", map.get("b"));
    }

    @Test
    public void testRemoveKeyValue() {
        TestMap map = new TestMap();
        map.put("k", "v");
        map.put(null, null);

        assertTrue(map.remove("k", "v"));
        assertFalse(map.remove(null, "notNull"));
        assertTrue(map.remove(null, null));
        assertFalse(map.containsKey("k"));
        assertFalse(map.containsKey(null));
    }

    @Test
    public void testReplaceThreeArg() {
        TestMap map = new TestMap();
        map.put("k", "old");
        map.put(null, null);

        assertTrue(map.replace("k", "old", "new"));
        assertEquals("new", map.get("k"));

        assertFalse(map.replace("k", "old", "new2"));
        assertEquals("new", map.get("k"));

        assertFalse(map.replace(null, "notNull", "x"));
        assertTrue(map.replace(null, null, "x"));
        assertEquals("x", map.get(null));
    }

    @Test
    public void testReplaceTwoArg() {
        TestMap map = new TestMap();
        map.put("k", "v1");
        assertEquals("v1", map.replace("k", "v2"));
        assertEquals("v2", map.get("k"));

        assertNull(map.replace("missing", "any"));
    }

    @Test
    public void testComputeIfAbsent() {
        TestMap map = new TestMap();

        // key absent, mapping returns non‑null
        String result = map.computeIfAbsent("k", k -> "computed");
        assertEquals("computed", result);
        assertEquals("computed", map.get("k"));

        // key present with non‑null value -> mapping not called
        Function<String, String> shouldNotBeCalled = Mockito.mock(Function.class);
        String same = map.computeIfAbsent("k", shouldNotBeCalled);
        assertEquals("computed", same);
        Mockito.verifyZeroInteractions(shouldNotBeCalled);

        // key present with null value -> compute
        map.put("nullKey", null);
        String computedNull = map.computeIfAbsent("nullKey", k -> "nowNotNull");
        assertEquals("nowNotNull", computedNull);
        assertEquals("nowNotNull", map.get("nullKey"));

        // mapping returns null -> entry removed
        map.put("removeMe", null);
        String nullResult = map.computeIfAbsent("removeMe", k -> null);
        assertNull(nullResult);
        assertFalse(map.containsKey("removeMe"));
    }

    @Test
    public void testCompute() {
        TestMap map = new TestMap();
        map.put("k", "1");

        // increment numeric string
        String newVal = map.compute("k", (k, v) -> v == null ? "0" : String.valueOf(Integer.parseInt(v) + 1));
        assertEquals("2", newVal);
        assertEquals("2", map.get("k"));

        // compute returning null removes entry
        String removed = map.compute("k", (k, v) -> null);
        assertNull(removed);
        assertFalse(map.containsKey("k"));
    }

    @Test
    public void testMerge() {
        TestMap map = new TestMap();

        // merge into empty map
        String merged = map.merge("k", "v1", (oldV, newV) -> oldV + newV);
        assertEquals("v1", merged);
        assertEquals("v1", map.get("k"));

        // merge when key exists
        String merged2 = map.merge("k", "v2", (oldV, newV) -> oldV + "+" + newV);
        assertEquals("v1+v2", merged2);
        assertEquals("v1+v2", map.get("k"));

        // merge where remapping returns null removes entry
        map.merge("k", "any", (oldV, newV) -> null);
        assertFalse(map.containsKey("k"));
    }

    @Test
    public void testValuesCollection() {
        TestMap map = new TestMap();
        map.put("a", "1");
        map.put(null, null);
        Collection<String> values = map.values();

        assertEquals(2, values.size());
        assertTrue(values.contains("1"));
        assertTrue(values.contains(null));

        Iterator<String> it = values.iterator();
        Set<String> seen = new HashSet<>();
        while (it.hasNext()) {
            seen.add(it.next());
        }
        assertThat(seen, containsInAnyOrder("1", null));

        values.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    public void testKeySet() {
        TestMap map = new TestMap();
        map.put("x", "1");
        map.put(null, "nullKey");
        Set<String> keys = map.keySet();

        assertEquals(2, keys.size());
        assertTrue(keys.contains("x"));
        assertTrue(keys.contains(null));

        assertTrue(keys.remove("x"));
        assertFalse(map.containsKey("x"));
        assertTrue(keys.remove(null));
        assertFalse(map.containsKey(null));

        keys.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    public void testEntrySet() {
        TestMap map = new TestMap();
        map.put("k1", "v1");
        map.put(null, null);
        Set<Map.Entry<String, String>> entries = map.entrySet();

        assertEquals(2, entries.size());

        // verify iterator yields correct unmasked keys/values
        for (Map.Entry<String, String> e : entries) {
            if (e.getKey() == null) {
                assertNull(e.getValue());
            } else {
                assertEquals("v1", e.getValue());
                assertEquals("k1", e.getKey());
                // test setValue
                String old = e.setValue("v2");
                assertEquals("v1", old);
                assertEquals("v2", map.get("k1"));
            }
        }

        // test contains and remove via entry
        Map.Entry<String, String> entry = new AbstractMap.SimpleEntry<>(null, null);
        assertTrue(entries.contains(entry));
        assertTrue(entries.remove(entry));
        assertFalse(map.containsKey(null));
    }

    @Test
    public void testEqualsAndHashCode() {
        TestMap map1 = new TestMap();
        map1.put("a", "1");
        map1.put(null, null);

        Map<String, String> map2 = new HashMap<>();
        map2.put("a", "1");
        map2.put(null, null);

        assertTrue(map1.equals(map2));
        assertTrue(map2.equals(map1));
        assertEquals(map1.hashCode(), map2.hashCode());

        map2.put("b", "2");
        assertFalse(map1.equals(map2));
    }

    @Test
    public void testToString() {
        TestMap map = new TestMap();
        assertEquals("{}", map.toString());

        map.put("x", "y");
        String s = map.toString();
        // The order is not guaranteed, but for a single entry this is deterministic
        assertEquals("{x=y}", s);

        map.put(null, null);
        String s2 = map.toString();
        // Should contain both entries, order may vary
        assertTrue(s2.startsWith("{"));
        assertTrue(s2.endsWith("}"));
        assertThat(s2, anyOf(
                is("{x=y, null=null}"),
                is("{null=null, x=y}")
        ));
    }
}
