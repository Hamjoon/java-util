package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.ZoneId;

/**
 * Tests for {@link NumberConversions#toLocalDateTime(Object, Converter)}.
 */
public class NumberConversions_toLocalDateTime_34_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange: a known ZonedDateTime and a mock Converter that returns it
        ZonedDateTime expectedZdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("UTC"));
        LocalDateTime expectedLdt = expectedZdt.toLocalDateTime();

        // The Converter interface in the Cedar library has a generic convert method.
        // We mock it to return our expected ZonedDateTime for a specific numeric input.
        Converter converter = Mockito.mock(Converter.class);
        Long inputNumber = 123L; // any Number instance works
        Mockito.when(converter.convert(Mockito.eq(inputNumber), Mockito.eq(ZonedDateTime.class)))
               .thenReturn(expectedZdt);

        // Act: invoke the method under test
        LocalDateTime actual = NumberConversions.toLocalDateTime(inputNumber, converter);

        // Assert: the result should be the LocalDateTime part of the mocked ZonedDateTime
        assertEquals("The converted LocalDateTime should match the expected value", expectedLdt, actual);

        // Verify that the converter was called exactly once with the correct target type
        Mockito.verify(converter).convert(inputNumber, ZonedDateTime.class);
    }
}
