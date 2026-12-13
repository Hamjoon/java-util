package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.util.Date;

/**
 * Tests for {@link DateConversions#toSqlDate(Object, Converter)}.
 */
public class DateConversions_toSqlDate_4_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange: a known instant and a converter that supplies UTC as the zone
        Date input = Date.from(Instant.parse("2023-03-15T10:30:00Z"));
        Converter mockConverter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(mockConverter.getOptions().getZoneId()).thenReturn(ZoneId.of("UTC"));

        // Act: convert to java.sql.Date
        java.sql.Date result = DateConversions.toSqlDate(input, mockConverter);

        // Assert: the resulting sql.Date should represent the UTC date 2023‑03‑15
        java.sql.Date expected = java.sql.Date.valueOf("2023-03-15");
        assertEquals("The converted java.sql.Date does not match the expected UTC date", expected, result);
    }
}
