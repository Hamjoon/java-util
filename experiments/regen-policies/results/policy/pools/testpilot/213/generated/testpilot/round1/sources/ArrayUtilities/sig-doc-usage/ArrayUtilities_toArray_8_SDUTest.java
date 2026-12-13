package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link ArrayUtilities#toArray(Class, java.util.Collection)}.
 */
public class ArrayUtilities_toArray_8_SDUTest {

    @Test
    public void testToArray() {
        // ----- non‑empty collection -------------------------------------------------
        List<String> source = Arrays.asList("alpha", "beta", "gamma");
        String[] result = ArrayUtilities.toArray(String.class, source);

        // correct component type
        assertEquals("Component type must be String", String.class, result.getClass().getComponentType());

        // correct size and order
        assertEquals("Array length must match collection size", source.size(), result.length);
        assertThat("Array contents must match source list", result, arrayContaining("alpha", "beta", "gamma"));

        // modifications to the source after conversion must not affect the array
        source.set(0, "delta");
        assertEquals("Array must be independent of source list", "alpha", result[0]);

        // ----- empty collection -----------------------------------------------------
        List<Integer> empty = Collections.emptyList();
        Integer[] emptyResult = ArrayUtilities.toArray(Integer.class, empty);

        // component type still correct
        assertEquals("Component type must be Integer", Integer.class, emptyResult.getClass().getComponentType());

        // length must be zero
        assertEquals("Empty collection should produce empty array", 0, emptyResult.length);
    }
}
