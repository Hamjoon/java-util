package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.sql.Timestamp;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DoubleConversions#toTimestamp(Object, Converter)}.
 */
public class DoubleConversions_toTimestamp_10_STest {

    @Test
    public void testToTimestamp() {
        // Arrange – create a mock Converter that will be used only for non‑Double inputs
        Converter mockConverter = Mockito.mock(Converter.class);
        Timestamp expectedFromString = new Timestamp(12_345L);
        Mockito.when(mockConverter.convert("12345", Timestamp.class)).thenReturn(expectedFromString);

        // Act & Assert – Double input should be converted directly to a Timestamp with the same millisecond value
        Timestamp tsFromDouble = DoubleConversions.toTimestamp(0.0, mockConverter);
        assertNotNull("Timestamp from Double should not be null", tsFromDouble);
        assertEquals("Timestamp from Double should have epoch time 0", 0L, tsFromDouble.getTime());

        // Act & Assert – non‑Double input should be delegated to the provided Converter
        Timestamp tsFromString = DoubleConversions.toTimestamp("12345", mockConverter);
        assertSame("Timestamp from String should be the one returned by the mock Converter", expectedFromString, tsFromString);

        // Verify that the mock Converter was invoked exactly once for the String case and never for the Double case
        Mockito.verify(mockConverter, Mockito.times(1)).convert("12345", Timestamp.class);
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
