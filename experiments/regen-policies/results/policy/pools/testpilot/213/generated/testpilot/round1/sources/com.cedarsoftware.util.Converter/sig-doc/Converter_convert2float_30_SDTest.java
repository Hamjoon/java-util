package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class Converter_convert2float_30_SDTest {

    @Test
    public void testConvert2float() {
        // null should return 0.0f
        assertEquals(0.0f, Converter.convert2float(null), 0.0f);

        // Integer conversion
        assertEquals(5.0f, Converter.convert2float(Integer.valueOf(5)), 0.0f);

        // Double conversion (allow a small delta for floating‑point rounding)
        assertEquals(3.14f, Converter.convert2float(Double.valueOf(3.14)), 0.0001f);

        // String numeric conversion
        assertEquals(2.5f, Converter.convert2float("2.5"), 0.0001f);

        // Boolean true should become 1.0f
        assertEquals(1.0f, Converter.convert2float(Boolean.TRUE), 0.0f);

        // Boolean false should become 0.0f
        assertEquals(0.0f, Converter.convert2float(Boolean.FALSE), 0.0f);

        // Non‑numeric string should throw NumberFormatException
        try {
            Converter.convert2float("not-a-number");
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException ignored) {
            // Expected exception
        }
    }
}
