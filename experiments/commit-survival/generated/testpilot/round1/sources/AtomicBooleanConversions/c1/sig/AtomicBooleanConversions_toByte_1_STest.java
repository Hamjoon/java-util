package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.mockito.Mockito;

/**
 * Tests for {@link AtomicBooleanConversions#toByte(Object, Converter)}.
 */
public class AtomicBooleanConversions_toByte_1_STest {

    @Test
    public void testToByte() {
        // Arrange
        AtomicBoolean trueFlag = new AtomicBoolean(true);
        AtomicBoolean falseFlag = new AtomicBoolean(false);
        // The Converter argument is not used by the implementation for AtomicBoolean,
        // but we provide a mock to verify that it is indeed ignored.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        Byte resultTrue = AtomicBooleanConversions.toByte(trueFlag, mockConverter);
        Byte resultFalse = AtomicBooleanConversions.toByte(falseFlag, mockConverter);
        Byte resultNull = AtomicBooleanConversions.toByte(null, mockConverter);
        Byte resultNonAtomic = AtomicBooleanConversions.toByte(Boolean.TRUE, mockConverter);

        // Assert
        assertEquals(Byte.valueOf((byte) 1), resultTrue);
        assertEquals(Byte.valueOf((byte) 0), resultFalse);
        assertNull("Conversion of null should return null", resultNull);
        // For a non‑AtomicBoolean input the method is expected to return null (graceful fallback)
        assertNull("Conversion of non‑AtomicBoolean should return null", resultNonAtomic);

        // Verify that the converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
