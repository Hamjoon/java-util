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
import java.math.BigDecimal;

/**
 * Tests for {@link Converter#convert2BigDecimal(Object)}.
 */
public class Converter_convert2BigDecimal_8_STest {

    @Test
    public void testConvert2BigDecimal() {
        // Integer → BigDecimal
        assertEquals(BigDecimal.valueOf(42), Converter.convert2BigDecimal(42));

        // Long → BigDecimal
        assertEquals(new BigDecimal("1234567890123"), Converter.convert2BigDecimal(1234567890123L));

        // Double → BigDecimal (use compareTo to avoid scale differences)
        BigDecimal fromDouble = Converter.convert2BigDecimal(12.34);
        assertEquals(0, new BigDecimal("12.34").compareTo(fromDouble));

        // String numeric → BigDecimal
        assertEquals(new BigDecimal("56.78"), Converter.convert2BigDecimal("56.78"));

        // Already a BigDecimal → same instance should be returned
        BigDecimal original = new BigDecimal("99.99");
        assertSame(original, Converter.convert2BigDecimal(original));

        // Null input → null result
        assertNull(Converter.convert2BigDecimal(null));

        // Non‑convertible type (e.g., Boolean) → IllegalArgumentException
        try {
            Converter.convert2BigDecimal(Boolean.TRUE);
            fail("Expected IllegalArgumentException for Boolean input");
        } catch (Exception e) {
            assertThat(e, Matchers.instanceOf(IllegalArgumentException.class));
        }
    }
}
