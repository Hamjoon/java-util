package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class LocalDateTimeConversions_toAtomicLong_9_STest {

    @Test
    public void testToAtomicLong() {
        // Arrange: create a sample LocalDateTime and a mock Converter
        LocalDateTime sample = LocalDateTime.of(2023, 5, 17, 12, 34, 56);
        @SuppressWarnings("unchecked")
        Converter<Long> mockConverter = (Converter<Long>) Mockito.mock(Converter.class);

        // The converter is expected to be asked to convert the LocalDateTime to a Long.
        // We simulate it returning a known epoch‑millis value.
        long expectedMillis = 1_680_123_296_000L; // arbitrary value
        Mockito.when(mockConverter.convert(sample, Long.class)).thenReturn(expectedMillis);

        // Act: invoke the method under test
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(sample, mockConverter);

        // Assert: the result should be a non‑null AtomicLong with the expected value
        assertNotNull("Resulting AtomicLong should not be null", result);
        assertThat("AtomicLong value should match the converter's output", result.get(), is(expectedMillis));

        // Verify that the converter was called exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(sample, Long.class);
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
