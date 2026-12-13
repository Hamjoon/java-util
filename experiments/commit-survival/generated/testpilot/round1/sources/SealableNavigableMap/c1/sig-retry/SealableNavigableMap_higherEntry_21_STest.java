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
        // Arrange: create a map with a few ordered keys
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // Act & Assert: key that has a higher entry
        Map.Entry<Integer, String> entry = map.higherEntry(2);
        assertNotNull("higherEntry(2) should not be null", entry);
        assertEquals("higherEntry(2) should have key 3", Integer.valueOf(3), entry.getKey());
        assertEquals("higherEntry(2) should have value \"three\"", "three", entry.getValue());

        // Act & Assert: key that is the greatest element – should return null
        Map.Entry<Integer, String> nullEntry = map.higherEntry(5);
        assertNull("higherEntry(5) should be null because there is no higher key", nullEntry);

        // Act & Assert: key lower than the smallest element – should return the first entry
        Map.Entry<Integer, String> firstEntry = map.higherEntry(0);
        assertNotNull("higherEntry(0) should not be null", firstEntry);
        assertEquals("higherEntry(0) should have key 1", Integer.valueOf(1), firstEntry.getKey());
        assertEquals("higherEntry(0) should have value \"one\"", "one", firstEntry.getValue());
    }
}
