package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_compactSize_11_SBTest {

    // Subclass that exposes the protected compactSize() method for testing
    private static class TestCompactSet<E> extends CompactSet<E> {
        int getCompactSize() {
            return super.compactSize();
        }
    }

    @Test
    public void testCompactSize() {
        TestCompactSet<Object> set = new TestCompactSet<>();
        // The default implementation of compactSize() returns 80
        assertEquals("compactSize() should return the default value 80", 80, set.getCompactSize());
    }
}
