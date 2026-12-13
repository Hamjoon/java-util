package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link SealableNavigableMap#higherEntry(Object)}.
 */
public class SealableNavigableMap_higherEntry_21_SBTest {

    @Test
    public void testHigherEntry() {
        // Arrange: create a SealableNavigableMap with a few ordered entries
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // Act & Assert: higherEntry should return the next greater key
        Map.Entry<Integer, String> entry = map.higherEntry(3);
        assertNotNull("higherEntry(3) should not be null", entry);
        assertEquals("Key of higherEntry(3) should be 5", Integer.valueOf(5), entry.getKey());
        assertEquals("Value of higherEntry(3) should be \"five\"", "five", entry.getValue());

        // Act & Assert: when there is no higher key, null is returned
        Map.Entry<Integer, String> noEntry = map.higherEntry(5);
        assertNull("higherEntry(5) should be null because there is no greater key", noEntry);
    }
}
