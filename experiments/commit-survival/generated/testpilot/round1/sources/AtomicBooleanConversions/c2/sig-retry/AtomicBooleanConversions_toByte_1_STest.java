package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.mockito.Mockito;

public class AtomicBooleanConversions_toByte_1_STest {

    @Test
    public void testToByte() {
        // Arrange – a mock Converter (not used by the method but required by the signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – true AtomicBoolean should become (byte)1
        Byte trueResult = AtomicBooleanConversions.toByte(new AtomicBoolean(true), mockConverter);
        assertEquals(Byte.valueOf((byte) 1), trueResult);

        // Act & Assert – false AtomicBoolean should become (byte)0
        Byte falseResult = AtomicBooleanConversions.toByte(new AtomicBoolean(false), mockConverter);
        assertEquals(Byte.valueOf((byte) 0), falseResult);
    }

    @Test
    public void testToByteWithNullSource() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // The current implementation throws a NullPointerException when source is null.
        // Verify that this behaviour is observed.
        assertThrows(NullPointerException.class,
                () -> AtomicBooleanConversions.toByte(null, mockConverter));
    }

    @Test
    public void testToByteWithNonAtomicBooleanSource() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // The current implementation throws a NullPointerException when source is not an AtomicBoolean.
        // Verify that this behaviour is observed.
        assertThrows(NullPointerException.class,
                () -> AtomicBooleanConversions.toByte(Boolean.TRUE, mockConverter));
    }
}
