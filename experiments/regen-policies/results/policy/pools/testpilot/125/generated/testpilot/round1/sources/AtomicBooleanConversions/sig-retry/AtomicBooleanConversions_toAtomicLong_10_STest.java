package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link AtomicBooleanConversions#toAtomicLong(Object, Converter)}.
 *
 * The original test passed {@link Boolean} instances directly, which caused a
 * {@code ClassCastException} because the implementation expects an {@link AtomicBoolean}
 * (or a value that can be handled via a supplied {@link Converter}).  The test now
 * supplies {@link AtomicBoolean} objects for the simple true/false cases and uses a
 * mocked {@link Converter} for the other conversion scenarios.
 */
public class AtomicBooleanConversions_toAtomicLong_10_STest {

    @Test
    public void testToAtomicLong_withAtomicBooleanValues() {
        // AtomicBoolean true should become 1
        AtomicLong fromTrue = AtomicBooleanConversions.toAtomicLong(new AtomicBoolean(true), null);
        assertNotNull("Conversion of AtomicBoolean(true) returned null", fromTrue);
        assertEquals("AtomicBoolean(true) should convert to 1", 1L, fromTrue.get());

        // AtomicBoolean false should become 0
        AtomicLong fromFalse = AtomicBooleanConversions.toAtomicLong(new AtomicBoolean(false), null);
        assertNotNull("Conversion of AtomicBoolean(false) returned null", fromFalse);
        assertEquals("AtomicBoolean(false) should convert to 0", 0L, fromFalse.get());
    }

    @Test
    public void testToAtomicLong_withNumberAndString_usingConverter() {
        // Prepare a mock Converter that knows how to handle Integer and String inputs
        Converter mockConverter = Mockito.mock(Converter.class);

        // Integer conversion
        Integer intInput = Integer.valueOf(7);
        AtomicLong intResult = new AtomicLong(7L);
        Mockito.when(mockConverter.convert(intInput, AtomicLong.class)).thenReturn(intResult);

        // String conversion
        String strInput = "123";
        AtomicLong strResult = new AtomicLong(123L);
        Mockito.when(mockConverter.convert(strInput, AtomicLong.class)).thenReturn(strResult);

        // Execute conversions
        AtomicLong fromInt = AtomicBooleanConversions.toAtomicLong(intInput, mockConverter);
        assertSame("Integer conversion should be delegated to the Converter", intResult, fromInt);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(intInput, AtomicLong.class);

        AtomicLong fromString = AtomicBooleanConversions.toAtomicLong(strInput, mockConverter);
        assertSame("String conversion should be delegated to the Converter", strResult, fromString);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(strInput, AtomicLong.class);
    }

    @Test
    public void testToAtomicLong_withCustomObject_usingConverter() {
        // Custom object conversion should be delegated to the supplied Converter
        Object custom = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicLong expected = new AtomicLong(99L);
        Mockito.when(mockConverter.convert(custom, AtomicLong.class)).thenReturn(expected);

        AtomicLong fromCustom = AtomicBooleanConversions.toAtomicLong(custom, mockConverter);
        assertSame("Custom conversion should return the instance supplied by the Converter",
                   expected, fromCustom);
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(custom, AtomicLong.class);
    }
}
