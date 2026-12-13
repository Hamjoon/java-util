package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.Instant;
import org.mockito.Mockito;

public class ZonedDateTimeConversions_toDouble_2_SBTest {

    @Test
    public void testToDouble() {
        // Arrange – a known ZonedDateTime and a mock Converter
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 17, 12, 34, 56, 123_456_789, ZoneId.of("UTC"));
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – call the method under test
        double actual = ZonedDateTimeConversions.toDouble(zdt, mockConverter);

        // Compute the expected value by delegating to the same Instant conversion logic
        Instant instant = zdt.toInstant();
        double expected = InstantConversions.toDouble(instant, mockConverter);

        // Assert – the result must match the delegated conversion
        assertEquals("ZonedDateTimeConversions.toDouble should delegate to InstantConversions.toDouble",
                     expected, actual, 0.0);

        // Additional check – passing an object that is not a ZonedDateTime should throw ClassCastException
        try {
            ZonedDateTimeConversions.toDouble("not a ZonedDateTime", mockConverter);
            fail("Expected ClassCastException when input is not a ZonedDateTime");
        } catch (ClassCastException e) {
            // expected path
        }
    }
}
