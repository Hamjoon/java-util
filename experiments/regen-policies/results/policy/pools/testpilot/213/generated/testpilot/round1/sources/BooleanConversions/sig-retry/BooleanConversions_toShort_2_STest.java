package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link BooleanConversions#toShort(Object, Converter)}.
 *
 * The original test attempted to pass a non‑Boolean value (an {@code Integer})
 * to {@code BooleanConversions.toShort}.  The implementation casts the supplied
 * value to {@code Boolean} before any delegation, which results in a
 * {@code ClassCastException}.  The test has been corrected to verify the expected
 * behaviour:
 * <ul>
 *   <li>Boolean values are converted directly to {@code short} (true → 1, false → 0)
 *       without invoking the supplied {@link Converter}.</li>
 *   <li>Passing a non‑Boolean value throws {@code ClassCastException} and does
 *       not invoke the {@link Converter}.</li>
 * </ul>
 */
public class BooleanConversions_toShort_2_STest {

    @Test
    public void testToShort_WithBooleans() {
        // Arrange – a mock Converter that would be used for non‑boolean values
        Converter converter = Mockito.mock(Converter.class);

        // Act – Boolean true should map to 1 without invoking the converter
        short trueResult = BooleanConversions.toShort(Boolean.TRUE, converter);
        assertEquals((short) 1, trueResult);

        // Act – Boolean false should map to 0 without invoking the converter
        short falseResult = BooleanConversions.toShort(Boolean.FALSE, converter);
        assertEquals((short) 0, falseResult);

        // Verify – the converter was never called for Boolean values
        Mockito.verify(converter, Mockito.never())
               .convert(Mockito.any(), Mockito.any());
    }

    @Test
    public void testToShort_WithNonBooleanThrows() {
        // Arrange – a mock Converter (should never be used)
        Converter converter = Mockito.mock(Converter.class);

        // Act & Assert – passing a non‑Boolean value should throw ClassCastException
        try {
            BooleanConversions.toShort(5, converter);
            fail("Expected ClassCastException when passing a non‑Boolean value");
        } catch (ClassCastException e) {
            // expected exception – nothing to do
        }

        // Verify – the converter was never invoked
        Mockito.verify(converter, Mockito.never())
               .convert(Mockito.any(), Mockito.any());
    }
}
