package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_isClassFinal_7_SDUTest {

    @Test
    public void testIsClassFinal() {
        // final class should return true
        assertTrue("String is final", ClassUtilities.isClassFinal(String.class));
        // non‑final class should return false
        assertFalse("ArrayList is not final", ClassUtilities.isClassFinal(java.util.ArrayList.class));

        // null argument must throw NullPointerException
        try {
            ClassUtilities.isClassFinal(null);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
