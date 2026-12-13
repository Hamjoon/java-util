package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class LocalDateTimeConversions_toInstant_3_STest {

    @Test
    public void testToInstant() {
        // Arrange – a known LocalDateTime that maps to a known Instant in UTC
        LocalDateTime ldt = LocalDateTime.of(2021, 5, 15, 12, 30, 45, 123_000_000); // 123 ms
        Instant expected = Instant.ofEpochSecond(
                ldt.toEpochSecond(ZoneOffset.UTC),
                ldt.getNano() % 1_000_000_000L);

        // A mock Converter – the conversion path for LocalDateTime should not need it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the static conversion method
        Instant actual = LocalDateTimeConversions.toInstant(ldt, mockConverter);

        // Assert – the Instant matches the expected UTC value
        assertEquals("Instant derived from LocalDateTime should match expected UTC instant", expected, actual);

        // Verify that the mock Converter was never used (conversion should be direct)
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
