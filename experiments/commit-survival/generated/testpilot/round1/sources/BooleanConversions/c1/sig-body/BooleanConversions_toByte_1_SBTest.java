package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toByte(Object, Converter)}.
 */
public class BooleanConversions_toByte_1_SBTest {

    @Test
    public void testToByte() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – true should map to 1
        Byte trueResult = BooleanConversions.toByte(Boolean.TRUE, mockConverter);
        assertEquals(Byte.valueOf((byte) 1), trueResult);

        // Act & Assert – false should map to 0
        Byte falseResult = BooleanConversions.toByte(Boolean.FALSE, mockConverter);
        assertEquals(Byte.valueOf((byte) 0), falseResult);

        // Act & Assert – non‑Boolean input should throw ClassCastException
        try {
            BooleanConversions.toByte("not a boolean", mockConverter);
            fail("Expected ClassCastException for non‑Boolean input");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
