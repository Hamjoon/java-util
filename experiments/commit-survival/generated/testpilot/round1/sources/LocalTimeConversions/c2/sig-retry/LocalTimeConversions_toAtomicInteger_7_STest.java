package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LocalTimeConversions#toAtomicInteger(Object, Converter)}.
 */
public class LocalTimeConversions_toAtomicInteger_7_STest {

    @Test
    public void testToAtomicInteger() {
        // Arrange – create a mock Converter that knows how to turn a LocalTime into an Integer
        Converter mockConverter = Mockito.mock(Converter.class);
        LocalTime sampleTime = LocalTime.of(12, 34, 56);
        Mockito.when(mockConverter.convert(Mockito.eq(sampleTime), Mockito.eq(Integer.class)))
               .thenReturn(123);
        Mockito.when(mockConverter.convert(Mockito.isNull(), Mockito.eq(Integer.class)))
               .thenReturn(null);

        // Act – convert a valid LocalTime
        AtomicInteger atomicResult = LocalTimeConversions.toAtomicInteger(sampleTime, mockConverter);

        // Assert – the AtomicInteger should contain the expected int value
        assertNotNull("Resulting AtomicInteger should not be null for a valid conversion", atomicResult);
        assertEquals("AtomicInteger should contain the converted int value", 123, atomicResult.get());

        // Act – convert a null source object
        AtomicInteger nullResult = LocalTimeConversions.toAtomicInteger(null, mockConverter);

        // Assert – a null source should result in a null AtomicInteger
        assertNull("Result should be null when the source object is null", nullResult);
    }
}
