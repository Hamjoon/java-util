package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toFloat(Object, Converter)}.
 *
 * The {@code YearConversions} class is intended to convert a {@link java.time.Year}
 * instance to a {@code float}.  Supplying any other type results in a
 * {@link ClassCastException}.  This test verifies the correct behaviour for a
 * valid {@code Year}, for {@code null}, and that inappropriate input types
 * indeed throw the expected exception.
 */
public class YearConversions_toFloat_7_STest {

    @Test
    public void testToFloatWithYear() {
        Converter dummyConverter = Mockito.mock(Converter.class);
        // 1. java.time.Year instance → its numeric value as a float
        assertEquals(2023f,
                YearConversions.toFloat(java.time.Year.of(2023), dummyConverter),
                0.0f);
    }

    @Test
    public void testToFloatWithNull() {
        Converter dummyConverter = Mockito.mock(Converter.class);
        // 2. Null input → defined contract is to return 0.0f (null can be cast to Year)
        assertEquals(0f,
                YearConversions.toFloat(null, dummyConverter),
                0.0f);
    }

    @Test
    public void testToFloatWithInvalidTypes() {
        Converter dummyConverter = Mockito.mock(Converter.class);

        // 3. Integer (Number) → should throw ClassCastException
        try {
            YearConversions.toFloat(Integer.valueOf(1999), dummyConverter);
            fail("Expected ClassCastException for Integer input");
        } catch (ClassCastException ignored) {
        }

        // 4. Double (Number) → should throw ClassCastException
        try {
            YearConversions.toFloat(Double.valueOf(2020.5), dummyConverter);
            fail("Expected ClassCastException for Double input");
        } catch (ClassCastException ignored) {
        }

        // 5. String containing an integer → should throw ClassCastException
        try {
            YearConversions.toFloat("2005", dummyConverter);
            fail("Expected ClassCastException for String input");
        } catch (ClassCastException ignored) {
        }

        // 6. String containing a decimal number → should throw ClassCastException
        try {
            YearConversions.toFloat("2005.75", dummyConverter);
            fail("Expected ClassCastException for String input");
        } catch (ClassCastException ignored) {
        }
    }
}
