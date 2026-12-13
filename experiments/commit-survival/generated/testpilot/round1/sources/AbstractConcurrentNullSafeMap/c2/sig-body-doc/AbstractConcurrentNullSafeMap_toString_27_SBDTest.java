package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentNullSafeHashMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractConcurrentNullSafeMap_toString_27_SBDTest {

    @Test
    public void testToString() {
        // 1. Empty map should be "{}"
        AbstractConcurrentNullSafeMap<Object, Object> map = new ConcurrentNullSafeHashMap<>();
        assertEquals("{}", map.toString());

        // 2. Single entry – deterministic order
        map.put("key", "value");
        assertEquals("{key=value}", map.toString());

        // 3. Self‑reference handling – both as key and as value
        map.clear();
        map.put(map, "val");
        map.put("k2", map);
        String result = map.toString();

        // The result must start with '{' and end with '}'
        assertThat(result, both(startsWith("{")).and(endsWith("}")));

        // It must contain the two expected mappings, order is not guaranteed
        assertThat(result, both(containsString("(this Map)=val"))
                         .and(containsString("k2=(this Map)")));

        // When both mappings are present they must be separated by ", "
        // Count occurrences of ", " – should be exactly one for two entries
        int commaCount = result.length() - result.replace(", ", "").length();
        assertEquals(1, commaCount);
    }
}
