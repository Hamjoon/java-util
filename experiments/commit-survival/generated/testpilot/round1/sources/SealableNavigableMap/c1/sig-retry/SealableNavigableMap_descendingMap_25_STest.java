package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class SealableNavigableMap_descendingMap_25_STest {

    @Test
    public void testDescendingMap() {
        // Create a SealableNavigableMap and populate it with a known order
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>();
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");

        // Obtain the descending view
        NavigableMap<Integer, String> descending = map.descendingMap();

        // Verify that the view reports the reversed first/last keys
        assertEquals(Integer.valueOf(3), descending.firstKey());
        assertEquals(Integer.valueOf(1), descending.lastKey());

        // Verify iteration order is the reverse of the original map
        List<Integer> expectedOrder = Arrays.asList(3, 2, 1);
        List<Integer> actualOrder = new ArrayList<>();
        for (Map.Entry<Integer, String> e : descending.entrySet()) {
            actualOrder.add(e.getKey());
        }
        assertThat(actualOrder, is(expectedOrder));

        // Changes made through the descending view must affect the original map
        descending.put(4, "d");
        assertTrue(map.containsKey(4));
        assertEquals(Integer.valueOf(4), map.lastKey());

        // Removing via the descending view must also remove from the original map
        descending.remove(2);
        assertFalse(map.containsKey(2));
        assertFalse(descending.containsKey(2));

        // The size of both maps should stay in sync
        assertEquals(map.size(), descending.size());

        // Finally, ensure that the descending map is still a NavigableMap and
        // supports navigation methods such as lowerKey / higherKey in the reversed order
        assertEquals(Integer.valueOf(3), descending.lowerKey(4));   // key lower than 4 in descending order is 3
        assertEquals(Integer.valueOf(1), descending.higherKey(2)); // key higher than 2 in descending order is 1
    }
}
