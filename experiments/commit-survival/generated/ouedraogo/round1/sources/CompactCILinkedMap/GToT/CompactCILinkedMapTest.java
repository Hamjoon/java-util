package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CompactCILinkedMapTest {

    /* ---------- basic “happy‑path” tests ---------- */

    @Test
    public void testDefaultConstructorCreatesEmptyMap() {
        CompactCILinkedMap<String,Integer> map = new CompactCILinkedMap<>();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testCopyConstructorCopiesEntries() {
        Map<String,Integer> src = new LinkedHashMap<>();
        src.put("A",1);
        src.put("B",2);
        CompactCILinkedMap<String,Integer> map = new CompactCILinkedMap<>(src);
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(1), map.get("A"));
        assertEquals(Integer.valueOf(2), map.get("B"));
    }

    @Test
    public void testPutAndGet() {
        CompactCILinkedMap<String,String> map = new CompactCILinkedMap<>();
        map.put("Hello","World");
        assertEquals("World", map.get("Hello"));
    }

    @Test
    public void testContainsKeyAndContainsValue() {
        CompactCILinkedMap<String,Integer> map = new CompactCILinkedMap<>();
        map.put("One",1);
        assertTrue(map.containsKey("One"));
        assertTrue(map.containsValue(1));
    }

    @Test
    public void testRemove() {
        CompactCILinkedMap<String,Integer> map = new CompactCILinkedMap<>();
        map.put("X",10);
        Integer old = map.remove("X");
        assertEquals(Integer.valueOf(10), old);
        assertFalse(map.containsKey("X"));
    }

    @Test
    public void testPutAllAndClear() {
        CompactCILinkedMap<String,Integer> map = new CompactCILinkedMap<>();
        Map<String,Integer> other = new LinkedHashMap<>();
        other.put("A",1);
        other.put("B",2);
        map.putAll(other);
        assertEquals(2, map.size());
        map.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    public void testKeySetValuesEntrySet() {
        CompactCILinkedMap<String,Integer> map = new CompactCILinkedMap<>();
        map.put("One",1);
        map.put("Two",2);
        assertThat(map.keySet(), contains("One","Two"));
        assertThat(map.values(), contains(1,2));
        assertThat(map.entrySet(), hasSize(2));
    }

    @Test
    public void testEqualsAndHashCode() {
        CompactCILinkedMap<String,Integer> a = new CompactCILinkedMap<>();
        CompactCILinkedMap<String,Integer> b = new CompactCILinkedMap<>();
        a.put("X",5);
        b.put("X",5);
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testToString() {
        CompactCILinkedMap<String,Integer> map = new CompactCILinkedMap<>();
        map.put("K",9);
        assertTrue(map.toString().contains("K"));
    }

    /* ---------- edge‑case / special‑behaviour tests ---------- */

    @Test
    public void testCaseInsensitiveLookup() {
        CompactCILinkedMap<String,String> map = new CompactCILinkedMap<>();
        map.put("Hello","World");
        assertEquals("World", map.get("heLLo"));
    }

    @Test
    public void testCaseInsensitiveReplacementAndKeyRetention() {
        CompactCILinkedMap<String,String> map = new CompactCILinkedMap<>();
        map.put("KeyOne","v1");
        map.put("kEyOnE","v2");               // same logical key, different case
        assertEquals(1, map.size());
        assertEquals("v2", map.get("KEYONE"));
        // retained case should be the first one inserted
        assertThat(map.keySet(), contains("KeyOne"));
    }

    @Test
    public void testNonStringKeyBehaviour() {
        CompactCILinkedMap<Integer,String> map = new CompactCILinkedMap<>();
        map.put(10,"ten");
        map.put(10,"TEN");                    // same Integer key – replaces
        assertEquals(1, map.size());
        assertEquals("TEN", map.get(10));
    }

    @Test
    public void testNullKeyAndNullValue() {
        CompactCILinkedMap<String,String> map = new CompactCILinkedMap<>();
        map.put(null, "nullValue");
        map.put("A", null);
        assertEquals("nullValue", map.get(null));
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));
        assertEquals(2, map.size());
    }

    @Test
    public void testTransitionToLinkedMapPreservesOrder() throws Exception {
        CompactCILinkedMap<String,Integer> map = new CompactCILinkedMap<>();

        // Use reflection to fetch the protected compactSize() value
        java.lang.reflect.Method compactMethod = CompactMap.class.getDeclaredMethod("compactSize");
        compactMethod.setAccessible(true);
        int compact = (Integer) compactMethod.invoke(map);

        // Insert more than compactSize entries → internal delegate becomes a LinkedHashMap
        for (int i = 0; i < compact + 2; i++) {
            map.put("k"+i, i);
        }
        assertEquals(compact + 2, map.size());

        // Verify insertion order is retained
        List<String> expected = new ArrayList<>();
        for (int i = 0; i < compact + 2; i++) expected.add("k"+i);
        assertThat(new ArrayList<>(map.keySet()), contains(expected.toArray()));
    }

    @Test
    public void testRemoveWithDifferentCase() {
        CompactCILinkedMap<String,Integer> map = new CompactCILinkedMap<>();
        map.put("AbC", 123);
        Integer removed = map.remove("aBc");
        assertEquals(Integer.valueOf(123), removed);
        assertFalse(map.containsKey("ABC"));
    }

    @Test
    public void testMinusAndPlusHelpers() {
        CompactCILinkedMap<String,Integer> map = new CompactCILinkedMap<>();
        map.put("One",1);
        map.put("Two",2);

        Map<String,Integer> minus = map.minus("ONE");   // case‑insensitive
        assertFalse(minus.containsKey("One"));
        assertEquals(1, minus.size());

        Map<String,Integer> plus = map.plus("Three");
        assertTrue(plus.containsKey("Three"));
        assertEquals(3, plus.size());
    }

    @Test
    public void testProtectedFlags() throws Exception {
        CompactCILinkedMap<String,Integer> map = new CompactCILinkedMap<>();

        // isCaseInsensitive() should be true
        java.lang.reflect.Method caseMethod = CompactMap.class.getDeclaredMethod("isCaseInsensitive");
        caseMethod.setAccessible(true);
        assertTrue((Boolean) caseMethod.invoke(map));

        // useCopyIterator() should be false
        java.lang.reflect.Method copyIterMethod = CompactMap.class.getDeclaredMethod("useCopyIterator");
        copyIterMethod.setAccessible(true);
        assertFalse((Boolean) copyIterMethod.invoke(map));
    }
}
