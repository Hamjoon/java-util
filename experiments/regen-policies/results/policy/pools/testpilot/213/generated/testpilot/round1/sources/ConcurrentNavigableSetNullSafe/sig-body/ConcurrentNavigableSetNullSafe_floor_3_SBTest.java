package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import java.util.concurrent.ConcurrentSkipListSet;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConcurrentNavigableSetNullSafe_floor_3_SBTest {

    @Test
    public void testFloor() {
        // Create a ConcurrentNavigableSetNullSafe wrapping a thread‑safe NavigableSet
        ConcurrentNavigableSetNullSafe<String> set =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        // Populate the set with a null element and several non‑null elements
        set.add(null);
        set.add("a");
        set.add("b");
        set.add("c");

        // floor(null) should return the stored null element
        assertThat(set.floor(null), nullValue());

        // Exact match returns the element itself
        assertThat(set.floor("a"), equalTo("a"));
        assertThat(set.floor("b"), equalTo("b"));
        assertThat(set.floor("c"), equalTo("c"));

        // Non‑existent element returns the greatest element less than the argument
        assertThat(set.floor("aa"), equalTo("a"));
        assertThat(set.floor("bb"), equalTo("b"));
        assertThat(set.floor("d"), equalTo("c"));

        // When the argument is less than any non‑null element, the null element (if present) is returned,
        // which is unmasked back to a real null
        assertThat(set.floor("0"), nullValue());

        // If the set did not contain a null element, floor for a too‑small argument would be null as well
        set.remove(null);
        assertThat(set.floor("0"), nullValue());
    }
}
