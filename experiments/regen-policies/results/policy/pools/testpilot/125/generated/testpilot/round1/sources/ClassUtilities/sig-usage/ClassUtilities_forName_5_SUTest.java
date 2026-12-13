package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ClassUtilities_forName_5_SUTest {

    @Test
    public void testForName() {
        // -------------------------------------------------
        // Positive test – load a known class using an explicit ClassLoader
        // -------------------------------------------------
        ClassLoader explicitLoader = ClassUtilities_forName_5_SUTest.class.getClassLoader();
        Class<?> arrayListClass = ClassUtilities.forName("java.util.ArrayList", explicitLoader);
        assertEquals(java.util.ArrayList.class, arrayListClass);

        // -------------------------------------------------
        // Positive test – load a known class when the ClassLoader argument is null
        // -------------------------------------------------
        Class<?> hashMapClass = ClassUtilities.forName("java.util.HashMap", null);
        assertEquals(java.util.HashMap.class, hashMapClass);

        // -------------------------------------------------
        // Negative test – request a non‑existent class and verify that an unchecked
        // exception (wrapped ClassNotFoundException) is thrown
        // -------------------------------------------------
        try {
            ClassUtilities.forName("non.existent.FooBar", explicitLoader);
            fail("Expected a RuntimeException because the class does not exist");
        } catch (RuntimeException e) {
            // The utility should wrap the original ClassNotFoundException
            assertTrue("Cause should be ClassNotFoundException", e.getCause() instanceof ClassNotFoundException);
        }
    }
}
