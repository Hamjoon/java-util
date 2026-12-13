package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.hamcrest.MatcherAssert;
import java.util.Map;
import java.util.TreeMap;

public class SealableNavigableMap_lowerEntry_15_SBTest {

    @Test
    public void testLowerEntry() {
        // Create a SealableNavigableMap backed by a TreeMap (natural ordering)
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>(new TreeMap<Integer, String>());

        // Populate the map with a few entries
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // lowerEntry should return the greatest entry strictly less than the given key

        // Case 1: key between existing keys
        Map.Entry<Integer, String> entry = map.lowerEntry(4);
        assertNotNull("lowerEntry(4) should not be null", entry);
        MatcherAssert.assertThat(entry.getKey(), is(3));
        MatcherAssert.assertThat(entry.getValue(), is("three"));

        // Case 2: key equal to an existing key (strictly lower, so should return previous entry)
        entry = map.lowerEntry(3);
        assertNotNull("lowerEntry(3) should not be null", entry);
        MatcherAssert.assertThat(entry.getKey(), is(1));
        MatcherAssert.assertThat(entry.getValue(), is("one"));

        // Case 3: key lower than any entry (should return null)
        entry = map.lowerEntry(0);
        assertNull("lowerEntry(0) should be null because no lower key exists", entry);

        // Case 4: key higher than all entries (should return the highest entry)
        entry = map.lowerEntry(10);
        assertNotNull("lowerEntry(10) should not be null", entry);
        MatcherAssert.assertThat(entry.getKey(), is(5));
        MatcherAssert.assertThat(entry.getValue(), is("five"));
    }
}
