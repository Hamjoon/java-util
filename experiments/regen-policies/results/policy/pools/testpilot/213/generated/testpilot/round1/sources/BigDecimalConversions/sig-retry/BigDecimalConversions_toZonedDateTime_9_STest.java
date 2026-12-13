package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.Instant;
import java.math.BigDecimal;
import org.mockito.Mockito;

/**
 * Tests for {@link BigDecimalConversions#toZonedDateTime(Object, Converter)}.
 *
 * The original test passed a {@link ZonedDateTime} directly to the method, which caused a
 * {@code ClassCastException} because the implementation expects a {@link BigDecimal}
 * representing an epoch‑second value. This test now supplies a valid {@code BigDecimal}
 * and verifies that the conversion yields the correct {@code ZonedDateTime}.
 */
public class BigDecimalConversions_toZonedDateTime_9_STest {

    @Test
    public void testToZonedDateTimeFromBigDecimal() {
        // Arrange: a known epoch second value and a mock Converter (not used for this path)
        long epochSeconds = 1_609_459_200L; // 2021-01-01T00:00:00Z
        BigDecimal source = new BigDecimal(epochSeconds);
        Converter mockConverter = Mockito.mock(Converter.class);
        ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.ofEpochSecond(epochSeconds), ZoneId.of("UTC"));

        // Act: invoke the conversion method
        ZonedDateTime result = BigDecimalConversions.toZonedDateTime(source, mockConverter);

        // Assert: the result should match the expected ZonedDateTime (same instant and zone)
        assertEquals("The converted ZonedDateTime should match the expected instant in UTC",
                     expected, result);
    }
}
