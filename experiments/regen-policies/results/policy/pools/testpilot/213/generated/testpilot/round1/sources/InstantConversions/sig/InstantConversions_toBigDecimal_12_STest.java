package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Instant;
import java.math.BigDecimal;

/**
 * Tests for {@link InstantConversions#toBigDecimal(Object, Converter)}.
 */
public class InstantConversions_toBigDecimal_12_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange – an Instant with a known epoch second and nanosecond fraction
        Instant instant = Instant.ofEpochSecond(12_345L, 678_900_000L); // 12 345.6789 seconds
        // Expected BigDecimal: seconds + nanos / 1_000_000_000
        BigDecimal expected = BigDecimal.valueOf(instant.getEpochSecond())
                .add(BigDecimal.valueOf(instant.getNano(), 9)); // scale 9 for nanos

        // A mock Converter – not used by the Instant conversion path but required by the signature
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        BigDecimal actual = InstantConversions.toBigDecimal(instant, mockConverter);

        // Assert – the conversion must match the expected precise value
        assertEquals("Instant should be converted to a BigDecimal representing epoch seconds with nanosecond precision",
                expected, actual);

        // Additional sanity check: converting a null source should return null (as per library contract)
        assertNull("Converting null should return null", InstantConversions.toBigDecimal(null, mockConverter));
    }
}
