package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.ZoneOffset;
import org.mockito.Mockito;

public class ZonedDateTimeConversions_toDouble_2_SBTest {

    @Test
    public void testToDouble() {
        // Arrange: a known ZonedDateTime and a mocked Converter
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 12, 34, 56, 0, ZoneOffset.UTC);
        Converter converter = Mockito.mock(Converter.class);

        // Act: compute expected value via InstantConversions and actual via ZonedDateTimeConversions
        double expected = InstantConversions.toDouble(zdt.toInstant(), converter);
        double actual = ZonedDateTimeConversions.toDouble(zdt, converter);

        // Assert: the two results must be identical
        assertEquals("ZonedDateTimeConversions should delegate to InstantConversions", expected, actual, 0.0);

        // Additional check: passing a non‑ZonedDateTime should result in a ClassCastException
        Object notZdt = "I am not a ZonedDateTime";
        try {
            ZonedDateTimeConversions.toDouble(notZdt, converter);
            fail("Expected ClassCastException when input is not a ZonedDateTime");
        } catch (ClassCastException e) {
            // Expected path – test passes
        }
    }
}
