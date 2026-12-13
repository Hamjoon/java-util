package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class BooleanConversions_toAtomicLong_5_STest {

    @Test
    public void testToAtomicLong() {
        // Boolean true -> 1
        AtomicLong alTrue = BooleanConversions.toAtomicLong(Boolean.TRUE, null);
        assertNotNull("Result for Boolean.TRUE should not be null", alTrue);
        assertEquals("AtomicLong value for Boolean.TRUE should be 1", 1L, alTrue.get());

        // Boolean false -> 0
        AtomicLong alFalse = BooleanConversions.toAtomicLong(Boolean.FALSE, null);
        assertNotNull("Result for Boolean.FALSE should not be null", alFalse);
        assertEquals("AtomicLong value for Boolean.FALSE should be 0", 0L, alFalse.get());

        // Number (Integer) -> its long value
        AtomicLong alNumber = BooleanConversions.toAtomicLong(42, null);
        assertNotNull("Result for Integer should not be null", alNumber);
        assertEquals("AtomicLong value for Integer 42 should be 42", 42L, alNumber.get());

        // String representing a number -> parsed long value
        AtomicLong alStringNumber = BooleanConversions.toAtomicLong("123", null);
        assertNotNull("Result for numeric String should not be null", alStringNumber);
        assertEquals("AtomicLong value for String \"123\" should be 123", 123L, alStringNumber.get());

        // String representing a boolean -> true => 1, false => 0
        AtomicLong alStringTrue = BooleanConversions.toAtomicLong("true", null);
        assertNotNull("Result for String \"true\" should not be null", alStringTrue);
        assertEquals("AtomicLong value for String \"true\" should be 1", 1L, alStringTrue.get());

        AtomicLong alStringFalse = BooleanConversions.toAtomicLong("false", null);
        assertNotNull("Result for String \"false\" should not be null", alStringFalse);
        assertEquals("AtomicLong value for String \"false\" should be 0", 0L, alStringFalse.get());

        // Use a mock Converter for an otherwise unsupported type
        Object customObject = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicLong expected = new AtomicLong(999L);
        Mockito.when(mockConverter.convert(customObject, AtomicLong.class)).thenReturn(expected);

        AtomicLong alCustom = BooleanConversions.toAtomicLong(customObject, mockConverter);
        assertSame("Result should be the instance returned by the mock Converter", expected, alCustom);
        Mockito.verify(mockConverter).convert(customObject, AtomicLong.class);
    }
}
