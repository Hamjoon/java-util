package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.LocalDateTime;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link OffsetDateTimeConversions#toLocalDateTime(Object, Converter)}.
 *
 * The original test used a {@link CompactLinkedMap} as the source object, which caused a
 * {@code ClassCastException} because {@code OffsetDateTimeConversions.toLocalDateTime}
 * casts the source directly to {@code OffsetDateTime} before attempting any conversion.
 *
 * This fixed version supplies a genuine {@code OffsetDateTime} instance, allowing the
 * method to succeed. The mock {@link Converter} is still provided to verify that it is
 * *not* invoked when the source is already an {@code OffsetDateTime}.
 */
public class OffsetDateTimeConversions_toLocalDateTime_3_SBTest {

    @Test
    public void testToLocalDateTime_WithOffsetDateTimeInput() {
        // Arrange: create a known OffsetDateTime and the expected LocalDateTime.
        OffsetDateTime source = OffsetDateTime.of(
                2023, 5, 10, 15, 30, 45, 0, ZoneOffset.UTC);
        LocalDateTime expected = source.toLocalDateTime();

        // Mock the Converter – it should not be called because the source is already an OffsetDateTime.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test.
        LocalDateTime actual = OffsetDateTimeConversions.toLocalDateTime(source, mockConverter);

        // Assert: the result matches the expected LocalDateTime.
        assertNotNull("Result should not be null", actual);
        assertThat(actual, is(equalTo(expected)));

        // Verify that the converter was never used.
        Mockito.verifyNoInteractions(mockConverter);
    }

    @Test
    public void testToLocalDateTime_UsesConverterWhenNotOffsetDateTime() {
        // Arrange: create a ZonedDateTime that the mock converter will return.
        // The source object is deliberately not an OffsetDateTime to force conversion via the mock.
        java.time.ZonedDateTime zoned = java.time.ZonedDateTime.of(
                2023, 5, 10, 15, 30, 45, 0, ZoneOffset.UTC);
        LocalDateTime expected = zoned.toLocalDateTime();

        // The source object can be any non‑OffsetDateTime value; we use CompactLinkedMap as before.
        Object source = new CompactLinkedMap();

        // Mock the Converter to return the prepared ZonedDateTime when asked for a ZonedDateTime.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(source, java.time.ZonedDateTime.class))
               .thenReturn(zoned);

        // Act: invoke the method under test.
        LocalDateTime actual = OffsetDateTimeConversions.toLocalDateTime(source, mockConverter);

        // Assert: the conversion result matches the expected LocalDateTime.
        assertNotNull("Result should not be null", actual);
        assertThat(actual, is(equalTo(expected)));

        // Verify that the converter was called exactly once with the correct arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(source, java.time.ZonedDateTime.class);
    }
}
