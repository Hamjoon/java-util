package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_contains_5_SBTest {

    @Test
    public void testContains() {
        // Create a raw CaseInsensitiveSet (it works with Object values)
        CaseInsensitiveSet set = new CaseInsensitiveSet();

        // Add a mixed‑case string
        set.add("HeLLoWoRLd");

        // The set should report containment regardless of case
        assertTrue("Set should contain lower‑case version", set.contains("helloworld"));
        assertTrue("Set should contain upper‑case version", set.contains("HELLOWORLD"));
        assertTrue("Set should contain mixed‑case version", set.contains("HeLLoWoRLd"));

        // A different string should not be reported as contained
        assertFalse("Set should not contain a different string", set.contains("goodbye"));

        // Adding null should be supported and contain should recognise it
        set.add(null);
        assertTrue("Set should contain null after it has been added", set.contains(null));

        // Adding a non‑String object (e.g., an Integer) should be stored as‑is
        set.add(42);
        assertTrue("Set should contain the exact Integer object added", set.contains(42));
        // Case‑insensitivity must not affect non‑String objects
        assertFalse("Set should not treat Integer as a String key", set.contains("42"));
    }
}
