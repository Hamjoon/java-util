package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.eq;

/**
 * Tests for {@link NumberConversions#toOffsetDateTime(Object, Converter)}.
 */
public class NumberConversions_toOffsetDateTime_36_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange – create a ZonedDateTime that the mock Converter will return
        ZonedDateTime zonedDateTime = ZonedDateTime.of(
                2023, 5, 17, 14, 30, 45, 123_000_000,
                ZoneId.of("Europe/Paris"));
        OffsetDateTime expected = zonedDateTime.toOffsetDateTime();

        // The method under test first checks for Number, so we must pass a Number instance.
        Long dummyInput = 42L;   // the actual value is irrelevant because of the mock

        // Mock a Converter that returns the above ZonedDateTime for the dummy Number input
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(eq(dummyInput), eq(ZonedDateTime.class)))
               .thenReturn(zonedDateTime);

        // Act – invoke the method under test
        OffsetDateTime actual = NumberConversions.toOffsetDateTime(dummyInput, mockConverter);

        // Assert – the result must be the OffsetDateTime derived from the mocked ZonedDateTime
        assertEquals("The OffsetDateTime returned should match the one derived from the mocked ZonedDateTime",
                     expected, actual);

        // Verify that the converter was asked to convert the original object to ZonedDateTime
        Mockito.verify(mockConverter).convert(eq(dummyInput), eq(ZonedDateTime.class));
    }
}
