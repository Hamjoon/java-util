package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicLongConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AtomicLongConversions_toLocalTime_2_STest {

    @Test
    public void testToLocalTime() {
        // Arrange: a LocalTime that we want to obtain from the conversion
        LocalTime expectedTime = LocalTime.of(12, 34, 56);
        // Convert that LocalTime to the millisecond‑of‑day representation expected by the conversion logic
        long millisOfDay = expectedTime.toSecondOfDay() * 1000L; // 45_296_000 ms

        // AtomicLong holding the millisecond‑of‑day value
        AtomicLong atomicLong = new AtomicLong(millisOfDay);

        // Mock a Converter that will be asked to convert the long value to LocalTime
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(millisOfDay, LocalTime.class)).thenReturn(expectedTime);

        // Act: invoke the method under test
        LocalTime actual = AtomicLongConversions.toLocalTime(atomicLong, mockConverter);

        // Assert: the result should be the value supplied by the mock
        assertEquals("The returned LocalTime should match the mock's response", expectedTime, actual);

        // Verify that the converter was called exactly once with the correct arguments
        verify(mockConverter, times(1)).convert(millisOfDay, LocalTime.class);
        verifyNoMoreInteractions(mockConverter);
    }
}
