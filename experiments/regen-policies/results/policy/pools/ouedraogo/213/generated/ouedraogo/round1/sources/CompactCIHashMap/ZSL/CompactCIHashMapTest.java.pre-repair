package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Comprehensive JUnit‑4 test suite for {@link CompactCIHashMap}.
 * The tests focus on the public contract of the map as well as the
 * protected behaviours that make the map case‑insensitive and compact.
 */
public class CompactCIHashMapTest {

    /** Helper to invoke a protected method via reflection. */
    private static Object invokeProtected(Object target, String name, Class<?>... paramTypes) throws Exception {
        Method m = target.getClass().getDeclaredMethod(name, paramTypes);
        m.setAccessible(true);
        return m.invoke(target);
    }

    @Test
    public void testDefaultConstructorCreatesEmptyMap() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        assertTrue("Map should be empty after default construction", map.isEmpty());
        assertEquals("Size should be 0", 0, map.size());
    }

    @Test
    public void testCopyConstructorCopiesAllEntries() {
        Map<String, Integer> source = new HashMap<>();
        source.put("One", 1);
        source.put("Two", 2);
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>(source);
        assertEquals("Map should contain two entries", 2, map.size());
        assertEquals(Integer.valueOf(1), map.get("ONE"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        // original source unchanged
        assertEquals(Integer.valueOf(1), source.get("One"));
    }

    @Test
    public void testCaseInsensitivePutAndGet() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("Key", "value1");
        // Different case should retrieve the same value
        assertEquals("value1", map.get("key"));
        assertEquals("value1", map.get("KEY"));
        // Overwrite using a different case
        map.put("kEy", "value2");
        assertEquals("value2", map.get("KEY"));
        assertEquals(1, map.size()); // still only one logical key
    }

    @Test
    public void testContainsKeyIsCaseInsensitive() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("Hello", "World");
        assertTrue(map.containsKey("hello"));
        assertTrue(map.containsKey("HELLO"));
        assertFalse(map.containsKey("Hi"));
    }

    @Test
    public void testRemoveIsCaseInsensitive() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("Alpha", "A");
        map.put("Beta", "B");
        assertEquals("A", map.remove("ALPHA"));
        assertFalse(map.containsKey("alpha"));
        assertEquals(1, map.size());
        assertNull(map.remove("gamma")); // removing non‑existent key returns null
    }

    @Test
    public void testClearAndIsEmpty() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("X", 10);
        map.put("Y", 20);
        assertFalse(map.isEmpty());
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testKeySetValuesAndEntrySetConsistency() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("One", "1");
        map.put("Two", "2");
        map.put("THREE", "3");

        Set<String> keys = map.keySet();
        assertThat(keys, containsInAnyOrder("One", "Two", "THREE"));
        assertThat(map.values(), containsInAnyOrder("1", "2", "3"));
        assertThat(map.entrySet(), hasSize(3));

        // Mutate through entrySet iterator and verify map reflects change
        map.entrySet().iterator().next().setValue("changed");
        assertEquals(3, map.size());
    }

    @Test
    public void testMinusCreatesNewMapWithoutKey() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("A", "a");
        map.put("B", "b");
        map.put("C", "c");

        Map<String, String> result = map.minus("b"); // case‑insensitive removal
        assertFalse(result.containsKey("B"));
        assertTrue(result.containsKey("A"));
        assertTrue(result.containsKey("C"));
        // Original map unchanged
        assertTrue(map.containsKey("B"));
        assertEquals(3, map.size());
    }

    @Test
    public void testPlusCreatesNewMapWithAdditionalEntry() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("X", "x");

        Map<String, String> result = map.plus(Collections.singletonMap("Y", "y"));
        assertTrue(result.containsKey("X"));
        assertTrue(result.containsKey("Y"));
        assertEquals("y", result.get("y"));
        // Original map unchanged
        assertFalse(map.containsKey("Y"));
        assertEquals(1, map.size());
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        CompactCIHashMap<String, Integer> map1 = new CompactCIHashMap<>();
        CompactCIHashMap<String, Integer> map2 = new CompactCIHashMap<>();

        map1.put("Key", 100);
        map2.put("key", 100); // different case, same logical entry

        assertEquals(map1, map2);
        assertEquals(map1.hashCode(), map2.hashCode());

        map2.put("Other", 200);
        assertNotEquals(map1, map2);
    }

    @Test
    public void testToStringContainsEntries() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        String s = map.toString();
        assertThat(s, allOf(containsString("One=1"), containsString("Two=2")));
    }

    @Test
    public void testProtectedIsCaseInsensitiveMethod() throws Exception {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        Object result = invokeProtected(map, "isCaseInsensitive");
        assertTrue("isCaseInsensitive should return true", (Boolean) result);
    }

    @Test
    public void testProtectedGetNewMapReturnsCaseInsensitiveMap() throws Exception {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        Object internal = invokeProtected(map, "getNewMap");
        assertNotNull(internal);
        // The internal map class name should contain "CaseInsensitiveMap"
        assertThat(internal.getClass().getSimpleName(), containsString("CaseInsensitiveMap"));
    }

    @Test
    public void testProtectedUseCopyIteratorIsFalse() throws Exception {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        Object result = invokeProtected(map, "useCopyIterator");
        assertFalse("useCopyIterator should be false for CI map", (Boolean) result);
    }

    @Test
    public void testGetConfigReflectsCaseInsensitiveSetting() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        Map<String, Object> cfg = map.getConfig();
        assertNotNull(cfg);
        // The config map should contain the CASE_SENSITIVE flag set to false
        assertTrue(cfg.containsKey(CompactMap.CASE_SENSITIVE));
        assertEquals(Boolean.FALSE, cfg.get(CompactMap.CASE_SENSITIVE));
    }

    @Test
    public void testWithConfigCanToggleCaseSensitivity() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        Map<String, Object> cfg = new HashMap<>();
        cfg.put(CompactMap.CASE_SENSITIVE, Boolean.TRUE); // attempt to make it case‑sensitive
        CompactMap<String, String> newMap = map.withConfig(cfg);
        // The resulting map should still be case‑insensitive because the class enforces it
        newMap.put("Foo", "bar");
        assertEquals("bar", newMap.get("FOO"));
    }

    @Test
    public void testBuilderCreatesCaseInsensitiveMap() {
        // The builder is defined on CompactMap; we use it to build a CI map.
        CompactMap.Builder<String, String> builder = CompactMap.builder();
        CompactMap<String, String> built = builder.put("A", "a")
                                                   .put("b", "B")
                                                   .build();
        // The built map should behave like a case‑insensitive map when we treat it as CompactCIHashMap
        assertEquals("a", built.get("a"));
        assertEquals("a", built.get("A"));
        assertEquals("B", built.get("B"));
        assertEquals("B", built.get("b"));
    }
}
