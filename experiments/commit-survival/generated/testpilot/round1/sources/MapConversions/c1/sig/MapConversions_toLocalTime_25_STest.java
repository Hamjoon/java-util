package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalTime;

/**
 * Tests for {@link MapConversions#toLocalTime(Object, Converter)}.
 */
public class MapConversions_toLocalTime_25_STest {

    @Test
    public void testToLocalTime() {
        // -----------------------------------------------------------------
        // 1) Convert a well‑formed time string – the method should parse it
        //    itself and must NOT delegate to the supplied Converter.
        // -----------------------------------------------------------------
        Converter stringConverter = Mockito.mock(Converter.class);
        LocalTime fromString = MapConversions.toLocalTime("09:15:30", stringConverter);
        assertEquals(LocalTime.of(9, 15, 30), fromString);
        // No interaction with the mock – parsing is handled internally.
        Mockito.verifyZeroInteractions(stringConverter);

        // -----------------------------------------------------------------
        // 2) Convert a custom object – the method cannot handle it directly,
        //    so it must delegate to the Converter and return whatever the
        //    Converter supplies.
        // -----------------------------------------------------------------
        Converter customConverter = Mockito.mock(Converter.class);
        Object customObj = new Object();
        LocalTime expectedCustom = LocalTime.of(23, 59, 59);
        Mockito.when(customConverter.convert(customObj, LocalTime.class)).thenReturn(expectedCustom);

        LocalTime fromCustom = MapConversions.toLocalTime(customObj, customConverter);
        assertEquals(expectedCustom, fromCustom);
        // Verify that the delegate was called exactly once with the right args.
        Mockito.verify(customConverter).convert(customObj, LocalTime.class);

        // -----------------------------------------------------------------
        // 3) Null input should result in null output (no conversion attempted).
        // -----------------------------------------------------------------
        Converter nullConverter = Mockito.mock(Converter.class);
        assertNull(MapConversions.toLocalTime(null, nullConverter));
        Mockito.verifyZeroInteractions(nullConverter);
    }
}
