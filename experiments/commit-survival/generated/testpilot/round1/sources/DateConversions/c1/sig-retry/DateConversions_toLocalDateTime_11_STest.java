package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link DateConversions#toLocalDateTime(Object, Converter)}.
 *
 * The original test attempted to pass an object that {@code DateConversions} could not
 * recognise, which caused a {@code ClassCastException} because the implementation
 * casts the source to {@code java.util.Date} without an {@code instanceof} check.
 *
 * This fixed test supplies a {@code java.util.Date} instance, which is a supported
 * input type. The method should convert the {@code Date} to a {@code LocalDateTime}
 * using the system default time‑zone and must **not** delegate to the supplied
 * {@link Converter}. The test therefore verifies the correct conversion result
 * and also asserts that the mock converter is never invoked.
 */
public class DateConversions_toLocalDateTime_11_STest {

    @Test
    public void testToLocalDateTime_WithDateInput_ShouldConvertWithoutUsingConverter() {
        // Arrange: a java.util.Date representing 2023‑05‑10T12:34:56Z
        Instant instant = Instant.parse("2023-05-10T12:34:56Z");
        Date sourceDate = Date.from(instant);

        // Expected LocalDateTime using the system default zone
        LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());

        // Mock a Converter – it should never be called for a Date input
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        LocalDateTime actual = DateConversions.toLocalDateTime(sourceDate, mockConverter);

        // Assert: the conversion result matches the expected LocalDateTime
        assertEquals("The returned LocalDateTime should match the conversion of the Date",
                     expected, actual);

        // Verify: the fallback converter was never used
        Mockito.verifyNoInteractions(mockConverter);
    }
}
