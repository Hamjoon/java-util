package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableMap;

/**
 * Tests for {@link SealableNavigableMap#headMap(Object, boolean)}.
 */
public class SealableNavigableMap_headMap_31_STest {

    @Test
    public void testHeadMap() {
        // Arrange – create a map with a known ordering
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>();
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        map.put(4, "four");

        // Act – exclusive headMap (toKey = 3, inclusive = false)
        NavigableMap<Integer, String> exclusive = map.headMap(3, false);

        // Assert – should contain keys 1 and 2 only
        assertEquals("Exclusive headMap should have size 2", 2, exclusive.size());
        assertTrue("Exclusive headMap should contain key 1", exclusive.containsKey(1));
        assertTrue("Exclusive headMap should contain key 2", exclusive.containsKey(2));
        assertFalse("Exclusive headMap should not contain key 3", exclusive.containsKey(3));

        // Act – inclusive headMap (toKey = 3, inclusive = true)
        NavigableMap<Integer, String> inclusive = map.headMap(3, true);

        // Assert – should contain keys 1, 2 and 3
        assertEquals("Inclusive headMap should have size 3", 3, inclusive.size());
        assertTrue("Inclusive headMap should contain key 1", inclusive.containsKey(1));
        assertTrue("Inclusive headMap should contain key 2", inclusive.containsKey(2));
        assertTrue("Inclusive headMap should contain key 3", inclusive.containsKey(3));
        assertFalse("Inclusive headMap should not contain key 4", inclusive.containsKey(4));

        // Verify that the view is live – removing a key from the exclusive view
        // must affect the original map.
        exclusive.remove(2);
        assertFalse("Original map should no longer contain key 2 after removal from view", map.containsKey(2));
        assertEquals("Original map size should now be 3", 3, map.size());

        // Verify that modifications through the inclusive view are reflected as well.
        inclusive.put(5, "five"); // adds a new entry beyond the original toKey; should be ignored by the view
        assertTrue("Original map should contain the newly added key 5", map.containsKey(5));
        assertFalse("Inclusive headMap should not contain key 5 (outside its range)", inclusive.containsKey(5));
    }
}
