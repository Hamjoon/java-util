package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import org.junit.Test;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

/**
 * Tests for {@link LocalTimeConversions#toAtomicLong(Object, Converter)}.
 */
public class LocalTimeConversions_toAtomicLong_8_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange – create a mock Converter that pretends to convert any LocalTime to the long value 123L
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(any(), eq(Long.class))).thenReturn(123L);

        // Act – invoke the method under test with a valid LocalTime instance
        LocalTime dummyTime = LocalTime.of(12, 34, 56);
        AtomicLong atomicLong = LocalTimeConversions.toAtomicLong(dummyTime, mockConverter);

        // Assert – the returned AtomicLong should contain the mocked value
        assertNotNull("AtomicLong should not be null", atomicLong);
        assertEquals("AtomicLong should contain the value supplied by the mock", 123L, atomicLong.get());

        // Verify – the converter should have been asked to convert exactly once
        Mockito.verify(mockConverter, Mockito.times(1)).convert(any(), eq(Long.class));
    }
}
