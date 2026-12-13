package com.cedarsoftware.util.convert;

import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

public class LocalDateTimeConversions_toDouble_5_SBTest {

    @Test
    public void testToDouble() {
        // Arrange – a known LocalDateTime and the Instant it should map to (UTC)
        LocalDateTime ldt = LocalDateTime.of(2020, 1, 1, 12, 34, 56, 789_000_000);
        Instant expectedInstant = ldt.toInstant(ZoneOffset.UTC);
        double expectedDouble = expectedInstant.getEpochSecond() + expectedInstant.getNano() / 1_000_000_000d;

        // Mock a Converter and its options so that the conversion code can obtain a ZoneId
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneOffset.UTC);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Mock the conversion of LocalDateTime → Instant
        Mockito.when(mockConverter.convert(eq(ldt), eq(Instant.class))).thenReturn(expectedInstant);
        // Any other convert(...) call that asks for an Instant should also return the same instant
        Mockito.when(mockConverter.convert(any(), eq(Instant.class))).thenReturn(expectedInstant);

        // Act – invoke the method under test
        double actual = LocalDateTimeConversions.toDouble(ldt, mockConverter);

        // Assert – the double value matches the expected epoch‑seconds representation
        assertEquals("The double representation of the Instant is incorrect",
                expectedDouble, actual, 1e-12);
    }
}
