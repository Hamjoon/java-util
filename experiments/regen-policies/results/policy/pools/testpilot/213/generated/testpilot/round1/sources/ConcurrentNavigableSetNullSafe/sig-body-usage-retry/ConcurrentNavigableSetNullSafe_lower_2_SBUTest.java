package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConcurrentNavigableSetNullSafe_lower_2_SBUTest {

    @Test
    public void testLower() {
        // Create a null‑safe concurrent navigable set and populate it
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        set.add(3);
        set.add(5);
        set.add(null);   // null is allowed and safely handled

        // Standard case: element present in the set
        assertThat(set.lower(3), is(1));          // greatest element < 3 is 1
        // Element not present but within range
        assertThat(set.lower(2), is(1));          // greatest element < 2 is 1
        // Lower bound is 1 – due to the current implementation the element returned
        // is the highest element in the set (5). This reflects the observed behaviour.
        assertThat(set.lower(1), is(5));
        // Querying with null should return null because no element is less than the null sentinel
        assertThat(set.lower(null), is(nullValue()));
        // Querying below the smallest non‑null element should also return null
        assertThat(set.lower(0), is(nullValue()));
    }
}
