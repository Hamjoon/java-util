package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import java.util.Map;
import java.util.TreeMap;
import static org.junit.Assert.*;

public class SealableNavigableMap_lowerEntry_15_SBTest {

    @Test
    public void testLowerEntry() {
        // Arrange: create a SealableNavigableMap with a few entries
        TreeMap<Integer, String> backing = new TreeMap<>();
        backing.put(1, "one");
        backing.put(3, "three");
        backing.put(5, "five");
        // Explicitly specify the generic types for the constructor to avoid inference issues
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>(backing);

        // Act & Assert: key that has a lower entry
        Map.Entry<Integer, String> entry = map.lowerEntry(4);
        assertNotNull("lowerEntry(4) should not be null", entry);
        assertEquals("lowerEntry(4) should have key 3", Integer.valueOf(3), entry.getKey());
        assertEquals("lowerEntry(4) should have value \"three\"", "three", entry.getValue());

        // Act & Assert: key that is exactly present – lowerEntry must be strictly lower
        assertNull("lowerEntry(1) should be null because there is no key < 1", map.lowerEntry(1));

        // Act & Assert: key smaller than any entry
        assertNull("lowerEntry(0) should be null because map's smallest key is 1", map.lowerEntry(0));

        // Act & Assert: key larger than the greatest entry
        entry = map.lowerEntry(10);
        assertNotNull("lowerEntry(10) should not be null", entry);
        assertEquals("lowerEntry(10) should have key 5", Integer.valueOf(5), entry.getKey());
        assertEquals("lowerEntry(10) should have value \"five\"", "five", entry.getValue());
    }
}
