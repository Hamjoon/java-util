package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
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

        // Mock a Converter that will return the expected Instant when asked to convert the LocalDateTime
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(eq(ldt), eq(Instant.class))).thenReturn(expectedInstant);
        // The toInstant method may also call convert with other signatures; return the same instant for any such call
        Mockito.when(mockConverter.convert(any(), eq(Instant.class))).thenReturn(expectedInstant);

        // Act – invoke the method under test
        double actual = LocalDateTimeConversions.toDouble(ldt, mockConverter);

        // Assert – the double value matches the expected epoch‑seconds representation
        assertEquals("The double representation of the Instant is incorrect",
                expectedDouble, actual, 1e-12);
    }
}
