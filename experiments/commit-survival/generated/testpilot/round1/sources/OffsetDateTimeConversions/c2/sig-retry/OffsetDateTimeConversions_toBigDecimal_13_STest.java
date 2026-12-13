package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.Instant;
import org.mockito.Mockito;

/**
 * Tests for {@link OffsetDateTimeConversions#toBigDecimal(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toBigDecimal_13_STest {

    @Test
    public void testToBigDecimal_happyPath() {
        // ----- happy path ----------------------------------------------------
        // Create a deterministic OffsetDateTime (including nanoseconds)
        OffsetDateTime odt = OffsetDateTime.of(
                2021,               // year
                5,                  // month
                6,                  // day
                7,                  // hour
                8,                  // minute
                9,                  // second
                123_456_789,        // nanosecond
                ZoneOffset.ofHours(2) // offset +02:00
        );

        // Expected BigDecimal: epoch seconds + fractional nanoseconds (scale 9)
        Instant instant = odt.toInstant(); // converts using the offset
        BigDecimal expected = BigDecimal.valueOf(instant.getEpochSecond())
                .add(BigDecimal.valueOf(instant.getNano(), 9));

        // The method under test does not use the Converter, but we provide a mock
        Converter mockConverter = Mockito.mock(Converter.class);
        BigDecimal actual = OffsetDateTimeConversions.toBigDecimal(odt, mockConverter);

        // Verify the conversion result matches the expected value
        assertEquals("Converted BigDecimal does not match expected epoch representation",
                0, actual.compareTo(expected));
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_nullInputThrows() {
        // The current implementation does not guard against null, so a NPE is expected.
        OffsetDateTimeConversions.toBigDecimal(null, null);
    }
}
