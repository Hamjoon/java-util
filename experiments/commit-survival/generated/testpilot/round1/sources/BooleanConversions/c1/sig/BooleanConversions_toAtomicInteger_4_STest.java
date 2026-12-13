package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.mockito.Mockito;

public class BooleanConversions_toAtomicInteger_4_STest {

    @Test
    public void testToAtomicInteger() {
        // 1. Boolean true -> 1
        AtomicInteger aiTrue = BooleanConversions.toAtomicInteger(Boolean.TRUE, null);
        assertNotNull(aiTrue);
        assertEquals(1, aiTrue.get());

        // 2. Boolean false -> 0
        AtomicInteger aiFalse = BooleanConversions.toAtomicInteger(Boolean.FALSE, null);
        assertNotNull(aiFalse);
        assertEquals(0, aiFalse.get());

        // 3. Numeric value (Integer) -> same value
        AtomicInteger aiNumber = BooleanConversions.toAtomicInteger(Integer.valueOf(5), null);
        assertNotNull(aiNumber);
        assertEquals(5, aiNumber.get());

        // 4. String representing a number -> parsed value
        AtomicInteger aiStringNumber = BooleanConversions.toAtomicInteger("7", null);
        assertNotNull(aiStringNumber);
        assertEquals(7, aiStringNumber.get());

        // 5. String representing a boolean -> true => 1, false => 0
        AtomicInteger aiStringTrue = BooleanConversions.toAtomicInteger("true", null);
        assertNotNull(aiStringTrue);
        assertEquals(1, aiStringTrue.get());

        AtomicInteger aiStringFalse = BooleanConversions.toAtomicInteger("false", null);
        assertNotNull(aiStringFalse);
        assertEquals(0, aiStringFalse.get());

        // 6. Null input -> should return null (or a zero AtomicInteger depending on implementation)
        // The expected behaviour of the library is that null yields null.
        AtomicInteger aiNull = BooleanConversions.toAtomicInteger(null, null);
        assertNull(aiNull);

        // 7. Unhandled type – delegate to Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        Object unknown = new Object();
        // Simulate that the converter can turn the unknown object into Integer 42
        Mockito.when(mockConverter.convert(Mockito.eq(unknown), Mockito.eq(Integer.class))).thenReturn(42);

        AtomicInteger aiFromConverter = BooleanConversions.toAtomicInteger(unknown, mockConverter);
        assertNotNull(aiFromConverter);
        assertEquals(42, aiFromConverter.get());

        // Verify that the converter was indeed called
        Mockito.verify(mockConverter).convert(Mockito.eq(unknown), Mockito.eq(Integer.class));
    }
}
