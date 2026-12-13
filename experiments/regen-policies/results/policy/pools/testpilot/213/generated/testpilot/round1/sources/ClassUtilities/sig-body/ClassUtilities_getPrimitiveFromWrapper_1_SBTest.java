package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ClassUtilities_getPrimitiveFromWrapper_1_SBTest {

    @Test
    public void testGetPrimitiveFromWrapper() {
        // Wrapper types should map to their primitive equivalents
        assertEquals(boolean.class, ClassUtilities.getPrimitiveFromWrapper(Boolean.class));
        assertEquals(byte.class,    ClassUtilities.getPrimitiveFromWrapper(Byte.class));
        assertEquals(char.class,    ClassUtilities.getPrimitiveFromWrapper(Character.class));
        assertEquals(short.class,   ClassUtilities.getPrimitiveFromWrapper(Short.class));
        assertEquals(int.class,     ClassUtilities.getPrimitiveFromWrapper(Integer.class));
        assertEquals(long.class,    ClassUtilities.getPrimitiveFromWrapper(Long.class));
        assertEquals(float.class,   ClassUtilities.getPrimitiveFromWrapper(Float.class));
        assertEquals(double.class,  ClassUtilities.getPrimitiveFromWrapper(Double.class));

        // Non‑wrapper types should return null
        assertNull(ClassUtilities.getPrimitiveFromWrapper(String.class));
        assertNull(ClassUtilities.getPrimitiveFromWrapper(Object.class));

        // Null argument must cause an exception (as enforced by Convention.throwIfNull)
        try {
            ClassUtilities.getPrimitiveFromWrapper(null);
            fail("Expected an exception when passing null to getPrimitiveFromWrapper");
        } catch (Exception e) {
            // Verify that the exception message mentions the null‑check contract
            assertThat(e.getMessage(), Matchers.containsString("toType cannot be null"));
        }
    }
}
