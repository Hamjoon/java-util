package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toInt(Object, Converter)}.
 */
public class BooleanConversions_toInt_3_STest {

    @Test
    public void testToIntDirectBooleans() {
        // 1. Direct Boolean values
        assertEquals(Integer.valueOf(1), BooleanConversions.toInt(Boolean.TRUE, null));
        assertEquals(Integer.valueOf(0), BooleanConversions.toInt(Boolean.FALSE, null));
    }

    @Test
    public void testToIntNullSourceThrowsNPE() {
        // 2. Null source should throw NullPointerException (current implementation does not handle null)
        try {
            BooleanConversions.toInt(null, null);
            fail("Expected NullPointerException to be thrown for null source");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }

    @Test
    public void testToIntWithMockConverter() {
        // 3. Use a mocked Converter to handle a non‑Boolean source.
        //    The mock will be asked to convert the source object to Boolean.
        Converter mockConverter = Mockito.mock(Converter.class);
        String source = "yes";

        // When the converter is asked to convert the string "yes" to Boolean,
        // it will return Boolean.TRUE.
        Mockito.when(mockConverter.convert(source, Boolean.class)).thenReturn(Boolean.TRUE);

        // The toInt method should therefore return 1.
        assertEquals(Integer.valueOf(1), BooleanConversions.toInt(source, mockConverter));

        // Verify that the converter was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, Boolean.class);
    }
}
