package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_isClassFinal_7_SBDUTest {

    @Test
    public void testIsClassFinal() {
        // final classes should return true
        assertTrue("String is final", ClassUtilities.isClassFinal(String.class));
        assertTrue("Integer is final", ClassUtilities.isClassFinal(Integer.class));

        // non‑final classes should return false
        assertFalse("ArrayList is not final", ClassUtilities.isClassFinal(java.util.ArrayList.class));
        assertFalse("AbstractList is not final", ClassUtilities.isClassFinal(java.util.AbstractList.class));

        // null argument must throw NullPointerException
        try {
            ClassUtilities.isClassFinal(null);
            fail("Expected NullPointerException when class argument is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
