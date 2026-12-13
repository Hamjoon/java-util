package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class BooleanConversions_toInt_3_STest {

    @Test
    public void testTrueIsConvertedToOne() {
        // Boolean true should be converted to Integer 1
        Converter mockConverter = mock(Converter.class);
        Integer result = BooleanConversions.toInt(Boolean.TRUE, mockConverter);
        assertEquals(Integer.valueOf(1), result);
        // No conversion should have been delegated to the Converter
        verifyNoInteractions(mockConverter);
    }

    @Test
    public void testFalseIsConvertedToZero() {
        // Boolean false should be converted to Integer 0
        Converter mockConverter = mock(Converter.class);
        Integer result = BooleanConversions.toInt(Boolean.FALSE, mockConverter);
        assertEquals(Integer.valueOf(0), result);
        verifyNoInteractions(mockConverter);
    }

    @Test
    public void testNonBooleanThrowsClassCastException() {
        // Non‑boolean values are not supported by BooleanConversions.toInt and should
        // result in a ClassCastException (the current implementation casts directly).
        Converter mockConverter = mock(Converter.class);
        Object customObject = new Object();

        try {
            BooleanConversions.toInt(customObject, mockConverter);
            fail("Expected ClassCastException to be thrown");
        } catch (ClassCastException e) {
            // expected – verify that the converter was never used
            verifyNoInteractions(mockConverter);
        }
    }
}
