package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.Assert.*;

public class BigDecimalConversions_toInstant_2_STest {

    /**
     * Verify that a {@link BigDecimal} representing seconds (including a fractional part)
     * is correctly converted to an {@link Instant}. The {@link Converter} argument is
     * not used by the conversion logic, so we assert that no interactions occur.
     */
    @Test
    public void testToInstantFromBigDecimal() {
        // Arrange – a mock Converter that should never be used for the cases we test
        Converter converter = Mockito.mock(Converter.class);

        // Convert a BigDecimal that represents seconds with a fractional part
        BigDecimal bdSeconds = new BigDecimal("123.456789");
        Instant expected = Instant.ofEpochSecond(123, 456_789_000);
        Instant actual = BigDecimalConversions.toInstant(bdSeconds, converter);

        assertEquals("BigDecimal seconds conversion failed", expected, actual);

        // Verify that the mock Converter was never invoked – the conversion logic should be self‑contained
        Mockito.verifyNoInteractions(converter);
    }

    /**
     * The {@code toInstant} method in {@link BigDecimalConversions} is defined only for
     * {@link BigDecimal} inputs. Supplying an {@link Instant} should therefore result in a
     * {@link ClassCastException}. This test documents that behaviour and also confirms that
     * the mock {@link Converter} remains untouched.
     */
    @Test
    public void testToInstantWithInstantThrowsClassCastException() {
        Converter converter = Mockito.mock(Converter.class);
        Instant now = Instant.now();

        try {
            // This call is expected to fail because the implementation casts the source to BigDecimal.
            BigDecimalConversions.toInstant(now, converter);
            fail("Expected ClassCastException when passing an Instant to BigDecimalConversions.toInstant");
        } catch (ClassCastException expected) {
            // Expected path – nothing to do.
        }

        // Ensure the mock was never used.
        Mockito.verifyNoInteractions(converter);
    }
}
