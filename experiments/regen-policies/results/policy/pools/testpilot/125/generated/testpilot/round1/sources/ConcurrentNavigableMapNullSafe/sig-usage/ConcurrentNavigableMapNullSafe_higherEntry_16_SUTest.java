package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConcurrentNavigableMapNullSafe_higherEntry_16_SUTest {

    @Test
    public void testHigherEntry() {
        // Arrange: create a map with a known ordering
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");
        map.put(7, "seven");

        // Act & Assert: higherEntry should return the entry with the smallest key greater than the given key
        Map.Entry<Integer, String> higherThanThree = map.higherEntry(3);
        assertNotNull("higherEntry(3) should not be null", higherThanThree);
        assertThat(higherThanThree.getKey(), is(5));
        assertThat(higherThanThree.getValue(), is("five"));

        // When the key is the greatest, higherEntry must return null
        Map.Entry<Integer, String> higherThanSeven = map.higherEntry(7);
        assertNull("higherEntry(7) should be null because 7 is the greatest key", higherThanSeven);

        // When the key is not present but falls between existing keys
        Map.Entry<Integer, String> higherThanFour = map.higherEntry(4);
        assertNotNull("higherEntry(4) should not be null", higherThanFour);
        assertThat(higherThanFour.getKey(), is(5));
        assertThat(higherThanFour.getValue(), is("five"));

        // When the key is less than the smallest key, higherEntry should return the first entry
        Map.Entry<Integer, String> higherThanZero = map.higherEntry(0);
        assertNotNull("higherEntry(0) should not be null", higherThanZero);
        assertThat(higherThanZero.getKey(), is(1));
        assertThat(higherThanZero.getValue(), is("one"));
    }
}
