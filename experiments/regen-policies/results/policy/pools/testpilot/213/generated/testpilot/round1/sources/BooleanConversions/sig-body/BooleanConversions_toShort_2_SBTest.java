package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class BooleanConversions_toShort_2_SBTest {

    @Test
    public void testToShort() {
        // Arrange
        Converter converter = Mockito.mock(Converter.class);

        // Act & Assert – true should map to Short 1
        Short trueResult = BooleanConversions.toShort(Boolean.TRUE, converter);
        assertEquals(Short.valueOf((short) 1), trueResult);

        // Act & Assert – false should map to Short 0
        Short falseResult = BooleanConversions.toShort(Boolean.FALSE, converter);
        assertEquals(Short.valueOf((short) 0), falseResult);

        // Act & Assert – non‑Boolean input should throw ClassCastException
        try {
            BooleanConversions.toShort("not a boolean", converter);
            fail("Expected ClassCastException for non‑Boolean input");
        } catch (ClassCastException expected) {
            // expected exception
        }

        // Act & Assert – null input should throw NullPointerException
        try {
            BooleanConversions.toShort(null, converter);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
