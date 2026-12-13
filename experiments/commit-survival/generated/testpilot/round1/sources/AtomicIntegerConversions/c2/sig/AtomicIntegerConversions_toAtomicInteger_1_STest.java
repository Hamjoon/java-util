package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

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

        // 3. Numeric source (Integer) should be converted to an AtomicInteger with the same value
        Integer intSource = 7;
        AtomicInteger fromInt = AtomicIntegerConversions.toAtomicInteger(intSource, null);
        assertNotNull("Result should not be null for Integer source", fromInt);
        assertEquals("AtomicInteger value should match Integer source", 7, fromInt.get());

        // 4. String source that can be parsed as an int should be converted correctly
        String strSource = "12";
        AtomicInteger fromString = AtomicIntegerConversions.toAtomicInteger(strSource, null);
        assertNotNull("Result should not be null for parsable String source", fromString);
        assertEquals("AtomicInteger value should match parsed String", 12, fromString.get());

        // 5. Custom object conversion should be delegated to the provided Converter
        Object custom = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        // Simulate conversion of the custom object to Integer 42
        Mockito.when(mockConverter.convert(custom, Integer.class)).thenReturn(42);

        AtomicInteger fromCustom = AtomicIntegerConversions.toAtomicInteger(custom, mockConverter);
        assertNotNull("Result should not be null for custom object conversion", fromCustom);
        assertEquals("AtomicInteger value should reflect Converter's result", 42, fromCustom.get());

        // Verify that the converter was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(custom, Integer.class);
    }
}
