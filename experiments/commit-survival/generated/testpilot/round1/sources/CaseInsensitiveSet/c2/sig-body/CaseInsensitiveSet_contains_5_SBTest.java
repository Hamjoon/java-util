package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_contains_5_SBTest {

    @Test
    public void testContains() {
        // Arrange: create a case‑insensitive set and add a known element
        CaseInsensitiveSet set = new CaseInsensitiveSet();
        set.add("HelloWorld");

        // Act & Assert: the same string in different cases should be reported as present
        assertTrue("Set should contain the exact string added", set.contains("HelloWorld"));
        assertTrue("Set should be case‑insensitive (lower case)", set.contains("helloworld"));
        assertTrue("Set should be case‑insensitive (upper case)", set.contains("HELLOWORLD"));
        assertTrue("Set should be case‑insensitive (mixed case)", set.contains("HeLlOwOrLd"));

        // Act & Assert: a different string should not be reported as present
        assertFalse("Set should not contain a string that was never added", set.contains("GoodbyeWorld"));

        // Act & Assert: non‑String objects should never be considered present
        assertFalse("Set should not contain an Integer even if its string representation matches", set.contains(123));
        assertFalse("Set should not contain a generic Object", set.contains(new Object()));
    }
}
