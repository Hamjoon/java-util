package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.SealableMap;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;
import java.util.Iterator;

/**
 * Tests for {@link SealableMap#keySet()}.
 */
public class SealableMap_keySet_9_STest {

    @Test
    public void testKeySet() {
        // Create a SealableMap and populate it
        SealableMap<String, Integer> map = new SealableMap<String, Integer>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Obtain the key set view
        Set<String> keys = map.keySet();

        // The key set must contain exactly the inserted keys
        assertThat(keys, Matchers.containsInAnyOrder("one", "two", "three"));
        assertEquals(3, keys.size());

        // Modifying the map should be reflected in the key set
        map.put("four", 4);
        assertTrue(keys.contains("four"));
        assertEquals(4, keys.size());

        // Removing a key via the key set should remove the entry from the map
        boolean removed = keys.remove("two");
        assertTrue("Key 'two' should be removable before sealing", removed);
        assertFalse(map.containsKey("two"));
        assertEquals(3, keys.size());

        // Verify iterator removal works before sealing
        Iterator<String> it = keys.iterator();
        while (it.hasNext()) {
            String k = it.next();
            if ("three".equals(k)) {
                it.remove();
            }
        }
        assertFalse(map.containsKey("three"));
        assertEquals(2, keys.size());

        // Seal the map – after this the key set must become unmodifiable
        ((Sealable) map).seal();

        // The key set must still contain the remaining keys
        assertThat(keys, Matchers.containsInAnyOrder("one", "four"));

        // Any attempt to modify the key set should throw UnsupportedOperationException
        try {
            keys.add("five");
            fail("Adding to a sealed map's keySet should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            keys.remove("one");
            fail("Removing from a sealed map's keySet should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Iterator's remove must also fail after sealing
        Iterator<String> sealedIter = keys.iterator();
        if (sealedIter.hasNext()) {
            sealedIter.next();
            try {
                sealedIter.remove();
                fail("Iterator.remove() on a sealed map's keySet should throw UnsupportedOperationException");
            } catch (UnsupportedOperationException expected) {
                // expected
            }
        }
    }
}
