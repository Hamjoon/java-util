package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link CaseInsensitiveSet#toArray(T[])}.
 */
public class CaseInsensitiveSet_toArray_8_STest {

    @Test
    public void testToArray() {
        // Create a case‑insensitive set and add elements with varying case.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("APPLE"); // duplicate, should be ignored because of case‑insensitivity

        // Verify the set size reflects the deduplication.
        assertEquals(2, set.size());

        // -------------------------------------------------
        // 1) toArray with a zero‑length array – a new array is created.
        // -------------------------------------------------
        String[] zeroLength = set.toArray(new String[0]);
        assertEquals(2, zeroLength.length);
        // The array must contain exactly the two stored values, order is not defined.
        assertThat(Arrays.asList(zeroLength), Matchers.containsInAnyOrder("Apple", "banana"));

        // -------------------------------------------------
        // 2) toArray with a larger pre‑allocated array – the same array is returned,
        //    populated with the set elements followed by a null sentinel.
        // -------------------------------------------------
        String[] larger = new String[5];
        // Fill with sentinel values to ensure they are overwritten or left untouched as expected.
        larger[0] = "sentinel1";
        larger[1] = "sentinel2";

        String[] result = set.toArray(larger);
        // The method should return the original array when it is large enough.
        assertSame(larger, result);

        // The first 'size' entries must be the set elements (order independent).
        List<String> firstElements = Arrays.asList(result).subList(0, set.size());
        assertThat(firstElements, Matchers.containsInAnyOrder("Apple", "banana"));

        // The element immediately after the last populated entry must be null.
        assertNull(result[set.size()]);
    }
}
