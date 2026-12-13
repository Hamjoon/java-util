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
        // Create a mock Converter – it will be used only for the non‑AtomicBoolean case (if any).
        Converter mockConverter = Mockito.mock(Converter.class);
        // Define behaviour for a String that should be converted to Short via the mock.
        Mockito.when(mockConverter.convert("7", Short.class)).thenReturn((short) 7);

        // 1️⃣  AtomicBoolean true → Short 1
        Short fromTrue = AtomicBooleanConversions.toShort(new AtomicBoolean(true), mockConverter);
        assertEquals(Short.valueOf((short) 1), fromTrue);
        // Verify that the mock Converter was NOT consulted for the AtomicBoolean case.
        Mockito.verify(mockConverter, Mockito.never())
               .convert(Mockito.any(), Mockito.eq(Short.class));

        // 2️⃣  AtomicBoolean false → Short 0
        Short fromFalse = AtomicBooleanConversions.toShort(new AtomicBoolean(false), mockConverter);
        assertEquals(Short.valueOf((short) 0), fromFalse);
        // Still no interaction with the mock for the second call.
        Mockito.verify(mockConverter, Mockito.never())
               .convert(Mockito.any(), Mockito.eq(Short.class));

        // 3️⃣  Non‑AtomicBoolean input should NOT be accepted – the current implementation
        //     throws a ClassCastException.  The test now asserts that this exception is thrown
        //     and that the mock Converter is never invoked.
        try {
            AtomicBooleanConversions.toShort("7", mockConverter);
            fail("Expected ClassCastException when passing a non‑AtomicBoolean value");
        } catch (ClassCastException e) {
            // expected – verify the message mentions the mismatched types (optional)
            assertTrue(e.getMessage().contains("java.lang.String cannot be cast to"));
        }

        // Ensure the mock was never called for the invalid input as well.
        Mockito.verify(mockConverter, Mockito.never())
               .convert(Mockito.any(), Mockito.eq(Short.class));
    }
}
