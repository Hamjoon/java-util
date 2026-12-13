package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveSet_containsAll_11_SDTest {

    @Test
    public void testContainsAll() {
        // Create a case‑insensitive set and populate it with mixed types
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("World");
        set.add(42);               // non‑String element
        set.add(null);             // allow nulls if the implementation does

        // 1. Collection with strings that differ only by case – should be true
        List<String> sameCaseDiff = Arrays.asList("hello", "WORLD");
        assertTrue("Set should contain all case‑insensitive strings", set.containsAll(sameCaseDiff));

        // 2. Collection containing a string not present – should be false
        List<String> missingString = Arrays.asList("hello", "planet");
        assertFalse("Set should not contain a missing string", set.containsAll(missingString));

        // 3. Collection with a non‑String element that is present – should be true
        List<Object> nonStringPresent = Collections.singletonList(42);
        assertTrue("Set should contain the non‑String element 42", set.containsAll(nonStringPresent));

        // 4. Collection with a non‑String element that is absent – should be false
        List<Object> nonStringMissing = Collections.singletonList(99);
        assertFalse("Set should not contain the non‑String element 99", set.containsAll(nonStringMissing));

        // 5. Null collection should throw NullPointerException
        try {
            set.containsAll(null);
            fail("Expected NullPointerException when collection is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
