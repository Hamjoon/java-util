package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Date;

import static org.junit.Assert.*;

public class OffsetDateTimeConversions_toDate_11_STest {

    @Test
    public void testToDate() {
        // a mock Converter – the method under test does not need to call any Converter methods for the
        // types we are exercising, but we provide one to satisfy the signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1️⃣ Convert an OffsetDateTime – the resulting Date must represent the same instant.
        OffsetDateTime odt = OffsetDateTime.of(2023, 1, 1, 12, 34, 56, 0, ZoneOffset.ofHours(2));
        Date dateFromOdt = OffsetDateTimeConversions.toDate(odt, mockConverter);
        assertNotNull("Conversion of OffsetDateTime should not return null", dateFromOdt);
        assertEquals("Date epoch millis must match the OffsetDateTime instant",
                odt.toInstant().toEpochMilli(),
                dateFromOdt.getTime());

        // 2️⃣ Pass a java.util.Date – the method should return the same instance (no copy).
        Date originalDate = new Date(123_456_789L);
        Date dateFromDate = OffsetDateTimeConversions.toDate(originalDate, mockConverter);
        assertSame("When a Date is supplied, the same instance should be returned", originalDate, dateFromDate);

        // 3️⃣ Pass a Long representing epoch milliseconds – it should be turned into a Date with that epoch.
        Long epochMillis = 1_609_459_200_000L; // 2021‑01‑01T00:00:00Z
        Date dateFromLong = OffsetDateTimeConversions.toDate(epochMillis, mockConverter);
        assertNotNull("Conversion of Long epoch millis should not return null", dateFromLong);
        assertEquals("Date created from Long must have the same epoch millis",
                epochMillis.longValue(),
                dateFromLong.getTime());
    }
}
