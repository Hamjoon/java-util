package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

public class LocalDateConversions_toLocalDateTime_3_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange – a mock Converter (not used for the supported types we test)
        Converter mockConverter = Mockito.mock(Converter.class);

        // ---- Test conversion from java.util.Date ----
        Date epoch = new Date(0L); // 1970‑01‑01T00:00:00Z
        LocalDateTime fromDate = LocalDateConversions.toLocalDateTime(epoch, mockConverter);
        LocalDateTime expectedFromDate = LocalDateTime.ofInstant(epoch.toInstant(), ZoneId.systemDefault());
        assertEquals("Conversion from Date should match the expected LocalDateTime",
                expectedFromDate, fromDate);

        // ---- Test conversion from ISO‑8601 String ----
        String isoString = "2022-12-31T23:59:59";
        LocalDateTime fromString = LocalDateConversions.toLocalDateTime(isoString, mockConverter);
        LocalDateTime expectedFromString = LocalDateTime.parse(isoString);
        assertEquals("Conversion from ISO‑8601 String should match the expected LocalDateTime",
                expectedFromString, fromString);
    }
}
