package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class LocalDateTimeConversions_toDate_13_SBTest {

    @Test
    public void testToDate() {
        // Preserve the original default time‑zone and force UTC for deterministic results
        TimeZone originalZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // Arrange: mock a Converter that pretends to convert the input object to a known LocalDateTime
            Converter converter = Mockito.mock(Converter.class);
            LocalDateTime knownLdt = LocalDateTime.of(2021, 6, 1, 0, 0, 0);
            Mockito.when(converter.convert(Mockito.any(), Mockito.eq(LocalDateTime.class)))
                   .thenReturn(knownLdt);

            Object dummyInput = new Object();

            // Act: invoke the method under test
            Date result = LocalDateTimeConversions.toDate(dummyInput, converter);

            // Assert: the returned Date should represent the same instant as the mocked LocalDateTime
            assertNotNull("Resulting Date should not be null", result);
            long expectedMillis = knownLdt.toInstant(ZoneOffset.UTC).toEpochMilli();
            assertEquals("Date should represent the mocked epoch milliseconds",
                         expectedMillis, result.getTime());

            // Verify that the converter was asked to convert the original object to LocalDateTime
            Mockito.verify(converter).convert(dummyInput, LocalDateTime.class);
        } finally {
            // Restore the original default time‑zone
            TimeZone.setDefault(originalZone);
        }
    }
}
