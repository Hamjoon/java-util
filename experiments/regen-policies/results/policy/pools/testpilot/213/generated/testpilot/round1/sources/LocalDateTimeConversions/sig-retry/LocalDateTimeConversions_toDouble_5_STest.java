package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDateTime;
import java.util.TimeZone;

/**
 * Tests for {@link LocalDateTimeConversions#toDouble(Object, Converter)}.
 */
public class LocalDateTimeConversions_toDouble_5_STest {

    @Test
    public void testToDouble() {
        // Arrange: a known epoch moment (1970‑01‑01T00:00:00) in UTC
        LocalDateTime epoch = LocalDateTime.of(1970, 1, 1, 0, 0, 0, 0);

        // Use a real Converter and set its time‑zone to UTC
        Converter converter = new Converter();
        converter.setTimeZone(TimeZone.getTimeZone("UTC"));

        // Act: convert the LocalDateTime to a double
        double result = LocalDateTimeConversions.toDouble(epoch, converter);

        // Assert: the double representation should be 0.0 (seconds since epoch)
        assertEquals("Conversion of epoch LocalDateTime should yield 0.0 seconds",
                     0.0, result, 1e-9);
    }
}
