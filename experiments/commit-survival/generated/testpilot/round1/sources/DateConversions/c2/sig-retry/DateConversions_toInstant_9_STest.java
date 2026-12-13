package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;

import static org.junit.Assert.*;

public class DateConversions_toInstant_9_STest {

    @Test
    public void testToInstant() {
        // ----- 1. java.util.Date should be converted directly -----
        Date javaDate = new Date(1633072800000L); // 2021‑10‑01T00:00:00Z
        Instant instantFromDate = DateConversions.toInstant(javaDate, null);
        assertEquals("Instant from java.util.Date is incorrect",
                Instant.ofEpochMilli(javaDate.getTime()), instantFromDate);

        // ----- 2. Long (epoch‑millis) should be converted via a Converter -----
        Long epochMillis = 1633072800000L;
        Instant expectedInstantFromLong = Instant.ofEpochMilli(epochMillis);

        @SuppressWarnings("unchecked")
        Converter<Long> mockLongConverter = Mockito.mock(Converter.class);
        Mockito.when(mockLongConverter.convert(epochMillis, Instant.class)).thenReturn(expectedInstantFromLong);

        Instant instantFromLong = DateConversions.toInstant(epochMillis, mockLongConverter);
        assertEquals("Instant from Long epoch millis via Converter is incorrect",
                expectedInstantFromLong, instantFromLong);

        // Verify that the mock was actually invoked for the Long case
        Mockito.verify(mockLongConverter, Mockito.times(1)).convert(epochMillis, Instant.class);

        // ----- 3. An unsupported type (e.g., LocalDateTime) should be delegated to the Converter -----
        LocalDateTime ldt = LocalDateTime.of(2021, 10, 1, 0, 0);
        // Expected Instant for the above LocalDateTime at UTC
        Instant expectedInstantFromLdt = ldt.toInstant(ZoneOffset.UTC);

        @SuppressWarnings("unchecked")
        Converter<LocalDateTime> mockLdtConverter = Mockito.mock(Converter.class);
        Mockito.when(mockLdtConverter.convert(ldt, Instant.class)).thenReturn(expectedInstantFromLdt);

        Instant instantFromLdt = DateConversions.toInstant(ldt, mockLdtConverter);
        assertEquals("Instant from LocalDateTime via Converter is incorrect",
                expectedInstantFromLdt, instantFromLdt);

        // Verify that the mock was actually invoked for the LocalDateTime case
        Mockito.verify(mockLdtConverter, Mockito.times(1)).convert(ldt, Instant.class);
    }
}
