package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class OffsetDateTimeConversions_toBigDecimal_6_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange: create a deterministic OffsetDateTime (2023‑01‑01T12:34:56.789Z)
        OffsetDateTime odt = OffsetDateTime.of(2023, 1, 1, 12, 34, 56, 789_000_000, ZoneOffset.UTC);
        // Use a real Converter instance – the conversion logic does not depend on any custom behaviour
        Converter converter = new Converter(new ConverterOptions());

        // Act: invoke the method under test
        BigDecimal actual = OffsetDateTimeConversions.toBigDecimal(odt, converter);

        // Expected: delegate to InstantConversions with the same instant
        BigDecimal expected = InstantConversions.toBigDecimal(odt.toInstant(), converter);

        // Assert: the two results must be equal
        assertEquals("OffsetDateTimeConversions should delegate to InstantConversions correctly",
                     expected, actual);
    }
}
