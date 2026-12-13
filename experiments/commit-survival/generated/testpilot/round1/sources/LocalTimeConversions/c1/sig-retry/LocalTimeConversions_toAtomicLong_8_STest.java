package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LocalTimeConversions_toAtomicLong_8_STest {

    @Test
    public void testToAtomicLong() {
        // Mock Converter – used only for the “fallback” case
        Converter converter = Mockito.mock(Converter.class);

        // 1. null input → null result (no conversion attempted)
        assertNull(LocalTimeConversions.toAtomicLong(null, converter));

        // 2. AtomicLong input → same instance returned
        AtomicLong original = new AtomicLong(10L);
        assertSame(original, LocalTimeConversions.toAtomicLong(original, converter));

        // 3. Number input (Integer) → new AtomicLong with the same numeric value
        AtomicLong fromInt = LocalTimeConversions.toAtomicLong(Integer.valueOf(7), converter);
        assertNotNull(fromInt);
        assertEquals(7L, fromInt.get());

        // 4. CharSequence input → parsed as a long
        AtomicLong fromString = LocalTimeConversions.toAtomicLong("123", converter);
        assertNotNull(fromString);
        assertEquals(123L, fromString.get());

        // 5. LocalTime input → nanos‑of‑day wrapped in an AtomicLong
        LocalTime lt = LocalTime.of(1, 2, 3, 4_000_000); // 4 ms = 4 000 000 ns
        AtomicLong fromLT = LocalTimeConversions.toAtomicLong(lt, converter);
        assertNotNull(fromLT);
        assertEquals(lt.toNanoOfDay(), fromLT.get());

        // 6. Unhandled type → delegated to the Converter
        Object custom = new Object();
        Mockito.when(converter.convert(custom, Long.class)).thenReturn(999L);
        AtomicLong fromCustom = LocalTimeConversions.toAtomicLong(custom, converter);
        assertNotNull(fromCustom);
        assertEquals(999L, fromCustom.get());
        Mockito.verify(converter).convert(custom, Long.class);
    }
}
