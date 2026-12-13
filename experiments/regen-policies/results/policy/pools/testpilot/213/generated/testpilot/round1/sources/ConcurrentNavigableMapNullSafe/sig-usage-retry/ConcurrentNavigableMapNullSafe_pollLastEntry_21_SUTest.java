package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#pollLastEntry()}.
 */
public class ConcurrentNavigableMapNullSafe_pollLastEntry_21_SUTest {

    @Test
    public void testPollLastEntry() {
        // --------------------------------------------------------------------
        // Setup: a backing ConcurrentSkipListMap with a known ordering.
        // --------------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "one");
        backing.put(2, "two");
        backing.put(3, "three");

        // Wrap the backing map with the null‑safe implementation.
        ConcurrentNavigableMapNullSafe<Integer, String> map =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // --------------------------------------------------------------------
        // First poll: should return the entry with the highest key (3).
        // --------------------------------------------------------------------
        Map.Entry<Integer, String> e1 = map.pollLastEntry();
        assertNotNull("First pollLastEntry should not be null", e1);
        assertThat(e1.getKey(), Matchers.is(3));
        assertThat(e1.getValue(), Matchers.is("three"));
        assertThat("Backing map size after first poll", backing.size(), Matchers.is(2));
        assertThat("Highest key after first poll", backing.lastKey(), Matchers.is(2));

        // --------------------------------------------------------------------
        // Second poll: should return the next highest key (2).
        // --------------------------------------------------------------------
        Map.Entry<Integer, String> e2 = map.pollLastEntry();
        assertNotNull("Second pollLastEntry should not be null", e2);
        assertThat(e2.getKey(), Matchers.is(2));
        assertThat(e2.getValue(), Matchers.is("two"));
        assertThat("Backing map size after second poll", backing.size(), Matchers.is(1));
        assertThat("Highest key after second poll", backing.lastKey(), Matchers.is(1));

        // --------------------------------------------------------------------
        // Third poll: should return the remaining entry (1).
        // --------------------------------------------------------------------
        Map.Entry<Integer, String> e3 = map.pollLastEntry();
        assertNotNull("Third pollLastEntry should not be null", e3);
        assertThat(e3.getKey(), Matchers.is(1));
        assertThat(e3.getValue(), Matchers.is("one"));
        assertThat("Backing map should be empty after third poll", backing.isEmpty(), Matchers.is(true));

        // --------------------------------------------------------------------
        // Fourth poll: map is now empty, should return null.
        // --------------------------------------------------------------------
        Map.Entry<Integer, String> e4 = map.pollLastEntry();
        assertNull("pollLastEntry on an empty map should return null", e4);
    }
}
