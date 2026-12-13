package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConcurrentSet#toString()}.
 */
public class ConcurrentSet_toString_3_SBTest {

    @Test
    public void testToString() {
        // 1. Empty set should produce "{}"
        ConcurrentSet<String> empty = new ConcurrentSet<>();
        assertEquals("{}", empty.toString());

        // 2. Non‑empty set should be wrapped in braces and list elements separated by ", "
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add("beta");
        String result = set.toString();

        // Basic format checks
        assertTrue("Result must start with '{'", result.startsWith("{"));
        assertTrue("Result must end with '}'", result.endsWith("}"));
        // Both elements must appear (order is not guaranteed)
        assertThat(result, Matchers.allOf(
                Matchers.containsString("alpha"),
                Matchers.containsString("beta"),
                Matchers.containsString(", ")
        ));

        // 3. Set containing itself should render "(this Set)" for the self‑reference
        ConcurrentSet<Object> selfRef = new ConcurrentSet<>();
        selfRef.add(selfRef);
        String selfResult = selfRef.toString();
        assertEquals("{(this Set)}", selfResult);
    }
}
