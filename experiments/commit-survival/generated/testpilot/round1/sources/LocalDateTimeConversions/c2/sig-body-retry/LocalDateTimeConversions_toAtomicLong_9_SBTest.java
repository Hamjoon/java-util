package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LocalDateTimeConversions#toAtomicLong(Object, Converter)}.
 */
public class LocalDateTimeConversions_toAtomicLong_9_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange – create a mock Converter that will be asked to convert a LocalDateTime to Long
        Converter mockConverter = Mockito.mock(Converter.class);
        LocalDateTime source = LocalDateTime.of(2020, 1, 1, 0, 0);
        Long expectedLong = 12345L;

        // Define the mock behaviour: when asked to convert the LocalDateTime to Long, return the expected value
        Mockito.when(mockConverter.convert(source, Long.class)).thenReturn(expectedLong);

        // Act – invoke the method under test
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(source, mockConverter);

        // Assert – the result must be a non‑null AtomicLong containing the expected value
        assertNotNull("Resulting AtomicLong should not be null", result);
        assertEquals("AtomicLong should contain the converted long value",
                expectedLong.longValue(), result.get());

        // Verify – the mock Converter must have been called exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, Long.class);
    }
}
