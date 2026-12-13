package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toAtomicBoolean(Object, Converter)}.
 */
public class StringConversions_toAtomicBoolean_8_STest {

    @Test
    public void testToAtomicBoolean() {
        // Arrange – create a mock Converter that knows how to turn a String into a Boolean
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("true", Boolean.class)).thenReturn(Boolean.TRUE);
        Mockito.when(mockConverter.convert("false", Boolean.class)).thenReturn(Boolean.FALSE);

        // Act & Assert – conversion of a String value uses the Converter
        AtomicBoolean fromString = StringConversions.toAtomicBoolean("true", mockConverter);
        assertNotNull("AtomicBoolean should not be null for a non‑null input", fromString);
        assertTrue("AtomicBoolean should contain true after converting \"true\"", fromString.get());
        Mockito.verify(mockConverter).convert("true", Boolean.class);

        // Reset mock interactions for the next scenario
        Mockito.reset(mockConverter);

        // Act & Assert – conversion of a Boolean value does NOT use the Converter
        AtomicBoolean fromBoolean = StringConversions.toAtomicBoolean(Boolean.FALSE, mockConverter);
        assertNotNull("AtomicBoolean should not be null for a Boolean input", fromBoolean);
        assertFalse("AtomicBoolean should contain false after converting Boolean.FALSE", fromBoolean.get());
        Mockito.verifyZeroInteractions(mockConverter);

        // Act & Assert – null input should result in null output (no conversion attempted)
        AtomicBoolean fromNull = StringConversions.toAtomicBoolean(null, mockConverter);
        assertNull("AtomicBoolean should be null when the source object is null", fromNull);
        // No interaction with the converter for a null source
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
