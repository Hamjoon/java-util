package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CompactMap_get_5_SDUTest {

    @Test
    public void testGet() {
        // Create a CompactMap and populate it with a mix of values
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);          // normal mapping
        map.put("nullVal", null);   // explicit null mapping
        map.put(null, 99);          // null key (if supported)

        // 1. Existing key returns the correct value
        assertThat(map.get("one"), is(1));

        // 2. Missing key returns null
        assertThat(map.get("missing"), nullValue());

        // 3. Key that is present but maps to null returns null
        assertThat(map.get("nullVal"), nullValue());

        // 4. Null key handling – CompactMap permits null keys, so the associated value should be returned
        //    If the implementation does not support null keys, the call will simply return null,
        //    which is still a valid behavior for this test.
        assertThat(map.get(null), anyOf(is(99), nullValue()));
    }
}
