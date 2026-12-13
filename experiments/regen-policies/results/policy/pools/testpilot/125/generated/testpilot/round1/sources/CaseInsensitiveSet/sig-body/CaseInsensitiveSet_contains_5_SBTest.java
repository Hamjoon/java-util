package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public class CaseInsensitiveSet_contains_5_SBTest {

    @Test
    public void testContains() {
        // Create a case‑insensitive set and add a mixed‑case element
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("HeLLo");

        // The same element in different cases should be reported as present
        assertThat(set.contains("hello"), is(true));
        assertThat(set.contains("HELLO"), is(true));
        assertThat(set.contains("HeLLo"), is(true));

        // An element that was never added must not be reported as present
        assertThat(set.contains("world"), is(false));

        // A non‑String object should never be considered contained
        assertThat(set.contains(123), is(false));

        // Adding a null element and checking containment (if supported)
        set.add(null);
        assertThat(set.contains(null), is(true));
    }
}
