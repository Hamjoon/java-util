package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toDouble(Object, Converter)}.
 */
public class BooleanConversions_toDouble_11_STest {

    @Test
    public void testToDoubleBooleanValues() {
        // Create a mock Converter – it will only be used for non‑boolean inputs.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Boolean true should be converted to 1.0 without delegating to the Converter.
        Double trueResult = BooleanConversions.toDouble(Boolean.TRUE, mockConverter);
        assertEquals(Double.valueOf(1.0), trueResult);

        // Boolean false should be converted to 0.0 without delegating to the Converter.
        Double falseResult = BooleanConversions.toDouble(Boolean.FALSE, mockConverter);
        assertEquals(Double.valueOf(0.0), falseResult);

        // Verify that the mock Converter was never called for the Boolean cases.
        Mockito.verify(mockConverter, Mockito.never())
               .convert(Mockito.any(), Mockito.any());
    }

    @Test
    public void testToDoubleNonBooleanThrowsClassCastException() {
        // Create a mock Converter – it would be used only if the method delegated,
        // but the current implementation casts directly, so a ClassCastException is expected.
        Converter mockConverter = Mockito.mock(Converter.class);

        try {
            BooleanConversions.toDouble(5, mockConverter);
            fail("Expected ClassCastException to be thrown for non‑boolean input");
        } catch (ClassCastException e) {
            // expected exception
        }

        // Ensure the mock Converter was never invoked.
        Mockito.verify(mockConverter, Mockito.never())
               .convert(Mockito.any(), Mockito.any());
    }
}
