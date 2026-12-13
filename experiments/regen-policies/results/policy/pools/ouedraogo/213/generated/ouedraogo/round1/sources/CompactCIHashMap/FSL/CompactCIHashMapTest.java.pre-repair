package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashMap;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class CompactCIHashMapTest {

    /** Helper that exposes protected methods of CompactCIHashMap via reflection */
    private static Object invokeProtected(Object target, String methodName, Class<?>... paramTypes) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target);
    }

    @Test
    public void testCaseInsensitivePutAndGet() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("Key", "value1");

        // same key, different case
        assertEquals("value1", map.get("key"));
        assertTrue(map.containsKey("kEy"));
        assertEquals(1, map.size());

        // ensure original key is still present in keySet (any case is fine)
        assertTrue(map.keySet().contains("Key"));
    }

    @Test
    public void testOverwriteWithDifferentCase() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("Number", 1);
        // overwrite using different case
        map.put("nUmBeR", 2);

        assertEquals(Integer.valueOf(2), map.get("NUMBER"));
        assertEquals(1, map.size()); // still only one logical entry
    }

    @Test
    public void testRemoveIsCaseInsensitive() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("ToRemove", "gone");
        assertEquals("gone", map.remove("toremove"));
        assertTrue(map.isEmpty());
    }

    @Test
    public void testConstructorWithExistingMap() {
        Map<String, String> source = new HashMap<>();
        source.put("Alpha", "A");
        source.put("beta", "B");
        source.put("ALPHA", "A2"); // duplicate key with different case, later value should win

        CompactCIHashMap<String, String> map = new CompactCIHashMap<>(source);

        // case‑insensitive lookup
        assertEquals("A2", map.get("alpha"));
        assertEquals("B", map.get("BETA"));
        // only two logical entries because "Alpha"/"ALPHA" collapse
        assertEquals(2, map.size());
    }

    @Test
    public void testPutAllIsCaseInsensitive() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        Map<String, String> other = new HashMap<>();
        other.put("X", "1");
        other.put("x", "2"); // duplicate key, different case
        other.put("Y", "3");

        map.putAll(other);

        // duplicate collapsed, last value wins
        assertEquals("2", map.get("X"));
        assertEquals("3", map.get("y"));
        assertEquals(2, map.size());
    }

    @Test
    public void testMinusCreatesNewMapWithoutSideEffect() {
        CompactCIHashMap<String, String> original = new CompactCIHashMap<>();
        original.put("Keep", "yes");
        original.put("RemoveMe", "no");

        // remove using case‑insensitive key
        Map<String, String> result = original.minus("removeme");

        // result should not contain the removed entry
        assertFalse(result.containsKey("RemoveMe"));
        assertTrue(result.containsKey("Keep"));
        assertEquals(1, result.size());

        // original must stay unchanged
        assertTrue(original.containsKey("RemoveMe"));
        assertEquals(2, original.size());
    }

    @Test
    public void testPlusCreatesNewMapWithAdditionalEntries() {
        CompactCIHashMap<String, String> left = new CompactCIHashMap<>();
        left.put("A", "1");
        left.put("B", "2");

        CompactCIHashMap<String, String> right = new CompactCIHashMap<>();
        right.put("b", "22"); // should overwrite left's "B"
        right.put("C", "3");

        Map<String, String> combined = left.plus(right);

        // combined map should reflect case‑insensitive merge
        assertEquals("1", combined.get("a"));
        assertEquals("22", combined.get("B"));
        assertEquals("3", combined.get("c"));
        assertEquals(3, combined.size());

        // left and right must remain unchanged
        assertEquals("2", left.get("B"));
        assertEquals("22", right.get("b"));
    }

    @Test
    public void testProtectedBehaviourViaReflection() throws Exception {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();

        // isCaseInsensitive() should be true (protected)
        Boolean caseInsensitive = (Boolean) invokeProtected(map, "isCaseInsensitive");
        assertTrue(caseInsensitive);

        // useCopyIterator() should be false (protected)
        Boolean copyIter = (Boolean) invokeProtected(map, "useCopyIterator");
        assertFalse(copyIter);

        // compactSize() should be the default for this class (50)
        Integer size = (Integer) invokeProtected(map, "compactSize");
        assertEquals(50, size.intValue());

        // getNewMap() should return a CaseInsensitiveMap instance
        Object newMap = invokeProtected(map, "getNewMap");
        assertNotNull(newMap);
        // The concrete class name contains "CaseInsensitiveMap"
        assertTrue(newMap.getClass().getSimpleName().contains("CaseInsensitiveMap"));
    }

    @Test
    public void testClearEmptiesMap() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        assertFalse(map.isEmpty());

        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        CompactCIHashMap<String, String> map1 = new CompactCIHashMap<>();
        map1.put("Key", "value");
        CompactCIHashMap<String, String> map2 = new CompactCIHashMap<>();
        map2.put("kEy", "value");

        assertEquals(map1, map2);
        assertEquals(map1.hashCode(), map2.hashCode());

        map2.put("another", "value2");
        assertNotEquals(map1, map2);
    }

    @Test
    public void testToStringContainsEntries() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("Alpha", "A");
        map.put("Beta", "B");

        String s = map.toString();
        assertNotNull(s);
        assertTrue(s.contains("Alpha"));
        assertTrue(s.contains("Beta"));
        assertTrue(s.contains("A"));
        assertTrue(s.contains("B"));
    }

    @Test
    public void testKeySetAndValuesReflectCaseInsensitivity() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("One", 1);
        map.put("TWO", 2);
        map.put("three", 3);

        // keySet should contain the original keys (case as first inserted)
        assertTrue(map.keySet().contains("One"));
        assertTrue(map.keySet().contains("TWO"));
        assertTrue(map.keySet().contains("three"));

        // values collection should contain all values
        assertTrue(map.values().containsAll(java.util.Arrays.asList(1, 2, 3)));
    }

    @Test
    public void testEntrySetIterationAndModification() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("A", "a");
        map.put("B", "b");

        // iterate and modify via entrySet
        for (Map.Entry<String, String> e : map.entrySet()) {
            if (e.getKey().equalsIgnoreCase("a")) {
                e.setValue("alpha");
            }
        }

        assertEquals("alpha", map.get("A"));
        assertEquals("b", map.get("b"));
    }
}
