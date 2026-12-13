package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;

public class AtomicBooleanConversions_toAtomicBoolean_8_STest {

    @Test
    public void testToAtomicBoolean() {
        // 1. null input should return null (converter is irrelevant)
        assertNull(AtomicBooleanConversions.toAtomicBoolean(null, null));

        // 2. Passing an AtomicBoolean should return the same instance
        AtomicBoolean original = new AtomicBoolean(true);
        AtomicBoolean same = AtomicBooleanConversions.toAtomicBoolean(original, null);
        assertSame("Should return the original AtomicBoolean instance", original, same);

        // 3. Boolean true/false conversion
        AtomicBoolean fromTrueBool = AtomicBooleanConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertNotNull(fromTrueBool);
        assertTrue("Boolean.TRUE should become AtomicBoolean true", fromTrueBool.get());

        AtomicBoolean fromFalseBool = AtomicBooleanConversions.toAtomicBoolean(Boolean.FALSE, null);
        assertNotNull(fromFalseBool);
        assertFalse("Boolean.FALSE should become AtomicBoolean false", fromFalseBool.get());

        // 4. String conversion (case‑insensitive parsing of Boolean)
        AtomicBoolean fromTrueStr = AtomicBooleanConversions.toAtomicBoolean("true", null);
        assertNotNull(fromTrueStr);
        assertTrue("String \"true\" should become AtomicBoolean true", fromTrueStr.get());

        AtomicBoolean fromFalseStr = AtomicBooleanConversions.toAtomicBoolean("false", null);
        assertNotNull(fromFalseStr);
        assertFalse("String \"false\" should become AtomicBoolean false", fromFalseStr.get());

        // 5. Numeric conversion (zero → false, non‑zero → true)
        AtomicBoolean fromZero = AtomicBooleanConversions.toAtomicBoolean(Integer.valueOf(0), null);
        assertNotNull(fromZero);
        assertFalse("Zero should become AtomicBoolean false", fromZero.get());

        AtomicBoolean fromNonZero = AtomicBooleanConversions.toAtomicBoolean(Integer.valueOf(42), null);
        assertNotNull(fromNonZero);
        assertTrue("Non‑zero should become AtomicBoolean true", fromNonZero.get());

        // 6. Fallback to Converter for an unknown type
        Converter mockConverter = Mockito.mock(Converter.class);
        Object unknown = new Object();
        Mockito.when(mockConverter.convert(unknown, Boolean.class)).thenReturn(Boolean.TRUE);

        AtomicBoolean fromConverter = AtomicBooleanConversions.toAtomicBoolean(unknown, mockConverter);
        assertNotNull("Converter‑derived value should not be null", fromConverter);
        assertTrue("Converter returned true, so AtomicBoolean should be true", fromConverter.get());

        // Verify that the mock was invoked exactly as expected
        Mockito.verify(mockConverter).convert(unknown, Boolean.class);
    }
}
