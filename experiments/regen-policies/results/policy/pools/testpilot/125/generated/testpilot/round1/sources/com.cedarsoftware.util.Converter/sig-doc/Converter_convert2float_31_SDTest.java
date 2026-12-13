package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2float_31_SDTest {

    @Test
    public void testConvert2float() {
        // null should be converted to 0.0f
        assertEquals(0.0f, Converter.convert2float(null), 0.0f);

        // Integer conversion
        assertEquals(5.0f, Converter.convert2float(Integer.valueOf(5)), 0.0f);

        // Long conversion
        assertEquals(123456789L, (long) Converter.convert2float(Long.valueOf(123456789L)), 0L);

        // Double conversion (note possible rounding)
        assertEquals(2.5f, Converter.convert2float(Double.valueOf(2.5)), 0.00001f);

        // Float conversion (identity)
        assertEquals(3.14f, Converter.convert2float(Float.valueOf(3.14f)), 0.00001f);

        // String numeric conversion
        assertEquals(9.99f, Converter.convert2float("9.99"), 0.00001f);

        // BigDecimal conversion
        assertEquals(1.23f, Converter.convert2float(new java.math.BigDecimal("1.23")), 0.00001f);

        // Boolean true should be converted to 1.0f, false to 0.0f (as per typical conversion rules)
        assertEquals(1.0f, Converter.convert2float(Boolean.TRUE), 0.0f);
        assertEquals(0.0f, Converter.convert2float(Boolean.FALSE), 0.0f);
    }
}
