package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;
import java.time.LocalTime;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class LocalTimeConversions_toAtomicLong_8_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange: create a mock Converter that will be asked to convert a LocalTime to Long
        Converter mockConverter = mock(Converter.class);
        LocalTime input = LocalTime.of(12, 34, 56, 789_000_000); // 12:34:56.789
        Long expectedLong = 9876543210L;

        // The Converter contract in Cedar is: <T> T convert(Object from, Class<T> toClass)
        when(mockConverter.convert(eq(input), eq(Long.class))).thenReturn(expectedLong);

        // Act: invoke the method under test
        AtomicLong result = LocalTimeConversions.toAtomicLong(input, mockConverter);

        // Assert: the result should contain the expected long value
        assertNotNull("Resulting AtomicLong should not be null", result);
        assertEquals("AtomicLong should contain the converted long value",
                     expectedLong.longValue(), result.get());

        // Verify that the mock converter was called exactly once with the expected arguments
        verify(mockConverter, times(1)).convert(eq(input), eq(Long.class));
        verifyNoMoreInteractions(mockConverter);
    }
}
