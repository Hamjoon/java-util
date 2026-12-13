package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class BooleanConversions_toAtomicLong_5_STest {

    @Test
    public void testToAtomicLongBooleanValues() {
        // Boolean true -> 1
        AtomicLong alTrue = BooleanConversions.toAtomicLong(Boolean.TRUE, null);
        assertNotNull("Result for Boolean.TRUE should not be null", alTrue);
        assertEquals("AtomicLong value for Boolean.TRUE should be 1", 1L, alTrue.get());

        // Boolean false -> 0
        AtomicLong alFalse = BooleanConversions.toAtomicLong(Boolean.FALSE, null);
        assertNotNull("Result for Boolean.FALSE should not be null", alFalse);
        assertEquals("AtomicLong value for Boolean.FALSE should be 0", 0L, alFalse.get());
    }

    @Test
    public void testToAtomicLongWithUnsupportedTypesDelegatesToConverter() {
        // Create a mock Converter that will be used for all unsupported types
        Converter mockConverter = Mockito.mock(Converter.class);

        // Integer -> AtomicLong with same numeric value
        Integer intValue = 42;
        AtomicLong expectedInt = new AtomicLong(42L);
        Mockito.when(mockConverter.convert(intValue, AtomicLong.class)).thenReturn(expectedInt);
        AtomicLong alInt = BooleanConversions.toAtomicLong(intValue, mockConverter);
        assertSame("Result for Integer should be the instance returned by the mock Converter", expectedInt, alInt);
        Mockito.verify(mockConverter).convert(intValue, AtomicLong.class);

        // String representing a number -> parsed long value
        String numericString = "123";
        AtomicLong expectedNumericString = new AtomicLong(123L);
        Mockito.when(mockConverter.convert(numericString, AtomicLong.class)).thenReturn(expectedNumericString);
        AtomicLong alNumericString = BooleanConversions.toAtomicLong(numericString, mockConverter);
        assertSame("Result for numeric String should be the instance returned by the mock Converter", expectedNumericString, alNumericString);
        Mockito.verify(mockConverter).convert(numericString, AtomicLong.class);

        // String representing a boolean "true" -> 1
        String trueString = "true";
        AtomicLong expectedTrueString = new AtomicLong(1L);
        Mockito.when(mockConverter.convert(trueString, AtomicLong.class)).thenReturn(expectedTrueString);
        AtomicLong alTrueString = BooleanConversions.toAtomicLong(trueString, mockConverter);
        assertSame("Result for String \"true\" should be the instance returned by the mock Converter", expectedTrueString, alTrueString);
        Mockito.verify(mockConverter).convert(trueString, AtomicLong.class);

        // String representing a boolean "false" -> 0
        String falseString = "false";
        AtomicLong expectedFalseString = new AtomicLong(0L);
        Mockito.when(mockConverter.convert(falseString, AtomicLong.class)).thenReturn(expectedFalseString);
        AtomicLong alFalseString = BooleanConversions.toAtomicLong(falseString, mockConverter);
        assertSame("Result for String \"false\" should be the instance returned by the mock Converter", expectedFalseString, alFalseString);
        Mockito.verify(mockConverter).convert(falseString, AtomicLong.class);

        // Custom object – ensure the mock is used
        Object customObject = new Object();
        AtomicLong expectedCustom = new AtomicLong(999L);
        Mockito.when(mockConverter.convert(customObject, AtomicLong.class)).thenReturn(expectedCustom);
        AtomicLong alCustom = BooleanConversions.toAtomicLong(customObject, mockConverter);
        assertSame("Result should be the instance returned by the mock Converter for a custom object", expectedCustom, alCustom);
        Mockito.verify(mockConverter).convert(customObject, AtomicLong.class);
    }
}
