package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class AtomicIntegerConversions_toLocalTime_2_STest {

    @Test
    public void testToLocalTime() {
        // 1) Direct conversion from an AtomicInteger (seconds‑of‑day)
        AtomicInteger atomic = new AtomicInteger(3661); // 1 hour 1 minute 1 second
        LocalTime fromAtomic = AtomicIntegerConversions.toLocalTime(atomic, null);
        assertEquals(LocalTime.of(1, 1, 1), fromAtomic);

        // 2) Direct conversion from a plain Integer (seconds‑of‑day)
        Integer plainInt = 7322; // 2 hours 2 minutes 2 seconds
        LocalTime fromInt = AtomicIntegerConversions.toLocalTime(plainInt, null);
        assertEquals(LocalTime.of(2, 2, 2), fromInt);

        // 3) Conversion when a Converter is supplied – the Converter turns a String into seconds.
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert("3600", Integer.class)).thenReturn(3600);
        LocalTime fromString = AtomicIntegerConversions.toLocalTime("3600", mockConverter);
        assertEquals(LocalTime.of(1, 0, 0), fromString);

        // Verify that the mock was used exactly once with the expected arguments.
        verify(mockConverter, times(1)).convert("3600", Integer.class);
    }
}
