package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Set;
import java.util.Iterator;
import java.util.ConcurrentModificationException;
import java.util.NoSuchElementException;

/**
 * Tests for {@link CompactMap#keySet()}.
 */
public class CompactMap_keySet_14_SDTest {

    @Test
    public void testKeySet() {
        // Create a CompactMap and populate it
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Obtain the key set view
        Set<String> keys = map.keySet();

        // Basic properties
        assertEquals("Key set size should match map size", 3, keys.size());
        assertTrue("Key set should contain 'a'", keys.contains("a"));
        assertTrue("Key set should contain 'b'", keys.contains("b"));
        assertTrue("Key set should contain 'c'", keys.contains("c"));
        assertFalse("Key set should not contain 'd'", keys.contains("d"));

        // Removal via the set should affect the map
        assertTrue("Removing existing key should return true", keys.remove("b"));
        assertEquals("Key set size should decrease after removal", 2, keys.size());
        assertFalse("Key set should no longer contain removed key", keys.contains("b"));
        assertNull("Map should no longer contain removed entry", map.get("b"));

        // Adding via the set is not supported
        try {
            keys.add("d");
            fail("Adding to keySet should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Iterator remove should also affect the map
        Iterator<String> iterator = keys.iterator();
        while (iterator.hasNext()) {
            String k = iterator.next();
            if ("a".equals(k)) {
                iterator.remove();
            }
        }
        assertFalse("Key set should no longer contain 'a' after iterator.remove()", keys.contains("a"));
        assertNull("Map should no longer contain entry for 'a'", map.get("a"));
        assertEquals("Key set size should reflect iterator removal", 1, keys.size());

        // Concurrent modification detection
        Iterator<String> cmIterator = keys.iterator();
        // Modify the map directly while iterator is alive
        map.put("e", 5);
        try {
            cmIterator.next();
            fail("Iterator should detect concurrent modification and throw ConcurrentModificationException");
        } catch (ConcurrentModificationException expected) {
            // expected
        }

        // Verify iterator throws NoSuchElementException after exhaustion
        Iterator<String> emptyIter = keys.iterator();
        while (emptyIter.hasNext()) {
            emptyIter.next();
        }
        try {
            emptyIter.next();
            fail("Calling next() on exhausted iterator should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected
        }
    }
}
