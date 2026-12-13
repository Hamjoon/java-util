package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicBoolean;
import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AtomicBooleanConversions_toBoolean_7_STest {

    @Test
    public void testToBoolean_WithAtomicBoolean() {
        // Direct conversion of AtomicBoolean values
        AtomicBoolean atomicTrue = new AtomicBoolean(true);
        AtomicBoolean atomicFalse = new AtomicBoolean(false);

        assertTrue("AtomicBoolean true should convert to true",
                AtomicBooleanConversions.toBoolean(atomicTrue, null));
        assertFalse("AtomicBoolean false should convert to false",
                AtomicBooleanConversions.toBoolean(atomicFalse, null));
    }

    @Test
    public void testToBoolean_DelegatesToConverter() throws Exception {
        // Delegation to a Converter for non‑AtomicBoolean objects
        Converter mockConverter = mock(Converter.class);
        // Simulate conversion of a String to Boolean via the mock
        when(mockConverter.convert("yes", Boolean.class)).thenReturn(Boolean.TRUE);
        when(mockConverter.convert("no", Boolean.class)).thenReturn(Boolean.FALSE);

        // Use reflection to call the overload that accepts a generic Object.
        // This avoids a ClassCastException that occurs when the AtomicBoolean‑specific
        // overload is invoked with a String.
        Method toBooleanMethod = AtomicBooleanConversions.class.getMethod(
                "toBoolean", Object.class, Converter.class);

        Boolean resultYes = (Boolean) toBooleanMethod.invoke(null, "yes", mockConverter);
        Boolean resultNo  = (Boolean) toBooleanMethod.invoke(null, "no",  mockConverter);

        assertTrue("String \"yes\" should be converted to true via the mock converter", resultYes);
        assertFalse("String \"no\" should be converted to false via the mock converter", resultNo);

        // Verify that the mock converter was invoked with the expected arguments
        verify(mockConverter).convert("yes", Boolean.class);
        verify(mockConverter).convert("no", Boolean.class);
        verifyNoMoreInteractions(mockConverter);
    }
}
