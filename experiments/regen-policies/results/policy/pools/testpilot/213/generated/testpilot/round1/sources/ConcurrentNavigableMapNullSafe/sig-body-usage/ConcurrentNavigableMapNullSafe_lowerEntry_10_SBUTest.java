package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.concurrent.ConcurrentNavigableMap;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConcurrentNavigableMapNullSafe_lowerEntry_10_SBUTest {

    @Test
    public void testLowerEntry() {
        // Arrange: create a map and populate it with a few entries
        ConcurrentNavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // Act & Assert: lowerEntry should return the greatest key strictly less than the supplied key
        Map.Entry<Integer, String> lowerForFour = map.lowerEntry(4);
        assertNotNull("lowerEntry(4) should not be null", lowerForFour);
        assertThat(lowerForFour.getKey(), Matchers.is(3));
        assertThat(lowerForFour.getValue(), Matchers.is("three"));

        // When the key is the smallest present key, lowerEntry must return null
        Map.Entry<Integer, String> lowerForOne = map.lowerEntry(1);
        assertNull("lowerEntry(1) should be null because there is no smaller key", lowerForOne);

        // When the key is null, the implementation masks the null key.
        // The masked null key is treated as the smallest possible key, so lowerEntry(null) must be null.
        Map.Entry<Integer, String> lowerForNull = map.lowerEntry(null);
        assertNull("lowerEntry(null) should be null because null is treated as the smallest key", lowerForNull);
    }
}
