package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.Instant;
import java.time.LocalDateTime;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class InstantConversions_toLocalDateTime_13_STest {

    @Test
    public void testToLocalDateTime() {
        // Arrange
        LocalDateTime expected = LocalDateTime.of(2023, 1, 1, 12, 34, 56);
        Converter mockConverter = mock(Converter.class);

        // The source must be an Instant – the implementation casts to Instant before delegating.
        Instant sourceInstant = Instant.parse("2023-01-01T12:34:56Z");

        // When an Instant is supplied, the mock should be used to perform the conversion.
        when(mockConverter.convert(sourceInstant, LocalDateTime.class)).thenReturn(expected);

        // Act – conversion from an Instant (delegated to the Converter)
        LocalDateTime resultFromInstant = InstantConversions.toLocalDateTime(sourceInstant, mockConverter);

        // Assert – result matches the mock's return value and the converter was invoked exactly once.
        assertEquals("Conversion from Instant should return the value supplied by the mock Converter",
                     expected, resultFromInstant);
        verify(mockConverter, times(1)).convert(sourceInstant, LocalDateTime.class);

        // Act – conversion from an already‑compatible LocalDateTime (should bypass the Converter)
        LocalDateTime fromLdt = expected;
        LocalDateTime resultFromLdt = InstantConversions.toLocalDateTime(fromLdt, mockConverter);

        // Assert – the same instance is returned and no additional Converter calls occur.
        assertSame("When the source is already a LocalDateTime, the same instance should be returned",
                   fromLdt, resultFromLdt);
        verifyNoMoreInteractions(mockConverter);
    }
}
