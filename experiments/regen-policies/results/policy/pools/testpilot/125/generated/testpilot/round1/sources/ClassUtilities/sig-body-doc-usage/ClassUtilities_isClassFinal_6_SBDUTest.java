package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;

public class ClassUtilities_isClassFinal_6_SBDUTest {

    @Test
    public void testIsClassFinal() {
        // A known final class
        assertTrue("String should be reported as final", ClassUtilities.isClassFinal(String.class));

        // A known non‑final class
        assertFalse("ArrayList should not be reported as final", ClassUtilities.isClassFinal(ArrayList.class));

        // Null argument must throw NullPointerException
        try {
            ClassUtilities.isClassFinal(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected behavior
        }
    }
}
