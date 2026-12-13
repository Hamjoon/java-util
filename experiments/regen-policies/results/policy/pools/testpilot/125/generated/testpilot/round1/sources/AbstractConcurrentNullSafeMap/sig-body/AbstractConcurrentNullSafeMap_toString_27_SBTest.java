package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentNullSafeHashMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code toString()} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_toString_27_SBTest {

    @Test
    public void testToString() {
        // Verify that an empty map produces the standard empty representation.
        ConcurrentNullSafeHashMap<String, Integer> empty = new ConcurrentNullSafeHashMap<>();
        assertEquals("{}", empty.toString());

        // Populate a map with a couple of entries and verify the string contains them.
        ConcurrentNullSafeHashMap<String, Integer> map = new ConcurrentNullSafeHashMap<>();
        map.put("one", 1);
        map.put("two", 2);

        String result = map.toString();

        // The exact order is not guaranteed, so we only assert that the format and contents are correct.
        assertThat(result, Matchers.allOf(
                Matchers.startsWith("{"),
                Matchers.endsWith("}"),
                Matchers.containsString("one=1"),
                Matchers.containsString("two=2")
        ));
    }
}
