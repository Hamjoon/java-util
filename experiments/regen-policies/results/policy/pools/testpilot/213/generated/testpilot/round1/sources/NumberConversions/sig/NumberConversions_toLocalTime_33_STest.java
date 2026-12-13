package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toLocalTime(Object, Converter)}.
 */
public class NumberConversions_toLocalTime_33_STest {

    @Test
    public void testToLocalTime() {
        // Arrange – a mock Converter that should never be invoked for the cases we test
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – null input should yield null
        assertNull("Null source must return null", NumberConversions.toLocalTime(null, mockConverter));

        // Act & Assert – passing a LocalTime should return the same instance (no conversion)
        LocalTime now = LocalTime.now();
        assertSame("Already a LocalTime should be returned unchanged", now,
                NumberConversions.toLocalTime(now, mockConverter));

        // Act & Assert – a well‑formed ISO‑8601 time string should be parsed correctly
        LocalTime expected = LocalTime.of(13, 45, 20);
        LocalTime actual = NumberConversions.toLocalTime("13:45:20", mockConverter);
        assertEquals("String '13:45:20' should be converted to the correct LocalTime", expected, actual);

        // Verify – the mock Converter must not have been used for any of the above conversions
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
