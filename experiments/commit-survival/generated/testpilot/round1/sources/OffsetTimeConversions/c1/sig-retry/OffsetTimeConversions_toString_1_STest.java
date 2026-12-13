package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import org.mockito.Mockito;

/**
 * Tests for {@link OffsetTimeConversions#toString(Object, Converter)}.
 */
public class OffsetTimeConversions_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange – create a representative OffsetTime instance
        OffsetTime offsetTime = OffsetTime.of(
                12,                     // hour
                34,                     // minute
                56,                     // second
                123_456_789,            // nanosecond
                ZoneOffset.ofHoursMinutes(5, 30) // +05:30 offset
        );

        // Act – invoke the method under test with a mocked Converter (not used by the implementation)
        Converter mockConverter = Mockito.mock(Converter.class);
        String result = OffsetTimeConversions.toString(offsetTime, mockConverter);

        // Assert – the conversion should be the same as OffsetTime.toString()
        assertEquals("The string representation should match OffsetTime.toString()", offsetTime.toString(), result);
    }

    @Test
    public void testToStringWithNullValue() {
        // Arrange – a mocked Converter (the implementation does not use it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – the method is not null‑safe and should throw a NullPointerException
        assertThrows(NullPointerException.class,
                () -> OffsetTimeConversions.toString(null, mockConverter));
    }
}
