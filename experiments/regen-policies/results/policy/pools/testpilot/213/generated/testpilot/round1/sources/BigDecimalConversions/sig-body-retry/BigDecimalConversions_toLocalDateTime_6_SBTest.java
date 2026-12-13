package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class BigDecimalConversions_toLocalDateTime_6_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange: a LocalDateTime we expect to obtain from the conversion
        LocalDateTime expected = LocalDateTime.of(2021, 5, 20, 15, 30, 45);
        // Convert the expected LocalDateTime to the epoch‑second representation that
        // BigDecimalConversions.toLocalDateTime expects (seconds since the epoch, UTC)
        long epochSeconds = expected.toInstant(ZoneOffset.UTC).getEpochSecond();
        BigDecimal input = BigDecimal.valueOf(epochSeconds);

        // A mock Converter – the method should not invoke any conversion on it for this input
        Converter mockConverter = mock(Converter.class);

        // Act: invoke the method under test
        LocalDateTime actual = BigDecimalConversions.toLocalDateTime(input, mockConverter);

        // Assert: the result matches the expected LocalDateTime and the converter was never used
        assertEquals("The returned LocalDateTime should match the expected value", expected, actual);
        verifyNoInteractions(mockConverter);
    }
}
