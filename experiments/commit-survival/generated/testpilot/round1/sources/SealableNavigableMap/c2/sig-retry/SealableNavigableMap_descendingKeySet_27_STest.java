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
        // Arrange – create a mutable SealableNavigableMap and populate it.
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>();
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");

        // Act – obtain the descending key set view.
        NavigableSet<Integer> descending = map.descendingKeySet();

        // Assert – the view reflects the keys in reverse natural order.
        assertEquals(Integer.valueOf(3), descending.first());
        assertEquals(Integer.valueOf(1), descending.last());
        assertThat(descending, Matchers.contains(3, 2, 1));

        // The view is backed by the map: removing a key via the set removes it from the map.
        assertTrue(descending.remove(2));
        assertFalse(map.containsKey(2));
        assertThat(descending, Matchers.contains(3, 1));

        // Adding a new entry to the map is immediately visible in the descending set.
        map.put(4, "four");
        assertThat(descending, Matchers.contains(4, 3, 1));
        assertEquals(Integer.valueOf(4), descending.first());

        // Removing the highest key via the set also updates the map.
        assertTrue(descending.remove(4));
        assertFalse(map.containsKey(4));
        assertThat(descending, Matchers.contains(3, 1));
    }
}
