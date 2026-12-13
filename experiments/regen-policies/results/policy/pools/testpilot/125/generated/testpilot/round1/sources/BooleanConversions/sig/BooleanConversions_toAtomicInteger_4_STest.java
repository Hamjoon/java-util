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
        // Simple Boolean values
        AtomicInteger fromTrue = BooleanConversions.toAtomicInteger(Boolean.TRUE, null);
        assertNotNull("Result should not be null for Boolean.TRUE", fromTrue);
        assertEquals("Boolean.TRUE should convert to 1", 1, fromTrue.get());

        AtomicInteger fromFalse = BooleanConversions.toAtomicInteger(Boolean.FALSE, null);
        assertNotNull("Result should not be null for Boolean.FALSE", fromFalse);
        assertEquals("Boolean.FALSE should convert to 0", 0, fromFalse.get());

        // Numeric values
        AtomicInteger fromInt = BooleanConversions.toAtomicInteger(42, null);
        assertNotNull("Result should not be null for Integer 42", fromInt);
        assertEquals("Integer 42 should convert to 42", 42, fromInt.get());

        AtomicInteger fromLong = BooleanConversions.toAtomicInteger(123L, null);
        assertNotNull("Result should not be null for Long 123L", fromLong);
        assertEquals("Long 123L should convert to 123", 123, fromLong.get());

        // String representations of numbers
        AtomicInteger fromStringNumber = BooleanConversions.toAtomicInteger("256", null);
        assertNotNull("Result should not be null for numeric String \"256\"", fromStringNumber);
        assertEquals("String \"256\" should convert to 256", 256, fromStringNumber.get());

        // String representations of booleans
        AtomicInteger fromStringTrue = BooleanConversions.toAtomicInteger("true", null);
        assertNotNull("Result should not be null for String \"true\"", fromStringTrue);
        assertEquals("String \"true\" should convert to 1", 1, fromStringTrue.get());

        AtomicInteger fromStringFalse = BooleanConversions.toAtomicInteger("false", null);
        assertNotNull("Result should not be null for String \"false\"", fromStringFalse);
        assertEquals("String \"false\" should convert to 0", 0, fromStringFalse.get());

        // Verify that a provided Converter is not used for the above simple cases
        Converter mockConverter = Mockito.mock(Converter.class);
        BooleanConversions.toAtomicInteger(Boolean.TRUE, mockConverter);
        BooleanConversions.toAtomicInteger(7, mockConverter);
        BooleanConversions.toAtomicInteger("false", mockConverter);
        // No interaction with the mock converter should have occurred
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
