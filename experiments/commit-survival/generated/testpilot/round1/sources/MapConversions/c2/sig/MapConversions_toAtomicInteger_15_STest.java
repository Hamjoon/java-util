package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tests for {@link MapConversions#toAtomicInteger(Object, Converter)}.
 */
public class MapConversions_toAtomicInteger_15_STest {

    @Test
    public void testToAtomicInteger() {
        // -------------------------------------------------
        // 1. Null input should return null (no conversion)
        // -------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        assertNull("Null source must produce null", MapConversions.toAtomicInteger(null, mockConverter));
        Mockito.verifyZeroInteractions(mockConverter);

        // -------------------------------------------------
        // 2. Input already an AtomicInteger – should be returned unchanged
        // -------------------------------------------------
        AtomicInteger original = new AtomicInteger(7);
        AtomicInteger result = MapConversions.toAtomicInteger(original, mockConverter);
        assertSame("AtomicInteger instance should be returned as‑is", original, result);
        Mockito.verifyZeroInteractions(mockConverter);

        // -------------------------------------------------
        // 3. Numeric input (Integer) – should be wrapped in a new AtomicInteger
        // -------------------------------------------------
        Integer intValue = 13;
        AtomicInteger fromInt = MapConversions.toAtomicInteger(intValue, mockConverter);
        assertNotNull("Result must not be null for Integer input", fromInt);
        assertEquals("AtomicInteger value must match Integer input", intValue.intValue(), fromInt.get());
        // ensure a new instance is created (not the same as any existing one)
        assertNotSame("Should be a new AtomicInteger instance", intValue, fromInt);
        Mockito.verifyZeroInteractions(mockConverter);

        // -------------------------------------------------
        // 4. String input – numeric string should be parsed
        // -------------------------------------------------
        String numericString = "42";
        AtomicInteger fromString = MapConversions.toAtomicInteger(numericString, mockConverter);
        assertNotNull("Result must not be null for numeric String input", fromString);
        assertEquals("AtomicInteger value must match parsed String", 42, fromString.get());
        Mockito.verifyZeroInteractions(mockConverter);

        // -------------------------------------------------
        // 5. Unhandled type – conversion must be delegated to the supplied Converter
        // -------------------------------------------------
        class Unhandled { }
        Unhandled custom = new Unhandled();
        AtomicInteger delegated = new AtomicInteger(99);
        // configure mock to return the delegated value when asked
        Mockito.when(mockConverter.convert(custom, AtomicInteger.class)).thenReturn(delegated);

        AtomicInteger fromCustom = MapConversions.toAtomicInteger(custom, mockConverter);
        assertSame("Result must be the value returned by the Converter", delegated, fromCustom);
        // verify that the converter was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(custom, AtomicInteger.class);
        // no further interactions
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
