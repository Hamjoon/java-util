package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Date;

public class OffsetDateTimeConversions_toInstant_1_STest {

    @Test
    public void testToInstant() {
        // ----- Scenario 1: direct OffsetDateTime instance -----
        OffsetDateTime odt = OffsetDateTime.of(2023, 1, 1, 12, 34, 56, 0, ZoneOffset.ofHours(2));
        Instant expected = odt.toInstant();

        Instant result = OffsetDateTimeConversions.toInstant(odt, null);
        assertEquals("Instant from OffsetDateTime should match", expected, result);

        // ----- Scenario 2: java.util.Date instance -----
        Date date = Date.from(expected);
        result = OffsetDateTimeConversions.toInstant(date, null);
        assertEquals("Instant from Date should match", expected, result);

        // ----- Scenario 3: String representation using a mocked Converter -----
        Converter mockConverter = Mockito.mock(Converter.class);
        String isoString = "2023-01-01T12:34:56+02:00";

        // Mock the converter to return the same OffsetDateTime when asked to convert the string
        Mockito.when(mockConverter.convert(isoString, OffsetDateTime.class)).thenReturn(odt);

        result = OffsetDateTimeConversions.toInstant(isoString, mockConverter);
        assertEquals("Instant from String via Converter should match", expected, result);

        // Verify that the converter was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(isoString, OffsetDateTime.class);
    }
}
