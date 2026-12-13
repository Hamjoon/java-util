package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class LocalDateTimeConversions_toBigDecimal_15_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange: create a known Instant and convert it to a LocalDateTime in UTC
        Instant instant = Instant.parse("2023-01-01T12:34:56.789Z");
        LocalDateTime localDateTime = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);

        // Act: invoke the method under test with a LocalDateTime
        BigDecimal actual = LocalDateTimeConversions.toBigDecimal(localDateTime, null);

        // Compute the expected result using the Instant conversion (the LocalDateTime conversion
        // delegates to the same logic after converting to an Instant)
        BigDecimal expected = InstantConversions.toBigDecimal(instant, null);

        // Assert: the values should be equal
        assertEquals(
                "The BigDecimal conversion of the LocalDateTime should match the delegated Instant conversion",
                expected,
                actual
        );
    }
}
