package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

import java.util.concurrent.atomic.AtomicInteger;

public class AtomicIntegerConversions_toAtomicInteger_1_STest {

    @Test
    public void testToAtomicInteger() {
        // 1. Null source should return null (no conversion performed)
        assertNull(AtomicIntegerConversions.toAtomicInteger(null, null));

        // 2. Source already an AtomicInteger should be returned unchanged
        AtomicInteger existing = new AtomicInteger(10);
        AtomicInteger same = AtomicIntegerConversions.toAtomicInteger(existing, null);
        assertSame("AtomicInteger instance should be returned unchanged", existing, same);

        // -----------------------------------------------------------------
        // 3‑5. For all non‑AtomicInteger sources we must supply a Converter.
        // The real implementation of AtomicIntegerConversions delegates the
        // conversion of the source value to a Converter that returns an
        // Integer, which is then wrapped in a new AtomicInteger.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);

        // 3. Numeric source (Integer) – the mock simply returns the same Integer.
        Integer intSource = 7;
        Mockito.when(mockConverter.convert(intSource, Integer.class)).thenReturn(intSource);
        // 4. String source – the mock parses the string to an Integer.
        String strSource = "12";
        Mockito.when(mockConverter.convert(strSource, Integer.class)).thenReturn(Integer.valueOf(strSource));
        // 5. Custom object – already defined in the test.
        Object custom = new Object();
        Mockito.when(mockConverter.convert(custom, Integer.class)).thenReturn(42);

        // ---- 3. Integer source conversion ---------------------------------
        AtomicInteger fromInt = AtomicIntegerConversions.toAtomicInteger(intSource, mockConverter);
        assertNotNull("Result should not be null for Integer source", fromInt);
        assertEquals("AtomicInteger value should match Integer source", 7, fromInt.get());

        // ---- 4. String source conversion ----------------------------------
        AtomicInteger fromString = AtomicIntegerConversions.toAtomicInteger(strSource, mockConverter);
        assertNotNull("Result should not be null for parsable String source", fromString);
        assertEquals("AtomicInteger value should match parsed String", 12, fromString.get());

        // ---- 5. Custom object conversion -----------------------------------
        AtomicInteger fromCustom = AtomicIntegerConversions.toAtomicInteger(custom, mockConverter);
        assertNotNull("Result should not be null for custom object conversion", fromCustom);
        assertEquals("AtomicInteger value should reflect Converter's result", 42, fromCustom.get());

        // Verify that the converter was invoked exactly once for each distinct call
        Mockito.verify(mockConverter, Mockito.times(1)).convert(intSource, Integer.class);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(strSource, Integer.class);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(custom, Integer.class);
    }
}
