package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class BooleanConversions_toAtomicBoolean_6_STest {

    @Test
    public void testToAtomicBoolean() {
        // 1. Direct Boolean values
        AtomicBoolean abTrue = BooleanConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertNotNull(abTrue);
        assertTrue(abTrue.get());

        AtomicBoolean abFalse = BooleanConversions.toAtomicBoolean(Boolean.FALSE, null);
        assertNotNull(abFalse);
        assertFalse(abFalse.get());

        // 2. String values (case‑insensitive)
        assertTrue(BooleanConversions.toAtomicBoolean("true", null).get());
        assertTrue(BooleanConversions.toAtomicBoolean("TrUe", null).get());
        assertFalse(BooleanConversions.toAtomicBoolean("false", null).get());
        assertFalse(BooleanConversions.toAtomicBoolean("FaLsE", null).get());

        // 3. Numeric values – zero is false, any other number is true
        assertFalse(BooleanConversions.toAtomicBoolean(0, null).get());
        assertTrue(BooleanConversions.toAtomicBoolean(1, null).get());
        assertTrue(BooleanConversions.toAtomicBoolean(-42, null).get());
        assertTrue(BooleanConversions.toAtomicBoolean(3.14, null).get());

        // 4. Null input – should be treated as false
        assertFalse(BooleanConversions.toAtomicBoolean(null, null).get());

        // 5. Custom conversion via a supplied Converter
        //    Create a dummy object that the mock converter will recognise.
        Object customObj = new Object();

        // Mock a Converter that returns Boolean.TRUE for the custom object.
        @SuppressWarnings("unchecked")
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(customObj, Boolean.class)).thenReturn(Boolean.TRUE);
        when(mockConverter.convert(customObj, AtomicBoolean.class)).thenReturn(new AtomicBoolean(true));

        // The utility should first try to obtain a Boolean from the converter,
        // then wrap it into an AtomicBoolean.
        AtomicBoolean fromCustom = BooleanConversions.toAtomicBoolean(customObj, mockConverter);
        assertNotNull(fromCustom);
        assertTrue("Custom object should be converted to true via the mock converter", fromCustom.get());

        // Verify that the converter was indeed called with the expected arguments.
        verify(mockConverter, times(1)).convert(customObj, Boolean.class);
    }
}
