package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toFloat(Object, Converter)}.
 */
public class YearConversions_toFloat_7_STest {

    @Test
    public void testToFloat() {
        // Create a dummy Converter – the implementation under test does not need to call it for the
        // simple conversion scenarios we are exercising.
        Converter dummyConverter = Mockito.mock(Converter.class);

        // 1. java.time.Year instance → its numeric value as a float
        assertEquals(2023f,
                YearConversions.toFloat(java.time.Year.of(2023), dummyConverter),
                0.0f);

        // 2. Integer (Number) → float value of the number
        assertEquals(1999f,
                YearConversions.toFloat(Integer.valueOf(1999), dummyConverter),
                0.0f);

        // 3. Double (Number) → float value of the number (possible loss of precision is acceptable)
        assertEquals(2020.5f,
                YearConversions.toFloat(Double.valueOf(2020.5), dummyConverter),
                0.0f);

        // 4. String containing an integer → parsed as float
        assertEquals(2005f,
                YearConversions.toFloat("2005", dummyConverter),
                0.0f);

        // 5. String containing a decimal number → parsed as float
        assertEquals(2005.75f,
                YearConversions.toFloat("2005.75", dummyConverter),
                0.0f);

        // 6. Null input → defined contract is to return 0.0f (the library treats null as zero for primitives)
        assertEquals(0f,
                YearConversions.toFloat(null, dummyConverter),
                0.0f);
    }
}
