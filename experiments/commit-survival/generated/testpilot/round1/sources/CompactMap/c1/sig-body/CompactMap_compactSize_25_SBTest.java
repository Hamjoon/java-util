package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_compactSize_25_SBTest {

    // Subclass to expose the protected compactSize() method
    private static class TestCompactMap extends CompactMap<Object, Object> {
        public int getCompactSize() {
            return super.compactSize();
        }
    }

    @Test
    public void testCompactSize() {
        TestCompactMap map = new TestCompactMap();
        int size = map.getCompactSize();
        assertEquals("compactSize() should return the default value of 80", 80, size);
    }
}
