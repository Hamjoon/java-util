package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.OffsetTime;
import java.time.ZoneOffset;

public class OffsetTimeConversions_toBigDecimal_7_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange – a mock Converter (the method does not use it for OffsetTime)
        Converter mockConverter = Mockito.mock(Converter.class);

        // An OffsetTime with a positive offset (+02:00)
        OffsetTime offsetTime = OffsetTime.of(12, 34, 56, 123_456_789, ZoneOffset.ofHours(2));

        // Expected value:
        //   local seconds of day = 12*3600 + 34*60 + 56 = 45296
        //   offset seconds      = 2*3600 = 7200
        //   UTC seconds         = 45296 - 7200 = 38096
        //   fraction            = 123_456_789 / 1_000_000_000 = 0.123456789
        //   total               = 38096.123456789
        long utcSeconds = (12 * 3600 + 34 * 60 + 56) - (2 * 3600);
        BigDecimal expected = new BigDecimal(utcSeconds).add(new BigDecimal("0.123456789"));

        // Act
        BigDecimal actual = OffsetTimeConversions.toBigDecimal(offsetTime, mockConverter);

        // Assert – compare using compareTo to ignore scale differences
        assertEquals("Converted BigDecimal does not match expected UTC seconds",
                     0, expected.compareTo(actual));

        // Verify that passing an unsupported type throws a ClassCastException
        try {
            OffsetTimeConversions.toBigDecimal("12:34", mockConverter);
            fail("Expected ClassCastException when converting a non‑OffsetTime value");
        } catch (ClassCastException expectedException) {
            // expected path – test passes
        }
    }
}
