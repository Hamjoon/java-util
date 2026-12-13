package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.mockito.Mockito;

/**
 * Tests for {@link DoubleConversions#toLocalDateTime(Object, Converter)}.
 */
public class DoubleConversions_toLocalDateTime_7_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange – a ZonedDateTime that we expect to be converted to its LocalDateTime part
        ZonedDateTime zoned = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("UTC"));
        LocalDateTime expectedFromZoned = zoned.toLocalDateTime();

        // Arrange – a plain LocalDateTime that should be returned unchanged
        LocalDateTime plain = LocalDateTime.of(2021, 12, 31, 23, 59, 59);
        LocalDateTime expectedFromPlain = plain;

        // A dummy Converter – DoubleConversions does not use it for the tested inputs,
        // but the method signature requires a non‑null value.
        Converter dummyConverter = Mockito.mock(Converter.class);

        // Act
        LocalDateTime resultFromZoned = DoubleConversions.toLocalDateTime(zoned, dummyConverter);
        LocalDateTime resultFromPlain = DoubleConversions.toLocalDateTime(plain, dummyConverter);

        // Assert – the ZonedDateTime is correctly reduced to its LocalDateTime component
        assertEquals("ZonedDateTime should be converted to its LocalDateTime part",
                     expectedFromZoned, resultFromZoned);

        // Assert – a LocalDateTime input is returned unchanged
        assertEquals("LocalDateTime input should be returned unchanged",
                     expectedFromPlain, resultFromPlain);
    }
}
