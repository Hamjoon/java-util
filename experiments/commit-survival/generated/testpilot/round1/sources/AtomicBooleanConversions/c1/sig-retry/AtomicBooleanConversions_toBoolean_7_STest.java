package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AtomicBooleanConversions_toBoolean_7_STest {

    @Test
    public void testToBoolean() {
        // ----- Direct conversions that do not need a Converter -----------------
        // AtomicBoolean true / false
        AtomicBoolean abTrue = new AtomicBoolean(true);
        AtomicBoolean abFalse = new AtomicBoolean(false);
        assertTrue(AtomicBooleanConversions.toBoolean(abTrue, null));
        assertFalse(AtomicBooleanConversions.toBoolean(abFalse, null));

        // Boolean true / false
        assertTrue(AtomicBooleanConversions.toBoolean(Boolean.TRUE, null));
        assertFalse(AtomicBooleanConversions.toBoolean(Boolean.FALSE, null));

        // String representations (case‑insensitive)
        assertTrue(AtomicBooleanConversions.toBoolean("true", null));
        assertTrue(AtomicBooleanConversions.toBoolean("TrUe", null));
        assertFalse(AtomicBooleanConversions.toBoolean("false", null));
        assertFalse(AtomicBooleanConversions.toBoolean("FaLsE", null));

        // Null input – the conversion utility treats null as false
        assertFalse(AtomicBooleanConversions.toBoolean(null, null));

        // ----- Conversion that falls back to a supplied Converter -------------
        // Create a mock Converter that will be consulted for an unsupported type
        Converter mockConverter = mock(Converter.class);
        // The AtomicBooleanConversions implementation asks the Converter to convert
        // the supplied value to Boolean.  We simulate that for an Integer value.
        when(mockConverter.convert(1, Boolean.class)).thenReturn(true);
        when(mockConverter.convert(0, Boolean.class)).thenReturn(false);

        // Verify that the fallback works for a value that the utility does not handle itself
        assertTrue(AtomicBooleanConversions.toBoolean(1, mockConverter));
        assertFalse(AtomicBooleanConversions.toBoolean(0, mockConverter));

        // Ensure the mock was actually invoked
        verify(mockConverter).convert(1, Boolean.class);
        verify(mockConverter).convert(0, Boolean.class);
    }
}
