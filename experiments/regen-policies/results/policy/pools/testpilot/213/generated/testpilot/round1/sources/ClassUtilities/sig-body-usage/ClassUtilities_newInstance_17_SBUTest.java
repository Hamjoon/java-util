package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link ClassUtilities#newInstance(Converter, Class, java.util.Collection)}.
 */
public class ClassUtilities_newInstance_17_SBUTest {

    /**
     * Verifies that {@code ClassUtilities.newInstance} can:
     * <ul>
     *   <li>Instantiate a regular class using a constructor with arguments.</li>
     *   <li>Instantiate a non‑static inner class, automatically creating the enclosing instance.</li>
     * </ul>
     */
    @Test
    public void testNewInstance() {
        // --------------------------------------------------------------------
        // Mock a Converter that simply returns the supplied value unchanged.
        // This is sufficient for the matching logic used by ClassUtilities.
        // --------------------------------------------------------------------
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // --------------------------------------------------------------------
        // 1) Regular class with a two‑argument constructor.
        // --------------------------------------------------------------------
        List<Object> sampleArgs = Arrays.asList("hello", 42);
        Sample sample = (Sample) ClassUtilities.newInstance(converter, Sample.class, sampleArgs);
        assertNotNull("Sample instance should not be null", sample);
        assertEquals("hello", sample.getText());
        assertEquals(42, sample.getNumber());

        // --------------------------------------------------------------------
        // 2) Non‑static inner class – the utility should create the outer
        //    instance automatically and then invoke the synthetic constructor.
        // --------------------------------------------------------------------
        Outer.Inner inner = (Outer.Inner) ClassUtilities.newInstance(converter, Outer.Inner.class, Collections.emptyList());
        assertNotNull("Inner instance should not be null", inner);
        assertNotNull("Enclosing Outer instance should be created", inner.getOuter());
        assertThat(inner.getOuter(), Matchers.instanceOf(Outer.class));
    }

    // ------------------------------------------------------------------------
    // Helper classes used by the test.
    // ------------------------------------------------------------------------

    /** Simple class with a constructor that takes a String and an int. */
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

    /** Outer class for testing non‑static inner class instantiation. */
    public static class Outer {
        public Outer() {
            // default constructor
        }

        /** Non‑static inner class – has an implicit reference to its Outer instance. */
        public class Inner {
            public Inner() {
                // no‑arg constructor; the synthetic constructor (Outer) is handled by ClassUtilities.
            }

            public Outer getOuter() {
                return Outer.this;
            }
        }
    }
}
