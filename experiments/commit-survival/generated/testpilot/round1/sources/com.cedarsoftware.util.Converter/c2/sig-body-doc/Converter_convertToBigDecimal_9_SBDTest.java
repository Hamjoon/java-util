package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import com.cedarsoftware.util.convert.ConvertException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigDecimal;

public class Converter_convertToBigDecimal_9_SBDTest {

    @Test
    public void testConvertToBigDecimal() {
        // null input should return null
        assertNull("null input must return null", Converter.convertToBigDecimal(null));

        // empty string should be treated as zero
        assertEquals("empty string must become 0", BigDecimal.ZERO, Converter.convertToBigDecimal(""));

        // numeric string
        assertEquals("numeric string conversion failed",
                new BigDecimal("123.45"),
                Converter.convertToBigDecimal("123.45"));

        // integer value
        assertEquals("integer conversion failed",
                new BigDecimal("123"),
                Converter.convertToBigDecimal(123));

        // double value
        assertEquals("double conversion failed",
                new BigDecimal("123.45"),
                Converter.convertToBigDecimal(123.45));

        // already a BigDecimal – should return an equal value
        BigDecimal original = new BigDecimal("99.99");
        assertEquals("BigDecimal input should be returned unchanged",
                original,
                Converter.convertToBigDecimal(original));

        // non‑convertible object should throw a ConvertException (or a subclass)
        try {
            Converter.convertToBigDecimal(new Object());
            fail("Expected ConvertException for non‑convertible object");
        } catch (Exception e) {
            assertThat("Exception type should be ConvertException or subclass",
                    e, Matchers.instanceOf(ConvertException.class));
        }
    }
}
