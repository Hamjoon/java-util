package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class BooleanConversions_toAtomicInteger_4_STest {

    @Test
    public void testBooleanTrueConvertsToOne() {
        AtomicInteger result = BooleanConversions.toAtomicInteger(Boolean.TRUE, null);
        assertNotNull("Result should not be null", result);
        assertEquals("True should convert to 1", 1, result.get());
    }

    @Test
    public void testBooleanFalseConvertsToZero() {
        AtomicInteger result = BooleanConversions.toAtomicInteger(Boolean.FALSE, null);
        assertNotNull("Result should not be null", result);
        assertEquals("False should convert to 0", 0, result.get());
    }

    @Test
    public void testExistingAtomicIntegerReturnedUnchanged() {
        AtomicInteger original = new AtomicInteger(7);
        AtomicInteger result = BooleanConversions.toAtomicInteger(original, null);
        assertSame("AtomicInteger instance should be returned unchanged", original, result);
    }

    @Test
    public void testUnsupportedTypeThrowsClassCastExceptionWhenNoConverter() {
        try {
            // Integer is not a supported source type for BooleanConversions.toAtomicInteger
            BooleanConversions.toAtomicInteger(Integer.valueOf(123), null);
            fail("Expected ClassCastException to be thrown for unsupported source type");
        } catch (ClassCastException e) {
            // Expected path
            assertTrue(e.getMessage().contains("java.lang.Integer cannot be cast to java.lang.Boolean"));
        }
    }

    @Test
    public void testDelegationToConverterForUnsupportedType() {
        Object customObj = new Object();
        Converter mockConverter = mock(Converter.class);
        AtomicInteger expected = new AtomicInteger(99);
        when(mockConverter.convert(customObj, AtomicInteger.class)).thenReturn(expected);

        AtomicInteger result = BooleanConversions.toAtomicInteger(customObj, mockConverter);
        assertSame("Result should be the value returned by the mock converter", expected, result);
        verify(mockConverter, times(1)).convert(customObj, AtomicInteger.class);
    }
}
