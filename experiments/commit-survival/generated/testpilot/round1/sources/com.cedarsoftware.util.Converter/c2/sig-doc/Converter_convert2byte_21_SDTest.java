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

public class Converter_convert2byte_21_SDTest {

    @Test
    public void testConvert2byte() {
        // null should return 0
        assertEquals((byte) 0, Converter.convert2byte(null));

        // numeric types within byte range
        assertEquals((byte) 42, Converter.convert2byte(Integer.valueOf(42)));
        assertEquals((byte) -1, Converter.convert2byte(Long.valueOf(-1L)));
        assertEquals((byte) 5, Converter.convert2byte(Double.valueOf(5.9)));

        // numeric types outside byte range – expect Java casting semantics (truncation)
        assertEquals((byte) -126, Converter.convert2byte(Integer.valueOf(130))); // 130 -> -126

        // boolean conversion
        assertEquals((byte) 1, Converter.convert2byte(Boolean.TRUE));
        assertEquals((byte) 0, Converter.convert2byte(Boolean.FALSE));

        // character conversion (ASCII value)
        assertEquals((byte) 65, Converter.convert2byte(Character.valueOf('A')));

        // numeric strings
        assertEquals((byte) 123, Converter.convert2byte("123"));
        assertEquals((byte) 7, Converter.convert2byte(" 7 "));

        // non‑numeric string should throw NumberFormatException
        try {
            Converter.convert2byte("abc");
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException ignored) {
            // expected
        }
    }
}
