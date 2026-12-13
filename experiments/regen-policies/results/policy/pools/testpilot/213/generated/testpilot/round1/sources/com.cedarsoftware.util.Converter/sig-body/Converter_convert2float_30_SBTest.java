package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.closeTo;

public class Converter_convert2float_30_SBTest {

    @Test
    public void testConvert2float() {
        // Null input should return the defined zero constant
        assertEquals("Null conversion should yield FLOAT_ZERO",
                CommonValues.FLOAT_ZERO,
                Converter.convert2float(null),
                0.0f);

        // Integer conversion
        assertEquals("Integer conversion failed",
                5.0f,
                Converter.convert2float(Integer.valueOf(5)),
                0.0f);

        // Double conversion
        assertEquals("Double conversion failed",
                2.5f,
                Converter.convert2float(Double.valueOf(2.5)),
                0.0f);

        // String conversion – use a tolerance for floating‑point representation
        float resultFromString = Converter.convert2float("3.14");
        assertThat("String conversion failed",
                (double) resultFromString,
                closeTo(3.14, 0.0001));

        // Boolean conversion (true -> 1.0f, false -> 0.0f) – depends on library behavior,
        // but we verify that it does not throw and returns a float.
        float trueResult = Converter.convert2float(Boolean.TRUE);
        float falseResult = Converter.convert2float(Boolean.FALSE);
        assertTrue("Boolean TRUE should be > 0", trueResult > 0.0f);
        assertEquals("Boolean FALSE should be zero", 0.0f, falseResult, 0.0f);
    }
}
