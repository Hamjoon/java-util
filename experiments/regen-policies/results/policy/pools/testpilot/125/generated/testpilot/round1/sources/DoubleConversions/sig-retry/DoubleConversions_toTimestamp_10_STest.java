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
    public void testToTimestampFromDouble() {
        // Arrange – a mock Converter that should never be used for a Double input
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – Double input should be converted directly to a Timestamp with the same millisecond value
        Timestamp tsFromDouble = DoubleConversions.toTimestamp(0.0, mockConverter);

        // Assert
        assertNotNull("Timestamp from Double should not be null", tsFromDouble);
        assertEquals("Timestamp from Double should have epoch time 0", 0L, tsFromDouble.getTime());

        // Verify that the mock Converter was never invoked
        Mockito.verifyNoInteractions(mockConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testToTimestampFromNonDoubleThrowsClassCastException() {
        // Arrange – a mock Converter (won't be used because the method casts before delegating)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – passing a non‑Double (String) should cause a ClassCastException
        DoubleConversions.toTimestamp("12345", mockConverter);
    }
}
