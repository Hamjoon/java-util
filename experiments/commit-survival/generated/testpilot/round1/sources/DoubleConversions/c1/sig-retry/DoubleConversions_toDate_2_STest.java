package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.Date;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DoubleConversions#toDate(Object, Converter)}.
 */
public class DoubleConversions_toDate_2_STest {

    @Test
    public void testToDate() {
        // Arrange: a Double representing epoch milliseconds
        Double epochMillis = 1622548800000d; // 2021‑06‑01T12:00:00Z

        // Act: convert without a Converter
        Date dateWithoutConverter = DoubleConversions.toDate(epochMillis, null);

        // Assert: the resulting Date matches the epoch value
        assertNotNull("Resulting Date should not be null", dateWithoutConverter);
        assertEquals("Date time should equal the Double value as long",
                     epochMillis.longValue(),
                     dateWithoutConverter.getTime());

        // Act: convert with a mocked Converter (which should not be used)
        Converter mockConverter = Mockito.mock(Converter.class);
        Date dateWithMock = DoubleConversions.toDate(epochMillis, mockConverter);

        // Assert: same result and no interaction with the mock
        assertNotNull("Resulting Date with mock should not be null", dateWithMock);
        assertEquals("Date time with mock should equal the Double value as long",
                     epochMillis.longValue(),
                     dateWithMock.getTime());
        // Updated to the current Mockito API
        Mockito.verifyNoInteractions(mockConverter);
    }
}
