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
        // 1. Direct conversion of AtomicBoolean values
        AtomicBoolean atomicTrue = new AtomicBoolean(true);
        AtomicBoolean atomicFalse = new AtomicBoolean(false);

        assertTrue("AtomicBoolean true should convert to true",
                AtomicBooleanConversions.toBoolean(atomicTrue, null));
        assertFalse("AtomicBoolean false should convert to false",
                AtomicBooleanConversions.toBoolean(atomicFalse, null));

        // 2. Delegation to a Converter for non‑AtomicBoolean objects
        Converter mockConverter = mock(Converter.class);
        // Simulate conversion of a String to Boolean via the mock
        when(mockConverter.convert("yes", Boolean.class)).thenReturn(Boolean.TRUE);
        when(mockConverter.convert("no", Boolean.class)).thenReturn(Boolean.FALSE);

        // The utility should delegate to the mock converter
        assertTrue("String \"yes\" should be converted to true via the mock converter",
                AtomicBooleanConversions.toBoolean("yes", mockConverter));
        assertFalse("String \"no\" should be converted to false via the mock converter",
                AtomicBooleanConversions.toBoolean("no", mockConverter));

        // Verify that the mock converter was invoked with the expected arguments
        verify(mockConverter).convert("yes", Boolean.class);
        verify(mockConverter).convert("no", Boolean.class);
        verifyNoMoreInteractions(mockConverter);
    }
}
