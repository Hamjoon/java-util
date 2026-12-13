package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class CompactCIHashMap_isCaseInsensitive_2_SBTest {

    // Subclass to expose the protected isCaseInsensitive() method
    private static class ExposedCompactCIHashMap<K, V> extends CompactCIHashMap<K, V> {
        public boolean exposeIsCaseInsensitive() {
            return super.isCaseInsensitive();
        }
    }

    @Test
    public void testIsCaseInsensitive() {
        ExposedCompactCIHashMap<String, String> map = new ExposedCompactCIHashMap<>();
        // The contract of CompactCIHashMap is that it is always case‑insensitive
        assertTrue("CompactCIHashMap should report being case‑insensitive", map.exposeIsCaseInsensitive());
    }
}
