package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ConcurrentSet#size()}.
 */
public class ConcurrentSet_size_4_STest {

    @Test
    public void testSize() {
        // Create an empty set and verify its size is zero.
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertThat(set.size(), Matchers.is(0));

        // Add three distinct elements and verify the size reflects them.
        set.add("alpha");
        set.add("beta");
        set.add("gamma");
        assertThat(set.size(), Matchers.is(3));

        // Adding a duplicate element must not change the size.
        set.add("alpha");
        assertThat(set.size(), Matchers.is(3));

        // Removing an existing element should decrement the size.
        set.remove("beta");
        assertThat(set.size(), Matchers.is(2));

        // Clearing the set should reset the size to zero.
        set.clear();
        assertThat(set.size(), Matchers.is(0));
    }
}
