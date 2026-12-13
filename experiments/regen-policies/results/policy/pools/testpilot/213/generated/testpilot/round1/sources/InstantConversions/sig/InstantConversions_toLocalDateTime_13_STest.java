package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalDateTime;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class InstantConversions_toLocalDateTime_13_STest {

    @Test
    public void testToLocalDateTime() {
        // Arrange
        LocalDateTime expected = LocalDateTime.of(2023, 1, 1, 12, 34, 56);
        Converter mockConverter = mock(Converter.class);

        // When a String is supplied, the mock should be used to perform the conversion.
        when(mockConverter.convert("2023-01-01T12:34:56", LocalDateTime.class)).thenReturn(expected);

        // Act – conversion from a String (delegated to the Converter)
        Object fromString = "2023-01-01T12:34:56";
        LocalDateTime resultFromString = InstantConversions.toLocalDateTime(fromString, mockConverter);

        // Assert – result matches the mock's return value and the converter was invoked exactly once.
        assertEquals("Conversion from String should return the value supplied by the mock Converter",
                     expected, resultFromString);
        verify(mockConverter, times(1)).convert(fromString, LocalDateTime.class);

        // Act – conversion from an already‑compatible LocalDateTime (should bypass the Converter)
        LocalDateTime fromLdt = expected;
        LocalDateTime resultFromLdt = InstantConversions.toLocalDateTime(fromLdt, mockConverter);

        // Assert – the same instance is returned and no additional Converter calls occur.
        assertSame("When the source is already a LocalDateTime, the same instance should be returned",
                   fromLdt, resultFromLdt);
        verifyNoMoreInteractions(mockConverter);
    }
}
