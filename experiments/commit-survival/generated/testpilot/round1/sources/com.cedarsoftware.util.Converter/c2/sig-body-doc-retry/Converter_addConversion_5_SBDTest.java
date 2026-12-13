package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converter#addConversion(Class, Class, Convert)}.
 */
public class Converter_addConversion_5_SBDTest {

    @Test
    public void testAddConversion() throws Exception {
        // -----------------------------------------------------------------
        // 1) Obtain a fresh Converter instance via reflection (the ctor is private)
        // -----------------------------------------------------------------
        java.lang.reflect.Constructor<Converter> ctor = Converter.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        Converter converter = ctor.newInstance();

        // -----------------------------------------------------------------
        // 2) Add a conversion from Integer -> String using a Mockito mock.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Convert<Integer> mockConversion = (Convert<Integer>) Mockito.mock(Convert.class);
        Mockito.when(mockConversion.convert(Mockito.any()))
               .thenAnswer(invocation -> "Number:" + invocation.getArgument(0));

        // The first addition should return null (no previous conversion)
        Convert<?> prior = converter.addConversion(Integer.class, String.class, mockConversion);
        assertNull("First addition should return null", prior);

        // Verify that the conversion is actually used by the Converter
        String firstResult = converter.convert(42, String.class);
        assertEquals("Number:42", firstResult);
        Mockito.verify(mockConversion, Mockito.times(1)).convert(42);

        // -----------------------------------------------------------------
        // 3) Add a second conversion for the same source/target pair.
        //    The method should return the previously registered conversion.
        // -----------------------------------------------------------------
        Convert<Integer> secondConversion = src -> "Alt:" + src;
        Convert<?> priorSecond = converter.addConversion(Integer.class, String.class, secondConversion);
        assertSame("Second addition should return the previously registered conversion",
                mockConversion, priorSecond);

        // The new conversion should now be in effect
        String secondResult = converter.convert(7, String.class);
        assertEquals("Alt:7", secondResult);
    }
}
