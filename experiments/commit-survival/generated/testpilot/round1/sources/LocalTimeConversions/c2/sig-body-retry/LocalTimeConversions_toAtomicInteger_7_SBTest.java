package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LocalTimeConversions_toAtomicInteger_7_SBTest {

    @Test
    public void testToAtomicIntegerFromLocalTime() {
        // 42 nanoseconds after midnight
        LocalTime time = LocalTime.of(0, 0, 0, 42);
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(time, null);
        assertEquals(42, result.get());
    }

    @Test
    public void testToAtomicIntegerFromLocalTimeLarger() {
        // 7,000,000 nanoseconds = 7 milliseconds after midnight
        LocalTime time = LocalTime.of(0, 0, 0, 7_000_000);
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(time, null);
        assertEquals(7_000_000, result.get());
    }

    @Test
    public void testToAtomicIntegerWithMockConverter() {
        // Conversion using a mocked Converter – custom object
        Object customObj = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        // The LocalTimeConversions.toAtomicInteger implementation eventually calls
        // converter.convert(from, Long.class). We stub that call.
        Mockito.when(mockConverter.convert(customObj, Long.class)).thenReturn(99L);

        AtomicInteger result = LocalTimeConversions.toAtomicInteger(customObj, mockConverter);
        assertEquals(99, result.get());
    }
}
