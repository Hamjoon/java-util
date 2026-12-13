package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;
import java.time.LocalDate;
import org.mockito.Mockito;

public class LocalDateConversions_toAtomicLong_7_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange: create a LocalDate source object and a mock Converter
        LocalDate source = LocalDate.of(2020, 1, 1);
        Converter mockConverter = Mockito.mock(Converter.class);
        // Stub the converter to return the epoch‑day value when asked to convert to Long
        long expectedEpochDay = source.toEpochDay(); // 18262L
        Mockito.when(mockConverter.convert(source, Long.class)).thenReturn(expectedEpochDay);

        // Act: invoke the method under test
        AtomicLong result = LocalDateConversions.toAtomicLong(source, mockConverter);

        // Assert: the result should not be null and must contain the expected value
        assertNotNull("Resulting AtomicLong should not be null", result);
        assertEquals("AtomicLong should contain the value returned by the Converter",
                expectedEpochDay, result.get());

        // Verify: ensure the converter was called exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, Long.class);
    }
}
