package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigDecimal;

/**
 * Tests for {@link Converter#convert2BigDecimal(Object)}.
 */
public class Converter_convert2BigDecimal_10_STest {

    @Test
    public void testConvert2BigDecimal() {
        // null input should return BigDecimal.ZERO (as per Converter implementation)
        assertEquals(BigDecimal.ZERO, Converter.convert2BigDecimal(null));

        // Integer conversion
        assertEquals(new BigDecimal("123"), Converter.convert2BigDecimal(123));

        // Long conversion (negative value)
        assertEquals(new BigDecimal("-4567890123"), Converter.convert2BigDecimal(-4567890123L));

        // Double conversion – compare using compareTo to ignore scale differences
        BigDecimal fromDouble = Converter.convert2BigDecimal(1.23);
        assertEquals(0, new BigDecimal("1.23").compareTo(fromDouble));

        // String conversion – numeric string
        assertEquals(new BigDecimal("45.67"), Converter.convert2BigDecimal("45.67"));

        // Invalid string should result in a conversion exception (NumberFormatException or IllegalArgumentException)
        try {
            Converter.convert2BigDecimal("not a number");
            fail("Expected an exception for non‑numeric string");
        } catch (Exception e) {
            assertThat(e, Matchers.anyOf(
                    Matchers.instanceOf(NumberFormatException.class),
                    Matchers.instanceOf(IllegalArgumentException.class)
            ));
        }
    }
}
