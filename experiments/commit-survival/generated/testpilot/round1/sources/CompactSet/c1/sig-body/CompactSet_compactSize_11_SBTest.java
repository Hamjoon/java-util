package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_compactSize_11_SBTest {

    // Subclass to expose the protected compactSize() method
    private static class TestCompactSet<E> extends CompactSet<E> {
        int getCompactSize() {
            return super.compactSize();
        }
    }

    @Test
    public void testCompactSize() {
        TestCompactSet<Object> set = new TestCompactSet<>();
        int size = set.getCompactSize();
        assertEquals("compactSize() should return the constant value 80", 80, size);
    }
}
