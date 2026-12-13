package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import java.util.Comparator;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SealableNavigableMap#comparator()}.
 */
public class SealableNavigableMap_comparator_9_STest {

    @Test
    public void testComparator() {
        // 1. Natural ordering – the comparator should be null.
        SealableNavigableMap<Integer, String> naturalMap = new SealableNavigableMap<Integer, String>();
        assertNull("Comparator should be null when the map uses natural ordering", naturalMap.comparator());

        // 2. Custom comparator – the same instance should be returned and it must behave as supplied.
        Comparator<Integer> reverse = Comparator.reverseOrder();
        SealableNavigableMap<Integer, String> customMap = new SealableNavigableMap<Integer, String>(reverse);

        Comparator<? super Integer> returned = customMap.comparator();
        assertNotNull("Comparator should not be null when a custom comparator is supplied", returned);
        // The map should return the exact comparator instance that was passed in.
        assertThat("Returned comparator should be the same instance as the one supplied",
                returned, Matchers.sameInstance(reverse));

        // Verify the comparator's behavior (reverse order).
        assertEquals("Comparator should order keys in reverse natural order",
                -1, returned.compare(2, 1));
        assertEquals("Comparator should order keys in reverse natural order",
                1, returned.compare(1, 2));
        assertEquals("Comparator should treat equal keys as equal",
                0, returned.compare(5, 5));
    }
}
