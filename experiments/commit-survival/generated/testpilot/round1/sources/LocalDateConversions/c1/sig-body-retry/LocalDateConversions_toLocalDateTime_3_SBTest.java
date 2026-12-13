package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class LocalDateConversions_toLocalDateTime_3_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange – a mock Converter (not used for the supported types we test)
        Converter mockConverter = Mockito.mock(Converter.class);

        // ---- Test conversion from java.time.LocalDate ----
        LocalDate localDate = LocalDate.of(1970, 1, 1);
        LocalDateTime fromLocalDate = LocalDateConversions.toLocalDateTime(localDate, mockConverter);
        LocalDateTime expectedFromLocalDate = localDate.atStartOfDay();
        assertEquals("Conversion from LocalDate should match the expected LocalDateTime",
                expectedFromLocalDate, fromLocalDate);

        // ---- Test conversion from ISO‑8601 String ----
        String isoString = "2022-12-31T23:59:59";
        LocalDateTime fromString = LocalDateConversions.toLocalDateTime(isoString, mockConverter);
        LocalDateTime expectedFromString = LocalDateTime.parse(isoString);
        assertEquals("Conversion from ISO‑8601 String should match the expected LocalDateTime",
                expectedFromString, fromString);
    }
}
