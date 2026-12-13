package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class AtomicIntegerConversions_toLocalTime_2_STest {

    @Test
    public void testToLocalTime() {
        // null source should return null (converter is irrelevant)
        assertNull(AtomicIntegerConversions.toLocalTime(null, null));

        // 0 seconds -> MIDNIGHT
        AtomicInteger zero = new AtomicInteger(0);
        LocalTime ltZero = AtomicIntegerConversions.toLocalTime(zero, null);
        assertEquals(LocalTime.MIDNIGHT, ltZero);

        // 3600 seconds -> 01:00
        AtomicInteger oneHour = new AtomicInteger(3600);
        LocalTime ltOneHour = AtomicIntegerConversions.toLocalTime(oneHour, null);
        assertEquals(LocalTime.of(1, 0), ltOneHour);

        // arbitrary value with a mock Converter – the converter must not be used
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicInteger arbitrary = new AtomicInteger(12_345);
        LocalTime ltArbitrary = AtomicIntegerConversions.toLocalTime(arbitrary, mockConverter);
        assertEquals(LocalTime.ofSecondOfDay(12_345), ltArbitrary);
        Mockito.verifyNoInteractions(mockConverter);
    }
}
