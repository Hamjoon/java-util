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

        // ----- Scenario 2: java.util.Date instance (converted via a Converter) -----
        Date date = Date.from(expected);

        // Mock a Converter that can turn a Date into the same OffsetDateTime used above
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(date, OffsetDateTime.class)).thenReturn(odt);
        // Also keep the previous String conversion behaviour
        String isoString = "2023-01-01T12:34:56+02:00";
        Mockito.when(mockConverter.convert(isoString, OffsetDateTime.class)).thenReturn(odt);

        result = OffsetDateTimeConversions.toInstant(date, mockConverter);
        assertEquals("Instant from Date via Converter should match", expected, result);

        // ----- Scenario 3: String representation using the same mocked Converter -----
        result = OffsetDateTimeConversions.toInstant(isoString, mockConverter);
        assertEquals("Instant from String via Converter should match", expected, result);

        // Verify that the converter was invoked exactly once for each distinct argument
        Mockito.verify(mockConverter, Mockito.times(1)).convert(date, OffsetDateTime.class);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(isoString, OffsetDateTime.class);
    }
}
