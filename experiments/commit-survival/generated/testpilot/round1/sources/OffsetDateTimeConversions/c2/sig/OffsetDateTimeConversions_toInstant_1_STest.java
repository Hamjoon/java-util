package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

public class OffsetDateTimeConversions_toInstant_1_STest {

    @Test
    public void testToInstant() {
        // 1. Direct conversion from OffsetDateTime
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 10, 12, 34, 56, 0, ZoneOffset.UTC);
        Instant expectedFromOdt = odt.toInstant();
        Instant actualFromOdt = OffsetDateTimeConversions.toInstant(odt, null);
        assertEquals("OffsetDateTime should be converted to its Instant", expectedFromOdt, actualFromOdt);

        // 2. Conversion from ISO‑8601 String
        String isoString = "2023-05-10T12:34:56Z";
        Instant expectedFromString = Instant.parse(isoString);
        Instant actualFromString = OffsetDateTimeConversions.toInstant(isoString, null);
        assertEquals("ISO‑8601 String should be parsed to the correct Instant", expectedFromString, actualFromString);

        // 3. Conversion from epoch milliseconds (Long)
        Long epochMillis = 1_680_123_296_000L; // corresponds to 2023-05-10T12:34:56Z
        Instant expectedFromLong = Instant.ofEpochMilli(epochMillis);
        Instant actualFromLong = OffsetDateTimeConversions.toInstant(epochMillis, null);
        assertEquals("Long epoch millis should be converted to the correct Instant", expectedFromLong, actualFromLong);

        // 4. Delegation to a provided Converter for an unknown type
        Object unknown = new Object();
        Instant delegatedInstant = Instant.parse("2022-01-01T00:00:00Z");
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(unknown, Instant.class)).thenReturn(delegatedInstant);

        Instant actualFromDelegate = OffsetDateTimeConversions.toInstant(unknown, mockConverter);
        assertSame("When the source type is unknown, the method should return the Converter's result", delegatedInstant, actualFromDelegate);
        Mockito.verify(mockConverter).convert(unknown, Instant.class);
    }
}
