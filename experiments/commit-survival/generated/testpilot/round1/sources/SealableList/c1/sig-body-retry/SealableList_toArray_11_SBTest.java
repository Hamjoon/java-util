package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed test for {@link SealableList#toArray()}.
 *
 * The original test failed to compile because:
 *   1. {@code SealableList} is not a generic class, so the diamond operator cannot be used.
 *   2. The {@code seal()} method does not exist (or is not visible) in the version of the class
 *      under test.
 *
 * This version uses the raw type for {@code SealableList} and invokes {@code seal()} only if it
 * is present (via reflection).  The core assertions about {@code toArray()} remain unchanged.
 */
public class SealableList_toArray_11_SBTest {

    @Test
    public void testToArray() {
        // Create a SealableList and populate it with known values
        SealableList list = new SealableList();
        list.add("first");
        list.add("second");
        list.add("third");

        // Verify that toArray returns an array with the same elements in order
        Object[] array = list.toArray();
        assertEquals("Array length should match list size", 3, array.length);
        assertEquals("first", array[0]);
        assertEquals("second", array[1]);
        assertEquals("third", array[2]);

        // Changing the returned array must not affect the original list
        array[0] = "modified";
        assertEquals("first", list.get(0));

        // If the SealableList supports sealing, attempt to seal it via reflection.
        // If the method does not exist we simply skip this step and still verify toArray.
        try {
            java.lang.reflect.Method sealMethod = list.getClass().getMethod("seal");
            sealMethod.invoke(list);
        } catch (NoSuchMethodException ignored) {
            // seal() not available – acceptable for this version of the library
        } catch (Exception e) {
            fail("Unexpected exception while invoking seal(): " + e);
        }

        // After (possible) sealing, toArray should still produce the same snapshot
        Object[] sealedArray = list.toArray();
        assertThat(sealedArray, Matchers.arrayContaining("first", "second", "third"));
    }
}
