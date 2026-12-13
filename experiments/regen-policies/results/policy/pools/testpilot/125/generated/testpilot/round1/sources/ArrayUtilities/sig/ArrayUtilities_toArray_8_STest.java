package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ArrayUtilities_toArray_8_STest {

    @Test
    public void testToArray() {
        // Test with a non‑empty collection of Strings
        List<String> stringList = Arrays.asList("alpha", "beta", "gamma");
        String[] stringArray = ArrayUtilities.toArray(String.class, stringList);
        // Verify the returned array is of the correct runtime type
        assertThat(stringArray, instanceOf(String[].class));
        // Verify length and contents
        assertEquals(stringList.size(), stringArray.length);
        assertArrayEquals(stringList.toArray(new String[0]), stringArray);

        // Test with an empty collection of Integers
        List<Integer> emptyIntList = Collections.emptyList();
        Integer[] emptyIntArray = ArrayUtilities.toArray(Integer.class, emptyIntList);
        // Should be an empty array of the correct type
        assertThat(emptyIntArray, instanceOf(Integer[].class));
        assertEquals(0, emptyIntArray.length);

        // Test casting to a super‑type (Number) with a collection of Integers
        List<Integer> intList = Arrays.asList(1, 2, 3);
        Number[] numberArray = ArrayUtilities.toArray(Number.class, intList);
        assertThat(numberArray, instanceOf(Number[].class));
        assertEquals(intList.size(), numberArray.length);
        // Verify each element is the same Integer instance (as Number)
        for (int i = 0; i < intList.size(); i++) {
            assertEquals(intList.get(i), numberArray[i]);
        }
    }
}
