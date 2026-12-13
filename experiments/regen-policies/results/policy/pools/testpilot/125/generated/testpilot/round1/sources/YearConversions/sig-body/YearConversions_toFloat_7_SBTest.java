package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toFloat(Object, Converter)}.
 * The method simply delegates to {@code toInt}, so we verify that the
 * returned {@code float} value matches the expected integer conversion
 * for a variety of inputs and that the supplied {@link Converter}
 * is used (or not used) as appropriate.
 */
public class YearConversions_toFloat_7_SBTest {

    @Test
    public void testToFloat() {
        // -----------------------------------------------------------------
        // 1) Verify that a mock Converter is consulted and its result is
        //    returned as a float.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        // When the converter is asked to convert the String "42" to Integer,
        // return the Integer 42.
        Mockito.when(mockConverter.convert(Mockito.eq("42"), Mockito.eq(Integer.class)))
               .thenReturn(42);

        float fromString = YearConversions.toFloat("42", mockConverter);
        assertEquals("Conversion via mock Converter should yield 42.0f", 42.0f, fromString, 0.0001f);
        // Verify that the mock was indeed called once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq("42"), Mockito.eq(Integer.class));

        // -----------------------------------------------------------------
        // 2) Verify that when the source object is already an Integer,
        //    the Converter is *not* invoked and the integer value is
        //    simply cast to float.
        // -----------------------------------------------------------------
        Converter unusedConverter = Mockito.mock(Converter.class);
        float fromInteger = YearConversions.toFloat(7, unusedConverter);
        assertEquals("Direct Integer input should be converted to 7.0f", 7.0f, fromInteger, 0.0001f);
        // No interaction with the converter should have occurred.
        Mockito.verifyZeroInteractions(unusedConverter);

        // -----------------------------------------------------------------
        // 3) Verify that a null source yields 0.0f (the behaviour of
        //    YearConversions.toInt for null). This also ensures the method
        //    does not throw a NullPointerException.
        // -----------------------------------------------------------------
        Converter nullSourceConverter = Mockito.mock(Converter.class);
        float fromNull = YearConversions.toFloat(null, nullSourceConverter);
        assertEquals("Null input should be converted to 0.0f", 0.0f, fromNull, 0.0001f);
        // The converter should not be called for a null source.
        Mockito.verifyZeroInteractions(nullSourceConverter);
    }
}
