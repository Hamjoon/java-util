package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

public class ClassUtilities_isClassFinal_6_SUTest {

    @Test
    public void testIsClassFinal() {
        // final classes – should return true
        assertTrue("String should be final", ClassUtilities.isClassFinal(String.class));
        assertTrue("Integer should be final", ClassUtilities.isClassFinal(Integer.class));

        // non‑final classes / interfaces – should return false
        assertFalse("ArrayList should not be final", ClassUtilities.isClassFinal(ArrayList.class));
        assertFalse("List (interface) should not be final", ClassUtilities.isClassFinal(List.class));

        // null argument – expected to throw NPE (as per typical contract)
        try {
            ClassUtilities.isClassFinal(null);
            fail("Calling isClassFinal(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }
}
