package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Date;

import static org.junit.Assert.assertEquals;

public class InstantConversions_toDate_9_SBTest {

    @Test
    public void testToDate() {
        // ----- 1. Convert a java.time.Instant -----
        Instant instant = Instant.ofEpochMilli(1_609_459_200_000L); // 2021‑01‑01T00:00:00Z
        Date dateFromInstant = InstantConversions.toDate(instant, null);
        assertEquals(instant.toEpochMilli(), dateFromInstant.getTime());

        // ----- 2. Convert a java.util.Date (via its Instant) -----
        Date originalDate = new Date(1_622_505_600_000L); // 2021‑06‑01T00:00:00Z
        // InstantConversions does not accept a Date directly; use its Instant representation.
        Date dateFromDate = InstantConversions.toDate(originalDate.toInstant(), null);
        assertEquals(originalDate, dateFromDate);

        // ----- 3. Convert a Long representing epoch millis -----
        Long epochLong = 1_633_046_400_000L; // 2021‑10‑01T00:00:00Z
        Date dateFromLong = InstantConversions.toDate(epochLong, null);
        assertEquals(epochLong.longValue(), dateFromLong.getTime());

        // ----- 4. Convert a String that can be parsed as a long -----
        // Underscores are not allowed in numeric strings, so they are removed.
        String epochString = "1640995200000"; // 2022‑01‑01T00:00:00Z
        Date dateFromString = InstantConversions.toDate(epochString, null);
        assertEquals(Long.parseLong(epochString), dateFromString.getTime());

        // ----- 5. Verify that a custom Converter is consulted -----
        // The mock will be asked to convert the String to a Long.
        Converter mockConverter = Mockito.mock(Converter.class);
        String mockInput = "1654041600000"; // 2022‑05‑01T00:00:00Z
        long expectedMillis = 1_654_041_600_000L;
        Mockito.when(mockConverter.convert(Mockito.eq(mockInput), Mockito.eq(Long.class)))
               .thenReturn(expectedMillis);

        Date dateFromMock = InstantConversions.toDate(mockInput, mockConverter);
        assertEquals(expectedMillis, dateFromMock.getTime());

        // Verify that the mock was indeed invoked.
        Mockito.verify(mockConverter).convert(Mockito.eq(mockInput), Mockito.eq(Long.class));
    }
}
