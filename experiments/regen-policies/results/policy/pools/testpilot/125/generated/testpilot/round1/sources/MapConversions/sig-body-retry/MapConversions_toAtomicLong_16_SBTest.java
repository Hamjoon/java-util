package com.cedarsoftware.util.convert;

import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.assertSame;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class MapConversions_toAtomicLong_16_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange: create a source map and a mock Converter
        Map<String, Object> source = new HashMap<>();
        source.put("value", 123L);               // the actual content is irrelevant for this test
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicLong expected = new AtomicLong(123L);

        // Define the behavior of the mock: when asked to convert the source map to AtomicLong,
        // it should return the expected AtomicLong instance.
        when(mockConverter.convert(eq(source), eq(AtomicLong.class))).thenReturn(expected);

        // Act: invoke the method under test
        AtomicLong actual = MapConversions.toAtomicLong(source, mockConverter);

        // Assert: the returned value should be the exact instance supplied by the mock converter
        assertSame("The returned AtomicLong should be the exact instance from the mock converter",
                expected, actual);

        // Verify: the converter's convert method was called exactly once with the correct arguments
        verify(mockConverter, times(1)).convert(eq(source), eq(AtomicLong.class));
        verifyNoMoreInteractions(mockConverter);
    }
}
