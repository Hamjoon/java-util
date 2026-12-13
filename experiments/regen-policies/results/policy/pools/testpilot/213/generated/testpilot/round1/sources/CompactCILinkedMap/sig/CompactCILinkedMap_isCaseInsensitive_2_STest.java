package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactCILinkedMap_isCaseInsensitive_2_STest {

    /**
     * Subclass that exposes the protected {@code isCaseInsensitive()} method as public.
     */
    private static class ExposedMap extends CompactCILinkedMap<String, String> {
        ExposedMap(boolean caseInsensitive) {
            super(caseInsensitive);
        }

        public boolean isCaseInsensitivePublic() {
            return isCaseInsensitive();
        }
    }

    @Test
    public void testIsCaseInsensitive() {
        // Case‑sensitive map (the flag is false)
        ExposedMap caseSensitive = new ExposedMap(false);
        assertFalse("Map should report case‑sensitive when constructed with false",
                caseSensitive.isCaseInsensitivePublic());

        // Case‑insensitive map (the flag is true)
        ExposedMap caseInsensitive = new ExposedMap(true);
        assertTrue("Map should report case‑insensitive when constructed with true",
                caseInsensitive.isCaseInsensitivePublic());
    }
}
