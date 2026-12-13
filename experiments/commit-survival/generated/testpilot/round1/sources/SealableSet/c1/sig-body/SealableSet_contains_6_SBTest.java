package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link SealableSet#contains(Object)} method.
 */
public class SealableSet_contains_6_SBTest {

    @Test
    public void testContains() {
        // Create a SealableSet and populate it
        SealableSet<String> set = new SealableSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Positive cases – elements that were added must be reported as present
        assertThat(set.contains("alpha"), is(true));
        assertThat(set.contains("beta"), is(true));
        assertThat(set.contains("gamma"), is(true));

        // Negative cases – elements that were not added must be reported as absent
        assertThat(set.contains("delta"), is(false));
        assertThat(set.contains(""), is(false));
        assertThat(set.contains(null), is(false));

        // Seal the set and verify that contains still works correctly
        set.seal();   // assuming SealableSet provides a seal() method
        assertThat(set.contains("alpha"), is(true));
        assertThat(set.contains("delta"), is(false));
    }
}
