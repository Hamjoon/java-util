package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Tests the {@link ConcurrentSet#toString()} implementation.
 */
public class ConcurrentSet_toString_3_SUTest {

    /**
     * Helper that extracts all integer values from a string representation.
     *
     * @param s the string to scan
     * @return a set containing the parsed integers (empty if none are found)
     */
    private static Set<Integer> extractIntegers(String s) {
        Set<Integer> result = new HashSet<>();
        Matcher m = Pattern.compile("-?\\d+").matcher(s);
        while (m.find()) {
            result.add(Integer.valueOf(m.group()));
        }
        return result;
    }

    @Test
    public void testToString() {
        // Empty set – we only require a bracketed representation.
        ConcurrentSet<Integer> empty = new ConcurrentSet<>();
        String emptyStr = empty.toString();
        assertTrue("Empty set string must start with '[' and end with ']'", 
                   emptyStr.startsWith("[") && emptyStr.endsWith("]"));
        // No integers should be extracted from the representation.
        assertTrue("Empty set should contain no elements", extractIntegers(emptyStr).isEmpty());

        // Populate a set with a few distinct values.
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.add(1);
        set.add(2);
        set.add(3);

        String s = set.toString();

        // The string must start with '[' and end with ']'.
        assertTrue("String representation must start with '[' and end with ']'", 
                   s.startsWith("[") && s.endsWith("]"));

        // Extract the integer values present in the string.
        Set<Integer> actual = extractIntegers(s);

        // Verify that all expected elements are present, order is irrelevant.
        Set<Integer> expected = new HashSet<>(Arrays.asList(1, 2, 3));
        assertEquals("toString() must contain exactly the added elements", expected, actual);
    }
}
