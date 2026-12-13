package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;

public class ArrayUtilities_toArray_8_SBDUTest {

    @Test
    public void testToArray() {
        // ----- Normal non‑empty collection -----
        List<String> source = new ArrayList<>(Arrays.asList("alpha", "beta", "gamma"));
        String[] result = ArrayUtilities.toArray(String.class, source);

        // type check
        assertThat(result, Matchers.instanceOf(String[].class));
        // size check
        assertEquals(source.size(), result.length);
        // content check
        assertArrayEquals(source.toArray(new String[0]), result);

        // modify source after conversion – result must stay unchanged
        source.set(0, "delta");
        assertEquals("alpha", result[0]);

        // ----- Empty collection -----
        List<Integer> empty = Collections.emptyList();
        Integer[] emptyResult = ArrayUtilities.toArray(Integer.class, empty);
        assertThat(emptyResult, Matchers.instanceOf(Integer[].class));
        assertEquals(0, emptyResult.length);

        // ----- Null collection should throw NPE -----
        try {
            ArrayUtilities.toArray(Object.class, null);
            fail("Expected NullPointerException when collection is null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
