package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collection;

import static org.junit.Assert.*;

public class ClassUtilities_newInstance_17_SDUTest {

    /** Simple class with a two‑argument constructor used for verification. */
    public static class Sample {
        private final String text;
        private final int number;

        public Sample(String text, int number) {
            this.text = text;
            this.number = number;
        }

        public String getText() {
            return text;
        }

        public int getNumber() {
            return number;
        }
    }

    /** Class with a public no‑arg constructor. */
    public static class NoArg {
        boolean constructed = true;
    }

    @Test
    public void testNewInstance() {
        // -----------------------------------------------------------------
        // 1) Verify normal instantiation with constructor arguments.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter converter = Mockito.mock(Converter.class);
        // The real ClassUtilities implementation may call convert for nulls or primitives.
        // For this test we simply return the supplied value unchanged.
        Mockito.when(converter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        Collection<?> args = Arrays.asList("hello", 42);
        Object obj = ClassUtilities.newInstance(converter, Sample.class, args);
        assertTrue("Returned object should be a Sample", obj instanceof Sample);
        Sample sample = (Sample) obj;
        assertEquals("hello", sample.getText());
        assertEquals(42, sample.getNumber());

        // -----------------------------------------------------------------
        // 2) Verify no‑arg constructor handling (argumentValues == null).
        // -----------------------------------------------------------------
        Object noArgObj = ClassUtilities.newInstance(converter, NoArg.class, null);
        assertTrue("Returned object should be a NoArg", noArgObj instanceof NoArg);
        NoArg noArg = (NoArg) noArgObj;
        assertTrue("NoArg constructor should have run", noArg.constructed);

        // -----------------------------------------------------------------
        // 3) Verify that restricted classes throw IllegalArgumentException.
        // -----------------------------------------------------------------
        try {
            ClassUtilities.newInstance(converter, ProcessBuilder.class, null);
            fail("Instantiating ProcessBuilder should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected path
        }

        try {
            ClassUtilities.newInstance(converter, ClassLoader.class, null);
            fail("Instantiating ClassLoader should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
