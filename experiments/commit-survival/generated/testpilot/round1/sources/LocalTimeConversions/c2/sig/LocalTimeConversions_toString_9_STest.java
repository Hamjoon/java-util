package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.LocalTime;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LocalTimeConversions#toString(Object, Converter)}.
 */
public class LocalTimeConversions_toString_9_STest {

    @Test
    public void testToString() {
        // Arrange
        LocalTime time = LocalTime.of(13, 45, 30, 123_000_000); // 13:45:30.123
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        String result = LocalTimeConversions.toString(time, mockConverter);

        // Assert – the conversion should use LocalTime's default ISO‑8601 format
        assertEquals("13:45:30.123", result);

        // Also verify that a null source yields a null result (no interaction with the converter)
        String nullResult = LocalTimeConversions.toString(null, mockConverter);
        assertNull(nullResult);
    }
}
