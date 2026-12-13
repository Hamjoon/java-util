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
    public void testToStringValid() {
        // Arrange
        LocalTime time = LocalTime.of(13, 45, 30, 123_000_000); // 13:45:30.123
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        String result = LocalTimeConversions.toString(time, mockConverter);

        // Assert – the conversion should use LocalTime's default ISO‑8601 format
        assertEquals("13:45:30.123", result);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringNullThrows() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – this should throw a NullPointerException because the implementation
        // does not handle a null source value.
        LocalTimeConversions.toString(null, mockConverter);
    }
}
