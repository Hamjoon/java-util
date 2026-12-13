package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#lowerEntry(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_lowerEntry_10_STest {

    @Test
    public void testLowerEntry() {
        // Arrange – create a null‑safe navigable map backed by a real concurrent map
        ConcurrentNavigableMapNullSafe<Integer, String> map =
                new ConcurrentNavigableMapNullSafe<Integer, String>(new ConcurrentSkipListMap<Integer, String>());

        // Populate the map with a few entries
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // Act & Assert – key that has a lower entry
        Map.Entry<Integer, String> lowerOf3 = map.lowerEntry(3);
        assertNotNull("lowerEntry(3) should not be null", lowerOf3);
        assertThat(lowerOf3.getKey(), Matchers.is(1));
        assertThat(lowerOf3.getValue(), Matchers.is("one"));

        // Act & Assert – key that does not exist but lies between existing keys
        Map.Entry<Integer, String> lowerOf4 = map.lowerEntry(4);
        assertNotNull("lowerEntry(4) should not be null", lowerOf4);
        assertThat(lowerOf4.getKey(), Matchers.is(3));
        assertThat(lowerOf4.getValue(), Matchers.is("three"));

        // Act & Assert – smallest key – there is no lower entry
        assertNull("lowerEntry(1) should be null because 1 is the smallest key", map.lowerEntry(1));

        // Act & Assert – key lower than any entry – should also be null
        assertNull("lowerEntry(0) should be null because no key is less than 0", map.lowerEntry(0));

        // Act & Assert – null key – the implementation is defined to be null‑safe, so it must return null
        assertNull("lowerEntry(null) should be null (null‑safe behavior)", map.lowerEntry(null));
    }
}
