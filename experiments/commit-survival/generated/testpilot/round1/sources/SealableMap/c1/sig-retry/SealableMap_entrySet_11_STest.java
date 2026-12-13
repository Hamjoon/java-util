package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;
import java.util.Iterator;

/**
 * Tests for {@link SealableMap#entrySet()}.
 */
public class SealableMap_entrySet_11_STest {

    @Test
    @SuppressWarnings("unchecked")
    public void testEntrySet() {
        // create a mutable SealableMap and populate it
        Map<String, Integer> map = new SealableMap();
        map.put("a", 1);
        map.put("b", 2);

        // obtain the entry set and verify its contents
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        assertEquals("Entry set should contain two entries", 2, entrySet.size());

        boolean foundA = false, foundB = false;
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("a".equals(e.getKey())) {
                foundA = true;
                assertEquals(Integer.valueOf(1), e.getValue());
            } else if ("b".equals(e.getKey())) {
                foundB = true;
                assertEquals(Integer.valueOf(2), e.getValue());
            }
        }
        assertTrue("Entry set must contain key 'a'", foundA);
        assertTrue("Entry set must contain key 'b'", foundB);

        // remove an entry via the iterator and verify the map reflects the change
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if ("a".equals(e.getKey())) {
                it.remove();
                break;
            }
        }
        assertFalse("Map should no longer contain key 'a' after removal", map.containsKey("a"));
        assertEquals("Entry set size should be 1 after removal", 1, entrySet.size());

        // add a new entry and verify the entry set reflects it
        map.put("c", 3);
        assertEquals("Entry set should now contain two entries", 2, entrySet.size());
        assertTrue("Entry set must contain newly added key 'c'",
                entrySet.stream().anyMatch(e -> "c".equals(e.getKey()) && Integer.valueOf(3).equals(e.getValue())));

        // The SealableMap may provide a sealing operation; if present we attempt to invoke it.
        // This part is optional and guarded by reflection to keep the test compilable across versions.
        try {
            java.lang.reflect.Method sealMethod = map.getClass().getMethod("seal");
            sealMethod.invoke(map);

            // after sealing, attempts to modify the entry set must fail
            Iterator<Map.Entry<String, Integer>> sealedIt = entrySet.iterator();
            if (sealedIt.hasNext()) {
                sealedIt.next();
            }
            try {
                sealedIt.remove();
                fail("Expected an exception when trying to remove from a sealed map's entry set");
            } catch (RuntimeException e) {
                assertTrue(e instanceof IllegalStateException || e instanceof UnsupportedOperationException);
            }

            // also verify that the map itself rejects put after sealing
            try {
                map.put("d", 4);
                fail("Expected an exception when putting into a sealed map");
            } catch (RuntimeException e) {
                assertTrue(e instanceof IllegalStateException || e instanceof UnsupportedOperationException);
            }
        } catch (NoSuchMethodException ignored) {
            // seal method not available – skip sealing related assertions
        } catch (Exception e) {
            fail("Unexpected exception while invoking seal method: " + e);
        }
    }
}
