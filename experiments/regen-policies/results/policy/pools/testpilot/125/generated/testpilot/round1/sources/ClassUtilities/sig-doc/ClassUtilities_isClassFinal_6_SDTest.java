package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ClassUtilities_isClassFinal_6_SDTest {

    @Test
    public void testIsClassFinal() {
        // A known final class – should return true
        assertTrue("String is final", ClassUtilities.isClassFinal(String.class));

        // A known non‑final class – should return false
        assertFalse("ArrayList is not final", ClassUtilities.isClassFinal(java.util.ArrayList.class));

        // Passing null must throw NullPointerException
        try {
            ClassUtilities.isClassFinal(null);
            fail("Expected NullPointerException when argument is null");
        } catch (NullPointerException expected) {
            // success – exception expected
        }
    }
}
