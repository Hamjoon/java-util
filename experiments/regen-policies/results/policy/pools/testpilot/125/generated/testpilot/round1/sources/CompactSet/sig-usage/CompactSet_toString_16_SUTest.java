package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Iterator;

/**
 * Tests for {@link CompactSet#toString()}.
 */
public class CompactSet_toString_16_SUTest {

    @Test
    public void testToString() {
        // Empty set should produce "[]"
        CompactSet<String> empty = new CompactSet<>();
        assertEquals("[]", empty.toString());

        // Populate a set with known elements
        CompactSet<Integer> set = new CompactSet<>();
        set.add(10);
        set.add(20);
        set.add(30);

        // The string representation must start with '[' and end with ']'
        String s = set.toString();
        assertThat(s, Matchers.startsWith("["));
        assertThat(s, Matchers.endsWith("]"));

        // It must contain each element's toString representation, separated by ", "
        // Since CompactSet does not guarantee ordering, we verify presence rather than exact order.
        assertThat(s, Matchers.containsString("10"));
        assertThat(s, Matchers.containsString("20"));
        assertThat(s, Matchers.containsString("30"));

        // Verify that the commas appear the correct number of times (size-1)
        int commaCount = 0;
        for (char c : s.toCharArray()) {
            if (c == ',') commaCount++;
        }
        assertEquals(set.size() - 1, commaCount);

        // Additionally, ensure that iterating over the set yields the same elements that appear in the string.
        // This guards against accidental duplication or omission.
        for (Iterator<Integer> it = set.iterator(); it.hasNext(); ) {
            Integer element = it.next();
            assertThat(s, Matchers.containsString(element.toString()));
        }
    }
}
