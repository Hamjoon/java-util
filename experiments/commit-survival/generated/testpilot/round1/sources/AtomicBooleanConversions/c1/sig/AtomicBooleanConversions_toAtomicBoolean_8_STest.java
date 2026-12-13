package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AtomicBooleanConversions_toAtomicBoolean_8_STest {

    @Test
    public void testToAtomicBoolean() {
        // 1. Null source returns null (no converter needed)
        assertNull(AtomicBooleanConversions.toAtomicBoolean(null, null));

        // 2. Boolean true/false are converted correctly
        AtomicBoolean fromTrue = AtomicBooleanConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertNotNull(fromTrue);
        assertTrue(fromTrue.get());

        AtomicBoolean fromFalse = AtomicBooleanConversions.toAtomicBoolean(Boolean.FALSE, null);
        assertNotNull(fromFalse);
        assertFalse(fromFalse.get());

        // 3. An AtomicBoolean instance is returned unchanged (same reference)
        AtomicBoolean original = new AtomicBoolean(true);
        AtomicBoolean same = AtomicBooleanConversions.toAtomicBoolean(original, null);
        assertSame("AtomicBoolean should be returned unchanged", original, same);

        // 4. String values "true"/"false" (case‑insensitive) are parsed
        AtomicBoolean fromStringTrue = AtomicBooleanConversions.toAtomicBoolean("true", null);
        assertTrue("String \"true\" should become true", fromStringTrue.get());

        AtomicBoolean fromStringFalse = AtomicBooleanConversions.toAtomicBoolean("false", null);
        assertFalse("String \"false\" should become false", fromStringFalse.get());

        // 5. Any other type is delegated to the supplied Converter
        Converter mockConverter = mock(Converter.class);
        Integer unknownInput = 123;
        AtomicBoolean expected = new AtomicBoolean(false);
        // The Converter contract is: convert(targetClass, sourceObject)
        when(mockConverter.convert(AtomicBoolean.class, unknownInput)).thenReturn(expected);

        AtomicBoolean delegated = AtomicBooleanConversions.toAtomicBoolean(unknownInput, mockConverter);
        assertSame("Result should be whatever the mock Converter returns", expected, delegated);
        verify(mockConverter, times(1)).convert(AtomicBoolean.class, unknownInput);
    }
}
