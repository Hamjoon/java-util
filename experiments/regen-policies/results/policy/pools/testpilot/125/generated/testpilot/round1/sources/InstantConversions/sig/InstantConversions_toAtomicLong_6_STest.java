package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class InstantConversions_toAtomicLong_6_STest {

    @Test
    public void testToAtomicLong() {
        // 1. Direct conversion from java.time.Instant (epoch‑millis should be used)
        Instant instant = Instant.ofEpochMilli(123456789L);
        AtomicLong fromInstant = InstantConversions.toAtomicLong(instant, Mockito.mock(Converter.class));
        assertNotNull("Result should not be null for Instant input", fromInstant);
        assertEquals("AtomicLong value should match Instant epoch milli", 123456789L, fromInstant.get());

        // 2. Direct conversion from a Number (the long value should be used)
        Integer number = 42;
        AtomicLong fromNumber = InstantConversions.toAtomicLong(number, Mockito.mock(Converter.class));
        assertNotNull("Result should not be null for Number input", fromNumber);
        assertEquals("AtomicLong value should match Number long value", 42L, fromNumber.get());

        // 3. Fallback to the supplied Converter when the type is not directly supported
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicLong fallbackAtomic = new AtomicLong(555L);
        Mockito.when(mockConverter.convert("unsupported", AtomicLong.class)).thenReturn(fallbackAtomic);

        AtomicLong fromUnsupported = InstantConversions.toAtomicLong("unsupported", mockConverter);
        assertSame("Result should be the instance returned by the mock Converter", fallbackAtomic, fromUnsupported);
    }
}
