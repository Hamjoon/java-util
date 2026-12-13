package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_toString_3_SBUTest {

    @Test
    public void testToString() {
        // 1. Empty set should return "{}"
        ConcurrentSet<String> empty = new ConcurrentSet<>();
        assertEquals("Empty set string representation", "{}", empty.toString());

        // 2. Non‑empty set should contain all elements, order is not guaranteed
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add("beta");
        String result = set.toString();

        // Basic format checks
        assertTrue("Result should start with '{'", result.startsWith("{"));
        assertTrue("Result should end with '}'", result.endsWith("}"));
        // Both elements must appear somewhere inside the braces
        assertTrue("Result should contain 'alpha'", result.contains("alpha"));
        assertTrue("Result should contain 'beta'", result.contains("beta"));
        // The separator should be a comma followed by a space
        assertTrue("Result should contain ', ' separator", result.contains(", "));

        // 3. Set containing itself should render "(this Set)" for the self‑reference
        ConcurrentSet<Object> selfRef = new ConcurrentSet<>();
        selfRef.add(selfRef);
        String selfResult = selfRef.toString();
        assertTrue("Self‑reference should be rendered as '(this Set)'", selfResult.contains("(this Set)"));
        // Still must be wrapped in braces
        assertTrue("Self‑reference result should start with '{'", selfResult.startsWith("{"));
        assertTrue("Self‑reference result should end with '}'", selfResult.endsWith("}"));
    }
}
