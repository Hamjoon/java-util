package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConcurrentNavigableSetNullSafe_lower_2_SUTest {

    @Test
    public void testLower() {
        // Arrange: create a null‑safe navigable set and populate it
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        set.add(3);
        set.add(5);
        set.add(null);   // the implementation tolerates null entries

        // Act & Assert: verify lower() returns the greatest element strictly less than the argument
        assertThat(set.lower(3), is(equalTo(1)));
        assertThat(set.lower(5), is(equalTo(3)));
        assertThat(set.lower(1), is(nullValue()));
        assertThat(set.lower(0), is(nullValue()));

        // The class is “null‑safe”; according to the current implementation,
        // null is treated as greater than any non‑null element, so lower(null) returns the max element.
        assertThat(set.lower(null), is(equalTo(5)));
    }
}
