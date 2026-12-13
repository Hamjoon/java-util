package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import org.mockito.Mockito;

/**
 * Tests for {@link DoubleConversions#toDate(Object, Converter)}.
 */
public class DoubleConversions_toDate_2_STest {

    @Test
    public void testToDate() {
        // Arrange
        // The DoubleConversions.toDate method expects the double value to represent
        // seconds since the epoch (not milliseconds). Therefore we use epoch seconds.
        double epochSeconds = 1622548800.0; // 2021-06-01T12:00:00.000Z in seconds
        Double doubleValue = epochSeconds;
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        Date result = DoubleConversions.toDate(doubleValue, mockConverter);

        // Assert
        assertNotNull("Resulting Date should not be null", result);
        // The method should convert seconds to milliseconds internally.
        assertEquals("Date should represent the same epoch milliseconds as the Double (seconds converted to ms)",
                new Date((long) (epochSeconds * 1000)), result);
        // The converter should not be used by the method
        Mockito.verifyNoInteractions(mockConverter);

        // Additional check: null input should yield null output
        assertNull("Null input should return null", DoubleConversions.toDate(null, mockConverter));
    }
}
