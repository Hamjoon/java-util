package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests for {@link ClassUtilities#newInstance(Converter, Class, java.util.Collection)}.
 */
public class ClassUtilities_newInstance_17_SBDTest {

    // Simple class with a no‑arg constructor
    public static class SampleNoArg {
        public SampleNoArg() { }
    }

    // Class with a single‑argument constructor (String)
    public static class SampleWithString {
        final String value;
        public SampleWithString(String value) {
            this.value = value;
        }
    }

    // Class with a primitive‑int constructor
    public static class SampleWithInt {
        final int num;
        public SampleWithInt(int num) {
            this.num = num;
        }
    }

    @Test
    public void testNewInstance() {
        // Mock Converter – default Mockito answer (null/zero) is sufficient for our tests
        Converter converter = Mockito.mock(Converter.class);

        // 1. No‑arg constructor, argument collection is null
        Object noArg = ClassUtilities.newInstance(converter, SampleNoArg.class, null);
        assertTrue(noArg instanceof SampleNoArg);

        // 2. Constructor with a String argument
        List<Object> stringArg = Collections.singletonList("hello");
        Object withString = ClassUtilities.newInstance(converter, SampleWithString.class, stringArg);
        assertTrue(withString instanceof SampleWithString);
        assertEquals("hello", ((SampleWithString) withString).value);

        // 3. Constructor with a primitive int argument
        List<Object> intArg = Collections.singletonList(123);
        Object withInt = ClassUtilities.newInstance(converter, SampleWithInt.class, intArg);
        assertTrue(withInt instanceof SampleWithInt);
        assertEquals(123, ((SampleWithInt) withInt).num);

        // 4. Attempt to instantiate an interface – should throw IllegalArgumentException
        try {
            ClassUtilities.newInstance(converter, Runnable.class, null);
            fail("Expected IllegalArgumentException when trying to instantiate an interface");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Cannot instantiate interface"));
        }
    }
}
