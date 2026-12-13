package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.mockito.Mockito;

/**
 * Tests for {@link AtomicBooleanConversions#toAtomicInteger(Object, Converter)}.
 */
public class AtomicBooleanConversions_toAtomicInteger_9_STest {

    @Test
    public void testToAtomicInteger() {
        // 1. Boolean true should become AtomicInteger with value 1
        AtomicInteger fromTrue = AtomicBooleanConversions.toAtomicInteger(Boolean.TRUE, null);
        assertNotNull("Conversion of Boolean.TRUE returned null", fromTrue);
        assertEquals("Boolean.TRUE should map to 1", 1, fromTrue.get());

        // 2. Boolean false should become AtomicInteger with value 0
        AtomicInteger fromFalse = AtomicBooleanConversions.toAtomicInteger(Boolean.FALSE, null);
        assertNotNull("Conversion of Boolean.FALSE returned null", fromFalse);
        assertEquals("Boolean.FALSE should map to 0", 0, fromFalse.get());

        // 3. Non‑boolean input should be delegated to the supplied Converter.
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
