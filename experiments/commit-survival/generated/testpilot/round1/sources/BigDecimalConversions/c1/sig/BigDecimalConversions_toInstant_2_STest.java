package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.time.Instant;
import org.mockito.Mockito;

/**
 * Tests for {@link BigDecimalConversions#toInstant(Object, Converter)}.
 */
public class BigDecimalConversions_toInstant_2_STest {

    @Test
    public void testToInstant() {
        // Arrange: a BigDecimal representing seconds with a fractional nanosecond part.
        BigDecimal source = new BigDecimal("123.456789012"); // 123 seconds + 456,789,012 nanos
        Converter mockConverter = Mockito.mock(Converter.class); // not used by the method but required by signature

        // Act: convert to Instant
        Instant actual = BigDecimalConversions.toInstant(source, mockConverter);

        // Assert: the Instant should match the expected epoch second and nanosecond adjustment.
        Instant expected = Instant.ofEpochSecond(123L, 456_789_012L);
        assertEquals("Instant conversion from BigDecimal is incorrect", expected, actual);
    }
}
