package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.concurrent.atomic.AtomicBoolean;

public class AtomicBooleanConversions_toShort_2_STest {

    @Test
    public void testToShort() {
        // Create a mock Converter – it will be used only for the non‑AtomicBoolean case.
        Converter mockConverter = Mockito.mock(Converter.class);
        // Define behaviour for a String that should be converted to Short via the mock.
        Mockito.when(mockConverter.convert("7", Short.class)).thenReturn((short) 7);

        // 1️⃣  AtomicBoolean true → Short 1
        Short fromTrue = AtomicBooleanConversions.toShort(new AtomicBoolean(true), mockConverter);
        assertEquals(Short.valueOf((short) 1), fromTrue);
        // Verify that the mock Converter was NOT consulted for the AtomicBoolean case.
        Mockito.verify(mockConverter, Mockito.never()).convert(Mockito.any(), Mockito.eq(Short.class));

        // 2️⃣  AtomicBoolean false → Short 0
        Short fromFalse = AtomicBooleanConversions.toShort(new AtomicBoolean(false), mockConverter);
        assertEquals(Short.valueOf((short) 0), fromFalse);
        // Still no interaction with the mock for the second call.
        Mockito.verify(mockConverter, Mockito.never()).convert(Mockito.any(), Mockito.eq(Short.class));

        // 3️⃣  Non‑AtomicBoolean input should be delegated to the Converter.
        Short delegated = AtomicBooleanConversions.toShort("7", mockConverter);
        assertEquals(Short.valueOf((short) 7), delegated);
        // Verify that the mock was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert("7", Short.class);
    }
}
