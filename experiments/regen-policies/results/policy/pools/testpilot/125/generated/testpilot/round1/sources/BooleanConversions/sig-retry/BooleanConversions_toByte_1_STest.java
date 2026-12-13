package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toByte(Object, Converter)}.
 */
public class BooleanConversions_toByte_1_STest {

    @Test
    public void testToByte_True() {
        // Arrange
        Converter converter = Mockito.mock(Converter.class);

        // Act
        Byte resultTrue = BooleanConversions.toByte(Boolean.TRUE, converter);

        // Assert
        assertEquals(Byte.valueOf((byte) 1), resultTrue);
    }

    @Test
    public void testToByte_False() {
        // Arrange
        Converter converter = Mockito.mock(Converter.class);

        // Act
        Byte resultFalse = BooleanConversions.toByte(Boolean.FALSE, converter);

        // Assert
        assertEquals(Byte.valueOf((byte) 0), resultFalse);
    }

    @Test
    public void testToByte_NullInput() {
        // Arrange
        Converter converter = Mockito.mock(Converter.class);

        // Act & Assert
        // The current implementation throws a NullPointerException when the input is null.
        // The test verifies that this behaviour is consistent.
        assertThrows(NullPointerException.class,
                () -> BooleanConversions.toByte(null, converter));
    }
}
