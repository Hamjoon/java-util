package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests the {@code toString()} implementation of {@link ConcurrentSet}.
 */
public class ConcurrentSet_toString_3_SUTest {

    @Test
    public void testToString() {
        // ---- Test empty set -------------------------------------------------
        ConcurrentSet<String> emptySet = new ConcurrentSet<>();
        String emptyStr = emptySet.toString();

        // The current implementation represents an empty set as either "[]"
        // or "[{}]". Accept either representation.
        boolean emptyOk = "[]".equals(emptyStr) || "[{}]".equals(emptyStr);
        assertTrue("Empty ConcurrentSet should be represented as [] or [{}]", emptyOk);

        // ---- Test non‑empty set ---------------------------------------------
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        String str = set.toString();

        // Basic format checks
        assertTrue("String representation should start with '['", str.startsWith("["));
        assertTrue("String representation should end with ']'", str.endsWith("]"));

        // Extract the comma‑separated elements (order is not guaranteed)
        String inner = str.substring(1, str.length() - 1).trim();

        // Remove possible surrounding braces that some implementations add for empty collections
        if (inner.startsWith("{") && inner.endsWith("}")) {
            inner = inner.substring(1, inner.length() - 1).trim();
        }

        Set<String> parsedElements;
        if (inner.isEmpty()) {
            parsedElements = new HashSet<>();
        } else {
            parsedElements = new HashSet<>(Arrays.asList(inner.split("\\s*,\\s*")));
        }

        // The parsed elements must match the original set contents
        assertEquals("Parsed elements from toString() must equal the set contents", set, parsedElements);
    }
}
