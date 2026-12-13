package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_getOrdering_23_SBTest {

    @Test
    public void testGetOrdering() {
        // Create a concrete subclass that exposes the protected getOrdering() method
        class ExposedCompactMap extends CompactMap<Object, Object> {
            public String exposeGetOrdering() {
                return getOrdering();
            }
        }

        ExposedCompactMap map = new ExposedCompactMap();

        // By default a newly created CompactMap should report "unordered" ordering
        assertEquals("unordered", map.exposeGetOrdering());
    }
}
