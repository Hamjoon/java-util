package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collection;

/**
 * Tests for {@link ClassUtilities#newInstance(Converter, Class, Collection)}.
 */
public class ClassUtilities_newInstance_17_STest {

    /** Simple class with a two‑arg constructor used for conversion testing. */
    public static class TwoArg {
        final String text;
        final int number;

        public TwoArg(String text, int number) {
            this.text = text;
            this.number = number;
        }
    }

    /** Simple class with a no‑arg constructor used for the empty‑collection case. */
    public static class NoArg {
        final String value = "default";
    }

    @Test
    public void testNewInstance() {
        // --------------------------------------------------------------------
        // 1. Test constructor with arguments – using a mocked Converter
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);

        // Converter should return the original String when target type is String
        Mockito.when(mockConverter.convert(Mockito.eq(String.class), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(1));

        // Converter should convert a String to Integer when target type is Integer
        Mockito.when(mockConverter.convert(Mockito.eq(Integer.class), Mockito.any()))
               .thenAnswer(invocation -> Integer.valueOf(invocation.getArgument(1).toString()));

        // Prepare argument values as raw strings (as they would come from e.g. JSON)
        Collection<?> args = Arrays.asList("hello", "123");

        // Invoke the method under test
        Object result = ClassUtilities.newInstance(mockConverter, TwoArg.class, args);
        assertTrue("Result should be an instance of TwoArg", result instanceof TwoArg);
        TwoArg twoArg = (TwoArg) result;
        assertEquals("hello", twoArg.text);
        assertEquals(123, twoArg.number);

        // Verify that the converter was called exactly twice with the expected target types
        Mockito.verify(mockConverter).convert(String.class, "hello");
        Mockito.verify(mockConverter).convert(Integer.class, "123");
        Mockito.verifyNoMoreInteractions(mockConverter);

        // --------------------------------------------------------------------
        // 2. Test no‑arg constructor – empty collection should trigger default ctor
        // --------------------------------------------------------------------
        // No conversion needed, so we can reuse the same mock (it will not be called)
        Object noArgResult = ClassUtilities.newInstance(mockConverter, NoArg.class, Arrays.asList());
        assertTrue("Result should be an instance of NoArg", noArgResult instanceof NoArg);
        NoArg noArg = (NoArg) noArgResult;
        assertEquals("default", noArg.value);

        // Ensure the mock converter was not invoked for the no‑arg case
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
