package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link LocalDateConversions#toOffsetDateTime(Object, Converter)}.
 */
public class LocalDateConversions_toOffsetDateTime_5_STest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange – a LocalDate that we will convert
        LocalDate source = LocalDate.of(2023, 5, 17);

        // A mock Converter – the method does not need any interaction for a LocalDate,
        // but the signature requires a non‑null instance.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – perform the conversion
        OffsetDateTime actual = LocalDateConversions.toOffsetDateTime(source, mockConverter);

        // Assert – the conversion should produce an OffsetDateTime at midnight UTC
        OffsetDateTime expected = OffsetDateTime.of(source, LocalTime.MIDNIGHT, ZoneOffset.UTC);
        assertEquals("The OffsetDateTime produced from a LocalDate should be midnight UTC", expected, actual);
    }
}
