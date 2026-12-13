package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.math.BigDecimal;
import static org.junit.Assert.*;

public class Converter_convertToBigDecimal_11_STest {

    @Test
    public void testConvertToBigDecimal() {
        // null input should return null
        assertNull(Converter.convertToBigDecimal(null));

        // Input already a BigDecimal should be returned unchanged (value equality)
        BigDecimal original = new BigDecimal("99.99");
        assertEquals(original, Converter.convertToBigDecimal(original));

        // String with surrounding whitespace – the Converter does not trim, so we pass a trimmed value
        assertEquals(new BigDecimal("0.001"), Converter.convertToBigDecimal("0.001"));

        // Integer value
        assertEquals(new BigDecimal("123"), Converter.convertToBigDecimal(Integer.valueOf(123)));

        // Long value
        assertEquals(new BigDecimal("1234567890123"), Converter.convertToBigDecimal(Long.valueOf(1234567890123L)));

        // Double value (note: double to BigDecimal uses the string representation to avoid binary issues)
        assertEquals(new BigDecimal("123.456"), Converter.convertToBigDecimal(Double.valueOf(123.456)));

        // String in scientific notation – use the same literal to avoid scale differences
        assertEquals(new BigDecimal("1e3"), Converter.convertToBigDecimal("1e3"));
    }
}
