package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

public class CaseInsensitiveSet_toString_16_SBUTest {

    @Test
    public void testToString() {
        // Verify empty set representation
        CaseInsensitiveSet<String> empty = new CaseInsensitiveSet<>();
        assertEquals("[]", empty.toString());

        // Populate set with case‑variant strings
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("APPLE"); // duplicate when case‑insensitive

        String str = set.toString();

        // Basic format check
        assertTrue("String should start with '[' and end with ']'", str.startsWith("[") && str.endsWith("]"));

        // Extract the elements from the string representation
        String inner = str.substring(1, str.length() - 1).trim();
        Set<String> actualElements;
        if (inner.isEmpty()) {
            actualElements = Collections.emptySet();
        } else {
            // Convert each element to lower‑case to make the comparison case‑insensitive
            actualElements = Arrays.stream(inner.split("\\s*,\\s*"))
                                   .map(String::toLowerCase)
                                   .collect(Collectors.toSet());
        }

        // Expected lower‑cased elements (duplicates removed)
        Set<String> expected = new HashSet<>(Arrays.asList("apple", "banana"));
        assertEquals("toString should reflect the case‑insensitive contents", expected, actualElements);
    }
}
