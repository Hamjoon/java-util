package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.TimeZone;
import static org.mockito.Mockito.*;

public class BigDecimalConversions_toLocalDateTime_6_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Ensure the default time‑zone is UTC so the conversion is deterministic
        TimeZone originalZone = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // 2020‑01‑02T03:04:05Z expressed as epoch seconds
            BigDecimal epochSeconds = new BigDecimal("1577934245");

            // Mock the Converter and its options so that a non‑null ZoneId is supplied
            Converter mockConverter = mock(Converter.class);
            ConverterOptions mockOptions = mock(ConverterOptions.class);
            when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
            when(mockConverter.getOptions()).thenReturn(mockOptions);

            LocalDateTime result = BigDecimalConversions.toLocalDateTime(epochSeconds, mockConverter);

            LocalDateTime expected = LocalDateTime.of(2020, 1, 2, 3, 4, 5);
            assertEquals("The converted LocalDateTime should match the expected value", expected, result);
        } finally {
            // Restore the original default time‑zone
            TimeZone.setDefault(originalZone);
        }
    }
}
