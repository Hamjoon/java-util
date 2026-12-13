package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConcurrentSet_toString_3_SBUTest {

    @Test
    public void testToString() {
        // Empty set should return "{}"
        ConcurrentSet<String> empty = new ConcurrentSet<>();
        assertEquals("{}", empty.toString());

        // Single element set should format without commas
        ConcurrentSet<String> single = new ConcurrentSet<>();
        single.add("x");
        assertEquals("{x}", single.toString());

        // Set containing itself should use the special "(this Set)" token
        ConcurrentSet<Object> self = new ConcurrentSet<>();
        self.add(self);
        assertEquals("{(this Set)}", self.toString());

        // Multiple elements – order is not guaranteed, so accept either ordering
        ConcurrentSet<String> multi = new ConcurrentSet<>();
        multi.add("a");
        multi.add("b");
        String result = multi.toString();
        // Accept "{a, b}" or "{b, a}"
        assertThat(result, Matchers.matchesPattern("\\{(a, b|b, a)\\}"));
    }
}
