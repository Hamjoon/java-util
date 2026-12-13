package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentNullSafeHashMap;
import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractConcurrentNullSafeMap_toString_27_SBTest {

    @Test
    public void testToString() {
        // Use a concrete implementation of AbstractConcurrentNullSafeMap.
        AbstractConcurrentNullSafeMap<String, Integer> map = new ConcurrentNullSafeHashMap<>();

        // Populate the map with a few entries, including a null key and a null value
        // to verify that the null‑safe behaviour does not affect the string representation.
        map.put("one", 1);
        map.put("two", 2);
        map.put(null, 0);
        map.put("nullValue", null);

        // Expected string is produced by the same utility that the overridden toString()
        // method delegates to.
        String expected = MapUtilities.mapToString(map);

        // Verify that the overridden toString() returns exactly the same string.
        assertEquals(
                "AbstractConcurrentNullSafeMap#toString() should delegate to MapUtilities.mapToString()",
                expected,
                map.toString()
        );

        // Additionally, ensure the format contains the entries we added.
        // The exact format is implementation‑defined, but we can assert that each
        // key/value pair appears in the result.
        assertThat(map.toString(), allOf(
                containsString("one=1"),
                containsString("two=2"),
                containsString("null=0"),
                containsString("nullValue=null")
        ));
    }
}
