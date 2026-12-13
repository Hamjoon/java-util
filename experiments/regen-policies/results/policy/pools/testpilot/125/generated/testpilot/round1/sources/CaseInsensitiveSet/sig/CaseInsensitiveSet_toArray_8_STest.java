package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class CaseInsensitiveSet_toArray_8_STest {

    @Test
    public void testToArray() {
        // Create a case‑insensitive set and add elements with different capitalisation
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("CHERRY");
        // Adding a duplicate with different case must not increase the size
        set.add("apple");
        assertEquals(3, set.size());

        // 1) Pass an array of length 0 – a new array of the correct size should be created
        String[] arrZero = set.toArray(new String[0]);
        assertEquals(3, arrZero.length);
        assertThat(arrZero, Matchers.arrayContainingInAnyOrder("Apple", "banana", "CHERRY"));

        // 2) Pass a larger pre‑allocated array – the same array should be returned,
        //    the element after the last collection element must be set to null,
        //    and earlier elements must contain the set contents (order not required)
        String[] larger = new String[5];
        larger[3] = "preserve";
        larger[4] = "preserve2";

        String[] result = set.toArray(larger);
        // The method must return the supplied array instance
        assertSame(larger, result);
        // The slot immediately after the collection must be null
        assertNull(result[3]);
        // Elements after that must remain unchanged
        assertEquals("preserve2", result[4]);

        // Verify that the first three slots contain exactly the set elements (order independent)
        Set<String> firstThree = new HashSet<>(Arrays.asList(result).subList(0, 3));
        Set<String> expected = new HashSet<>(Arrays.asList("Apple", "banana", "CHERRY"));
        assertEquals(expected, firstThree);
    }
}
