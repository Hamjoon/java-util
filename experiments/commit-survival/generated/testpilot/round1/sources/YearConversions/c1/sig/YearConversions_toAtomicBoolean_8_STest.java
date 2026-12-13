package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class YearConversions_toAtomicBoolean_8_STest {

    @Test
    public void testToAtomicBoolean() {
        // Direct Boolean input – should produce an AtomicBoolean with the same value
        AtomicBoolean abTrue = YearConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertNotNull(abTrue);
        assertTrue(abTrue.get());

        // String input representing false – should be interpreted as false
        AtomicBoolean abFalseFromString = YearConversions.toAtomicBoolean("false", null);
        assertNotNull(abFalseFromString);
        assertFalse(abFalseFromString.get());

        // Numeric input (0) – should be interpreted as false
        AtomicBoolean abFalseFromNumber = YearConversions.toAtomicBoolean(Integer.valueOf(0), null);
        assertNotNull(abFalseFromNumber);
        assertFalse(abFalseFromNumber.get());

        // Use a mock Converter to handle a custom object conversion to Boolean
        class Dummy {}
        Dummy dummy = new Dummy();

        Converter mockConverter = Mockito.mock(Converter.class);
        // Stub the converter to return Boolean.TRUE when asked to convert the dummy object
        Mockito.when(mockConverter.convert(dummy, Boolean.class)).thenReturn(Boolean.TRUE);

        AtomicBoolean abFromDummy = YearConversions.toAtomicBoolean(dummy, mockConverter);
        assertNotNull(abFromDummy);
        assertTrue(abFromDummy.get());

        // Verify that the converter was indeed invoked with the expected arguments
        Mockito.verify(mockConverter).convert(dummy, Boolean.class);
    }
}
