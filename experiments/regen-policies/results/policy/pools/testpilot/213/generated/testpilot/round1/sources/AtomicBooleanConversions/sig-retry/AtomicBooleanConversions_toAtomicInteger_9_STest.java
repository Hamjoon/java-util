package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import org.mockito.Mockito;

/**
 * Tests for {@link AtomicBooleanConversions#toAtomicInteger(Object, Converter)}.
 */
public class AtomicBooleanConversions_toAtomicInteger_9_STest {

    @Test
    public void testToAtomicInteger() {
        // 1. AtomicBoolean true should become AtomicInteger with value 1
        AtomicInteger fromTrue = AtomicBooleanConversions.toAtomicInteger(new AtomicBoolean(true), null);
        assertNotNull("Conversion of AtomicBoolean(true) returned null", fromTrue);
        assertEquals("AtomicBoolean(true) should map to 1", 1, fromTrue.get());

        // 2. AtomicBoolean false should become AtomicInteger with value 0
        AtomicInteger fromFalse = AtomicBooleanConversions.toAtomicInteger(new AtomicBoolean(false), null);
        assertNotNull("Conversion of AtomicBoolean(false) returned null", fromFalse);
        assertEquals("AtomicBoolean(false) should map to 0", 0, fromFalse.get());

        // 3. Non‑AtomicBoolean input should be delegated to the supplied Converter.
        //    We mock a Converter that simply returns the integer value it receives.
        Converter mockConverter = Mockito.mock(Converter.class);
        Integer sourceInt = 42;
        Mockito.when(mockConverter.convert(sourceInt, Integer.class)).thenReturn(sourceInt);
        AtomicInteger fromInt = AtomicBooleanConversions.toAtomicInteger(sourceInt, mockConverter);
        assertNotNull("Conversion of Integer via mock Converter returned null", fromInt);
        assertEquals("Converted Integer should be wrapped unchanged", 42, fromInt.get());

        // 4. Null input should result in null output (no conversion performed)
        AtomicInteger fromNull = AtomicBooleanConversions.toAtomicInteger(null, null);
        assertNull("Conversion of null should return null", fromNull);
    }
}
