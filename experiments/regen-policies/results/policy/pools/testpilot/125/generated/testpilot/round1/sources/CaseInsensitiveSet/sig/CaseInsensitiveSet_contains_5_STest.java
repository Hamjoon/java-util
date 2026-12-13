package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CaseInsensitiveSet_contains_5_STest {

    @Test
    public void testContains() {
        // Create a case‑insensitive set and populate it with a mixture of values
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        set.add("HelloWorld");
        set.add("TeSt");
        set.add(42);               // non‑String element
        set.add(null);             // explicit null entry

        // Exact case matches
        assertTrue("Exact case should be found", set.contains("HelloWorld"));
        assertTrue("Exact case should be found", set.contains("TeSt"));
        assertTrue("Exact integer should be found", set.contains(42));
        assertTrue("Explicit null should be found", set.contains(null));

        // Different case matches – the core functionality under test
        assertTrue("Different case should be found (lowercase)", set.contains("helloworld"));
        assertTrue("Different case should be found (mixed case)", set.contains("hElLoWoRlD"));
        assertTrue("Different case should be found (uppercase)", set.contains("TEST"));

        // Non‑existent values
        assertFalse("Non‑existent string should not be found", set.contains("missing"));
        assertFalse("Non‑existent integer should not be found", set.contains(99));

        // Null handling when null is not present
        set.remove(null);
        assertFalse("Null should not be found after removal", set.contains(null));
    }
}
