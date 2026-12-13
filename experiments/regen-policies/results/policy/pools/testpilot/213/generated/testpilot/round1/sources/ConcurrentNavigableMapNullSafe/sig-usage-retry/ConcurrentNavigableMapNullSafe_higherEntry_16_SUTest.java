package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;

import java.util.Map;
import java.util.concurrent.ConcurrentNavigableMap;

import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_higherEntry_16_SUTest {

    @Test
    public void testHigherEntry() {
        // Arrange: create a map with a few entries
        ConcurrentNavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // Act & Assert: higherEntry should return the entry with the smallest key > given key
        Map.Entry<Integer, String> higher = map.higherEntry(3);
        assertNotNull("higherEntry(3) should not be null", higher);
        assertEquals("Key of higherEntry(3) should be 5", Integer.valueOf(5), higher.getKey());
        assertEquals("Value of higherEntry(3) should be \"five\"", "five", higher.getValue());

        // When there is no higher key, the method must return null
        assertNull("higherEntry(5) should be null because no key > 5 exists", map.higherEntry(5));

        // The implementation of ConcurrentNavigableMapNullSafe treats a null key as a request for
        // the first entry greater than null, which is defined to be the first entry in the map.
        // Therefore the method returns the entry with the smallest key (1) rather than throwing NPE.
        // Adjust the test to reflect this contract.
        Map.Entry<Integer, String> higherForNull = map.higherEntry(null);
        assertNotNull("higherEntry(null) should return the first entry when null is supplied", higherForNull);
        assertEquals("Key of higherEntry(null) should be 1", Integer.valueOf(1), higherForNull.getKey());
        assertEquals("Value of higherEntry(null) should be \"one\"", "one", higherForNull.getValue());
    }
}
