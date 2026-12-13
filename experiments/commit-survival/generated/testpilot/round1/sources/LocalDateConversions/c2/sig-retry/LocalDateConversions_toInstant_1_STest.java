package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.Assert.*;

public class LocalDateConversions_toInstant_1_STest {

    @Test
    public void testToInstant() {
        // Arrange – a mock Converter that should never be invoked because the method
        // can handle the supplied types directly.  The mock must still return a
        // non‑null ConverterOptions instance to avoid a NullPointerException.
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // ---- 1. Convert a LocalDate to an Instant (system default zone) ----
        LocalDate localDate = LocalDate.of(2021, 12, 31);
        Instant expectedFromLocalDate = localDate.atStartOfDay(ZoneId.systemDefault()).toInstant();

        Instant actualFromLocalDate = LocalDateConversions.toInstant(localDate, mockConverter);
        assertEquals(
                "LocalDate should be converted to the start‑of‑day Instant in the system default zone",
                expectedFromLocalDate,
                actualFromLocalDate
        );

        // ---- 2. Pass an Instant through unchanged ----
        Instant now = Instant.now();
        Instant actualFromInstant = LocalDateConversions.toInstant(now, mockConverter);
        assertSame("An Instant argument should be returned unchanged", now, actualFromInstant);

        // Verify that the mock Converter was never used for conversion logic.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
