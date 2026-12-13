package com.cedarsoftware.util.convert;

import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Tests for {@link NumberConversions#toInt(Object, Converter)}.
 */
public class NumberConversions_toInt_5_STest {

    /**
     * Verify that a plain {@link Number} is converted directly without invoking the {@link Converter}.
     */
    @Test
    public void testToInt_WithNumber_DoesNotUseConverter() {
        // Arrange
        Converter numberMock = Mockito.mock(Converter.class);
        Long longValue = 123L;

        // Act
        int intFromNumber = NumberConversions.toInt(longValue, numberMock);

        // Assert
        assertEquals("A Long should be converted to its int value", 123, intFromNumber);
        // The mock Converter must never be called for a plain Number.
        Mockito.verify(numberMock, Mockito.never())
               .convert(Mockito.any(), Mockito.eq(Integer.class));
    }

    /**
     * Verify the current (buggy) behaviour when a non‑Number object is supplied:
     * {@link NumberConversions#toInt(Object, Converter)} attempts to cast the
     * argument to {@link Number} and throws a {@link ClassCastException}.
     *
     * <p>The test documents this behaviour so that future changes to the
     * implementation can be validated against the expected contract.</p>
     */
    @Test
    public void testToInt_WithNonNumber_ThrowsClassCastException() {
        // Arrange
        Object customObject = new Object();
        Converter customMock = Mockito.mock(Converter.class);

        // Act & Assert
        ClassCastException thrown = assertThrows(
                ClassCastException.class,
                () -> NumberConversions.toInt(customObject, customMock));

        assertTrue("Exception message should mention java.lang.Object cannot be cast to java.lang.Number",
                thrown.getMessage().contains("java.lang.Object cannot be cast to class java.lang.Number"));

        // The mock Converter must not be invoked because the method fails before reaching it.
        Mockito.verify(customMock, Mockito.never())
               .convert(Mockito.any(), Mockito.eq(Integer.class));
    }
}
