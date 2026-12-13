package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Comprehensive JUnit‑4 test suite for {@link CompactCIHashMap}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction (default and copy‑constructor)</li>
 *   <li>Case‑insensitive key handling for all Map operations</li>
 *   <li>Standard {@link Map} contract methods (size, isEmpty, clear, etc.)</li>
 *   <li>Behaviour of {@code minus} and {@code plus}</li>
 *   <li>Reflection checks for the protected helpers defined in {@link CompactCIHashMap}</li>
 * </ul>
 *
 * The tests use only the public API (and reflection for protected methods) as required by the task.
 */
public class CompactCIHashMapTest {

    /** Helper to invoke a protected method via reflection. */
    private static Object invokeProtected(Object target, String methodName, Class<?>... paramTypes) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target);
    }

    @Test
    public void defaultConstructorCreatesEmptyMap() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        assertTrue("New map should be empty", map.isEmpty());
        assertEquals("Size of new map must be 0", 0, map.size());
    }

    @Test
    public void copyConstructorCopiesEntriesAndRemainsCaseInsensitive() {
        Map<String, Integer> source = new HashMap<>();
        source.put("One", 1);
        source.put("Two", 2);
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>(source);

        // original entries are present
        assertEquals(Integer.valueOf(1), map.get("One"));
        assertEquals(Integer.valueOf(2), map.get("Two"));

        // case‑insensitivity
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("tWo"));
        assertTrue(map.containsKey("ONE"));
        assertTrue(map.containsKey("two"));

        // modifications to source after construction must NOT affect the map
        source.put("Three", 3);
        assertNull("Map should not see entries added to the source after construction", map.get("Three"));
    }

    @Test
    public void putAndGetRespectCaseInsensitivity() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();

        map.put("Key", "value1");
        // retrieval with different case
        assertEquals("value1", map.get("key"));
        assertEquals("value1", map.get("KEY"));

        // putting with a different case replaces the existing entry
        map.put("kEy", "value2");
        assertEquals("value2", map.get("KEY"));
        assertEquals(1, map.size());
    }

    @Test
    public void nullKeyIsHandledLikeARegularKey() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put(null, "nullValue");
        assertTrue(map.containsKey(null));
        assertEquals("nullValue", map.get(null));

        // case‑insensitivity does not affect null
        map.put(null, "newNullValue");
        assertEquals("newNullValue", map.get(null));
        assertEquals(1, map.size());
    }

    @Test
    public void removeWorksCaseInsensitively() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("Alpha", 10);
        map.put("Beta", 20);

        // remove with a different case
        Integer removed = map.remove("ALPHA");
        assertEquals(Integer.valueOf(10), removed);
        assertFalse(map.containsKey("alpha"));
        assertEquals(1, map.size());

        // removing a non‑existing key returns null
        assertNull(map.remove("gamma"));
    }

    @Test
    public void putAllAddsAllEntriesCaseInsensitively() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        Map<String, String> other = new HashMap<>();
        other.put("First", "1");
        other.put("SECOND", "2");
        map.putAll(other);

        assertEquals("1", map.get("first"));
        assertEquals("2", map.get("second"));
        assertEquals(2, map.size());
    }

    @Test
    public void clearEmptiesTheMap() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("A", "a");
        map.put("B", "b");
        assertFalse(map.isEmpty());

        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void keySetAndValuesReflectCurrentState() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("One", 1);
        map.put("Two", 2);

        Set<String> keys = map.keySet();
        assertThat(keys, containsInAnyOrder("One", "Two"));
        assertTrue(keys.contains("ONE")); // contains uses case‑insensitive lookup via Map interface

        // values collection
        assertThat(map.values(), containsInAnyOrder(1, 2));
    }

    @Test
    public void entrySetIterationWorksAndIsCaseInsensitive() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("X", "xval");
        map.put("Y", "yval");

        Map<String, String> collected = new HashMap<>();
        for (Map.Entry<String, String> e : map.entrySet()) {
            collected.put(e.getKey(), e.getValue());
        }

        assertEquals(2, collected.size());
        assertEquals("xval", collected.get("x"));
        assertEquals("yval", collected.get("Y"));
    }

    @Test
    public void equalsAndHashCodeObeyContract() {
        CompactCIHashMap<String, Integer> map1 = new CompactCIHashMap<>();
        CompactCIHashMap<String, Integer> map2 = new CompactCIHashMap<>();

        map1.put("A", 1);
        map1.put("b", 2);

        // same entries but different key cases
        map2.put("a", 1);
        map2.put("B", 2);

        assertTrue("Maps with same logical entries must be equal", map1.equals(map2));
        assertEquals("Equal maps must have same hashCode", map1.hashCode(), map2.hashCode());
    }

    @Test
    public void toStringReturnsNonNullRepresentation() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("Hello", "World");
        String s = map.toString();
        assertNotNull("toString should never return null", s);
        assertThat(s, containsString("Hello"));
        assertThat(s, containsString("World"));
    }

    @Test
    public void minusReturnsNewMapWithoutSpecifiedKey() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("Keep", 1);
        map.put("RemoveMe", 2);

        Map<String, Integer> result = map.minus("removeme"); // case‑insensitive removal
        assertEquals(1, result.size());
        assertTrue(result.containsKey("keep"));
        assertFalse(result.containsKey("removeme"));
        // original map unchanged
        assertEquals(2, map.size());
    }

    @Test
    public void plusMergesTwoMapsCaseInsensitively() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("One", 1);

        Map<String, Integer> other = Collections.singletonMap("TWO", 2);
        Map<String, Integer> merged = map.plus(other);

        assertEquals(2, merged.size());
        assertEquals(Integer.valueOf(1), merged.get("one"));
        assertEquals(Integer.valueOf(2), merged.get("two"));

        // original maps must stay unchanged
        assertEquals(1, map.size());
        assertEquals(1, other.size());
    }

    @Test
    public void protectedMethodsReportCorrectConfiguration() throws Exception {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();

        // isCaseInsensitive() must return true
        Boolean ci = (Boolean) invokeProtected(map, "isCaseInsensitive");
        assertTrue("CompactCIHashMap must be case‑insensitive", ci);

        // useCopyIterator() must return false (as per source)
        Boolean copyIter = (Boolean) invokeProtected(map, "useCopyIterator");
        assertFalse("CompactCIHashMap must not use copy iterator", copyIter);

        // getNewMap() must return a CaseInsensitiveMap instance
        Object newMap = invokeProtected(map, "getNewMap");
        assertNotNull(newMap);
        assertThat(newMap.getClass().getSimpleName(), is("CaseInsensitiveMap"));
    }

    @Test
    public void compactSizeIsInheritedAndPositive() throws Exception {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        Integer size = (Integer) invokeProtected(map, "compactSize");
        assertNotNull(size);
        assertTrue("compactSize should be positive", size > 0);
    }
}
