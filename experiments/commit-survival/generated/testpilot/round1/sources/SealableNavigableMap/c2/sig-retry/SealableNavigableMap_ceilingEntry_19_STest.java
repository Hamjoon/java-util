package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;

/**
 * Tests for {@link SealableNavigableMap#ceilingEntry(Object)}.
 */
public class SealableNavigableMap_ceilingEntry_19_STest {

    @Test
    public void testCeilingEntry() {
        // Arrange: create a mutable SealableNavigableMap and populate it
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // Act & Assert: key that falls between existing keys
        Map.Entry<Integer, String> entry = map.ceilingEntry(2);
        assertNotNull("Ceiling entry for 2 should not be null", entry);
        assertThat(entry.getKey(), Matchers.is(3));
        assertThat(entry.getValue(), Matchers.is("three"));

        // Act & Assert: key that exactly matches an existing entry
        entry = map.ceilingEntry(5);
        assertNotNull("Ceiling entry for 5 should not be null", entry);
        assertThat(entry.getKey(), Matchers.is(5));
        assertThat(entry.getValue(), Matchers.is("five"));

        // Act & Assert: key greater than any existing key should return null
        entry = map.ceilingEntry(6);
        assertNull("Ceiling entry for 6 should be null because no higher key exists", entry);
    }
}
