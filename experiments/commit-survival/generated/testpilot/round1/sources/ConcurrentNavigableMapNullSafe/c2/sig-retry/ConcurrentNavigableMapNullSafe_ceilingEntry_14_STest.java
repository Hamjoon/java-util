package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#ceilingEntry(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_ceilingEntry_14_STest {

    @Test
    public void testCeilingEntry() {
        // Arrange: create a backing ConcurrentSkipListMap with a few entries
        ConcurrentSkipListMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "one");
        backing.put(3, "three");
        backing.put(5, "five");

        // Wrap it with the null‑safe implementation
        ConcurrentNavigableMapNullSafe<Integer, String> map =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // Act & Assert: key that is not present but has a higher entry
        Map.Entry<Integer, String> entry = map.ceilingEntry(2);
        assertNotNull("Ceiling entry for 2 should not be null", entry);
        assertThat(entry.getKey(), Matchers.is(3));
        assertThat(entry.getValue(), Matchers.is("three"));

        // Act & Assert: key that is exactly present
        entry = map.ceilingEntry(3);
        assertNotNull("Ceiling entry for 3 should not be null", entry);
        assertThat(entry.getKey(), Matchers.is(3));
        assertThat(entry.getValue(), Matchers.is("three"));

        // Act & Assert: key greater than any existing key
        entry = map.ceilingEntry(6);
        assertNull("Ceiling entry for 6 should be null (no higher key)", entry);

        // Act & Assert: null key – the null‑safe wrapper should return null rather than throwing NPE
        entry = map.ceilingEntry(null);
        assertNull("Ceiling entry for null key should be null (null‑safe behavior)", entry);
    }
}
