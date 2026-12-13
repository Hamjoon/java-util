package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#keySet()}.
 */
public class ConcurrentNavigableMapNullSafe_keySet_27_SBTest {

    @Test
    public void testKeySet() {
        // Create a map and populate it with a couple of entries.
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("b", 2);

        // Obtain the key set.
        NavigableSet<String> keySet = map.keySet();

        // Basic sanity checks.
        assertNotNull("keySet should not be null", keySet);
        assertEquals("keySet should contain exactly two elements", 2, keySet.size());
        assertTrue("keySet should contain key 'a'", keySet.contains("a"));
        assertTrue("keySet should contain key 'b'", keySet.contains("b"));

        // Verify NavigableSet behaviour.
        assertEquals("lower('b') should be 'a'", "a", keySet.lower("b"));
        assertEquals("higher('a') should be 'b'", "b", keySet.higher("a"));
        assertEquals("first() should be 'a'", "a", keySet.first());
        assertEquals("last() should be 'b'", "b", keySet.last());

        // Removing a key via the set must affect the underlying map.
        boolean removed = keySet.remove("a");
        assertTrue("remove('a') should return true", removed);
        assertFalse("Map should no longer contain key 'a'", map.containsKey("a"));
        assertEquals("keySet size should now be 1", 1, keySet.size());
        assertFalse("keySet should no longer contain 'a'", keySet.contains("a"));
    }
}
