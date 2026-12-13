package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LocalDateTimeConversions_toAtomicLong_9_STest {

    @Test
    public void testToAtomicLong() {
        // Arrange: a specific LocalDateTime instance
        LocalDateTime ldt = LocalDateTime.of(2020, 1, 2, 3, 4, 5);

        // Mock a Converter that will be asked to convert the LocalDateTime to a Long
        Converter mockConverter = mock(Converter.class);
        // The conversion result we expect the method to wrap in an AtomicLong
        Long expectedLong = 1_641_234_567_890L;
        when(mockConverter.convertIfNecessary(ldt, Long.class)).thenReturn(expectedLong);

        // Act: invoke the method under test
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(ldt, mockConverter);

        // Assert: the result is not null and contains the expected value
        assertNotNull("Resulting AtomicLong should not be null", result);
        assertEquals("AtomicLong should contain the value returned by the converter",
                     expectedLong.longValue(), result.get());

        // Verify that the converter was called exactly once with the correct arguments
        verify(mockConverter, times(1)).convertIfNecessary(ldt, Long.class);
        verifyNoMoreInteractions(mockConverter);
    }
}
