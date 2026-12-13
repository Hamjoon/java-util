package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.mockito.Mockito;

public class YearConversions_toAtomicBoolean_8_STest {

    @Test
    public void testToAtomicBoolean() {
        // direct Boolean conversion
        AtomicBoolean fromBoolean = YearConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertNotNull("Conversion of Boolean.TRUE should not be null", fromBoolean);
        assertTrue("AtomicBoolean should be true for Boolean.TRUE", fromBoolean.get());

        // String conversion (case‑insensitive)
        AtomicBoolean fromStringTrue = YearConversions.toAtomicBoolean("true", null);
        assertNotNull("Conversion of \"true\" should not be null", fromStringTrue);
        assertTrue("AtomicBoolean should be true for string \"true\"", fromStringTrue.get());

        AtomicBoolean fromStringFalse = YearConversions.toAtomicBoolean("false", null);
        assertNotNull("Conversion of \"false\" should not be null", fromStringFalse);
        assertFalse("AtomicBoolean should be false for string \"false\"", fromStringFalse.get());

        // numeric conversion (non‑zero => true, zero => false)
        AtomicBoolean fromIntOne = YearConversions.toAtomicBoolean(Integer.valueOf(1), null);
        assertNotNull("Conversion of Integer 1 should not be null", fromIntOne);
        assertTrue("AtomicBoolean should be true for non‑zero number", fromIntOne.get());

        AtomicBoolean fromIntZero = YearConversions.toAtomicBoolean(Integer.valueOf(0), null);
        assertNotNull("Conversion of Integer 0 should not be null", fromIntZero);
        assertFalse("AtomicBoolean should be false for zero", fromIntZero.get());

        // null input yields null output
        assertNull("Conversion of null should return null", YearConversions.toAtomicBoolean(null, null));

        // conversion via a supplied Converter (mocked)
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicBoolean mockedResult = new AtomicBoolean(true);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(AtomicBoolean.class)))
               .thenReturn(mockedResult);

        Object unknownObject = new Object(); // not directly convertible
        AtomicBoolean fromConverter = YearConversions.toAtomicBoolean(unknownObject, mockConverter);
        assertSame("Result should be the instance returned by the mock Converter", mockedResult, fromConverter);
        Mockito.verify(mockConverter).convert(Mockito.eq(unknownObject), Mockito.eq(AtomicBoolean.class));
    }
}
