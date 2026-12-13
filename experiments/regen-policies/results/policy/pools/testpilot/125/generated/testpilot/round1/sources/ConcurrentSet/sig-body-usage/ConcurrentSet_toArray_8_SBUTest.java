package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.List;

/**
 * Tests the {@link ConcurrentSet#toArray()} implementation, especially the handling of
 * {@code null} values which are stored internally as {@code NullSentinel.NULL_ITEM}
 * and must be converted back to {@code null} in the resulting array.
 */
public class ConcurrentSet_toArray_8_SBUTest {

    @Test
    public void testToArray() {
        // Arrange: create a set with a mix of normal values and a null
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add(null);
        set.add("beta");

        // Act: obtain the array representation
        Object[] array = set.toArray();

        // Assert: array length matches the set size
        assertEquals("Array length should equal set size", 3, array.length);

        // Assert: the array contains exactly the elements we added, including null,
        // order is not guaranteed for a set, so we use a matcher that ignores order.
        List<Object> asList = Arrays.asList(array);
        assertThat("Array should contain all inserted elements (including null)",
                asList,
                Matchers.containsInAnyOrder("alpha", null, "beta"));

        // Additional sanity check: ensure that the null element is really null,
        // not a placeholder object.
        boolean foundNull = false;
        for (Object o : array) {
            if (o == null) {
                foundNull = true;
                break;
            }
        }
        assertTrue("Array must contain a null element", foundNull);

        // Verify that mutating the returned array does not affect the original set
        array[0] = "modified";
        assertTrue("Set should still contain the original element 'alpha'",
                set.contains("alpha"));
        assertFalse("Set should not contain the string 'modified' that was only placed in the array",
                set.contains("modified"));
    }
}
