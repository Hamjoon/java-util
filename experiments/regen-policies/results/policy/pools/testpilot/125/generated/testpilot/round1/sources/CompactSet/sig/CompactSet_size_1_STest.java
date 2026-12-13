package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class CompactSet_size_1_STest {

    @Test
    public void testSize() {
        // Create an empty CompactSet
        CompactSet<String> set = new CompactSet<>();

        // Verify initial size is zero
        assertThat(set.size(), is(0));

        // Add three distinct elements
        set.add("alpha");
        set.add("beta");
        set.add("gamma");
        assertThat(set.size(), is(3));

        // Adding a duplicate element must not change the size
        set.add("alpha");
        assertThat(set.size(), is(3));

        // Remove one element and verify size decreases
        set.remove("beta");
        assertThat(set.size(), is(2));

        // Clear the set and verify size returns to zero
        set.clear();
        assertThat(set.size(), is(0));
    }
}
