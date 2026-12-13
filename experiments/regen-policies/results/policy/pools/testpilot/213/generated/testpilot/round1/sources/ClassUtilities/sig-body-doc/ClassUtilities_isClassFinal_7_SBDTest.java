package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;

public class ClassUtilities_isClassFinal_7_SBDTest {

    @Test
    public void testIsClassFinal() {
        // final class – should return true
        assertTrue("String is final", ClassUtilities.isClassFinal(String.class));

        // non‑final class – should return false
        assertFalse("ArrayList is not final", ClassUtilities.isClassFinal(ArrayList.class));

        // null argument – should throw NullPointerException
        try {
            ClassUtilities.isClassFinal(null);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
