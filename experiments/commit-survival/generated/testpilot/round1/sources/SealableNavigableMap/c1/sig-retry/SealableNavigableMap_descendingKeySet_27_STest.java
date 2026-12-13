package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.NavigableSet;

/**
 * Tests for {@link SealableNavigableMap#descendingKeySet()}.
 */
public class SealableNavigableMap_descendingKeySet_27_STest {

    @Test
    public void testDescendingKeySet() {
        // Arrange – create a map with a known ordering
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>();
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");

        // Act – obtain the descending key set view
        NavigableSet<Integer> descending = map.descendingKeySet();

        // Assert – the view reflects the keys in reverse natural order
        assertThat(descending, Matchers.contains(3, 2, 1));

        // The view is backed by the map: removing a key from the set removes it from the map
        assertTrue(descending.remove(2));
        assertFalse(map.containsKey(2));
        assertThat(descending, Matchers.contains(3, 1));

        // Adding a new entry to the map is reflected in the descending set
        map.put(4, "four");
        assertThat(descending, Matchers.contains(4, 3, 1));

        // The descending set should also be a NavigableSet – test a navigation method
        assertEquals(Integer.valueOf(3), descending.lower(4));
        assertEquals(Integer.valueOf(1), descending.higher(0));
    }
}
