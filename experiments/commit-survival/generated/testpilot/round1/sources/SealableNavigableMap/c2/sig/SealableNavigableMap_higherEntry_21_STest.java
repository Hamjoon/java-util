package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link SealableNavigableMap#higherEntry(Object)}.
 */
public class SealableNavigableMap_higherEntry_21_STest {

    @Test
    public void testHigherEntry() {
        // Arrange: create a mutable SealableNavigableMap and populate it.
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // Act & Assert: key that has a higher entry.
        Map.Entry<Integer, String> higher = map.higherEntry(2);
        assertNotNull("higherEntry(2) should not be null", higher);
        assertEquals("Key of higher entry should be 3", Integer.valueOf(3), higher.getKey());
        assertEquals("Value of higher entry should be \"three\"", "three", higher.getValue());

        // Act & Assert: key that is the greatest element – should return null.
        Map.Entry<Integer, String> none = map.higherEntry(5);
        assertNull("higherEntry(5) should be null because there is no higher key", none);

        // Act & Assert: key lower than the smallest element – should return the first entry.
        Map.Entry<Integer, String> firstHigher = map.higherEntry(0);
        assertNotNull(firstHigher);
        assertEquals(Integer.valueOf(1), firstHigher.getKey());
        assertEquals("one", firstHigher.getValue());

        // Act & Assert: key exactly equal to an existing key returns the next higher entry.
        Map.Entry<Integer, String> afterThree = map.higherEntry(3);
        assertNotNull(afterThree);
        assertEquals(Integer.valueOf(5), afterThree.getKey());
        assertEquals("five", afterThree.getValue());
    }
}
