package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactCILinkedMap_isCaseInsensitive_2_STest {

    /**
     * Subclass that exposes the protected {@code isCaseInsensitive()} method as public.
     */
    private static class ExposedMap extends CompactCILinkedMap<String, String> {
        ExposedMap() {
            super(); // use the default constructor – the map is case‑insensitive by design
        }

        public boolean isCaseInsensitivePublic() {
            return isCaseInsensitive();
        }
    }

    @Test
    public void testIsCaseInsensitive() {
        // The CompactCILinkedMap is always case‑insensitive; verify that the flag reports true.
        ExposedMap map = new ExposedMap();
        assertTrue("Map should report case‑insensitive by default",
                map.isCaseInsensitivePublic());
    }
}
