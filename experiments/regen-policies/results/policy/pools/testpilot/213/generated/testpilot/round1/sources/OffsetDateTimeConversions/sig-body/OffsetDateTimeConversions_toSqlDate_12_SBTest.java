package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.ZoneId;
import java.time.LocalDate;
import java.sql.Date;

/**
 * Tests for {@link OffsetDateTimeConversions#toSqlDate(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toSqlDate_12_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange ------------------------------------------------------------
        // An OffsetDateTime that, when viewed in America/Los_Angeles, falls on the previous day.
        OffsetDateTime source = OffsetDateTime.of(2023, 1, 1, 2, 0, 0, 0, ZoneOffset.UTC);

        // Mock the Converter and its Options to return the desired ZoneId.
        Converter converterMock = Mockito.mock(Converter.class);
        Options optionsMock = Mockito.mock(Options.class);
        Mockito.when(converterMock.getOptions()).thenReturn(optionsMock);
        Mockito.when(optionsMock.getZoneId()).thenReturn(ZoneId.of("America/Los_Angeles"));

        // Expected java.sql.Date after conversion (2022‑12‑31)
        Date expected = Date.valueOf(LocalDate.of(2022, 12, 31));

        // Act ----------------------------------------------------------------
        Date actual = OffsetDateTimeConversions.toSqlDate(source, converterMock);

        // Assert -------------------------------------------------------------
        assertEquals("The converted java.sql.Date should reflect the date in the supplied zone",
                     expected, actual);
    }
}
