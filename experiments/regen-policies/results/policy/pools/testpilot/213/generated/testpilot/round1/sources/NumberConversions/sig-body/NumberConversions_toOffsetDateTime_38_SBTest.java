package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link NumberConversions#toOffsetDateTime(Object, Converter)}.
 */
public class NumberConversions_toOffsetDateTime_38_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange – a mock Converter (the implementation under test does not need it for the
        // supplied input types, but the method signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Direct OffsetDateTime input – should be returned unchanged
        OffsetDateTime odtOriginal = OffsetDateTime.parse("2023-01-01T12:34:56+02:00");
        OffsetDateTime odtResult = NumberConversions.toOffsetDateTime(odtOriginal, mockConverter);
        assertThat("OffsetDateTime should be returned unchanged", odtResult, Matchers.equalTo(odtOriginal));

        // 2. ZonedDateTime input – should be converted to the same instant with the zone's offset
        ZonedDateTime zdt = ZonedDateTime.of(2023, 1, 1, 12, 34, 56, 0, ZoneId.of("Europe/Paris"));
        OffsetDateTime expectedFromZdt = zdt.toOffsetDateTime();
        OffsetDateTime fromZdtResult = NumberConversions.toOffsetDateTime(zdt, mockConverter);
        assertThat("ZonedDateTime should be converted to its equivalent OffsetDateTime",
                fromZdtResult, Matchers.equalTo(expectedFromZdt));

        // 3. ISO‑8601 String input – should be parsed into an OffsetDateTime
        String isoString = "2023-01-01T12:34:56+03:00";
        OffsetDateTime expectedFromString = OffsetDateTime.parse(isoString);
        OffsetDateTime fromStringResult = NumberConversions.toOffsetDateTime(isoString, mockConverter);
        assertThat("String should be parsed into the correct OffsetDateTime",
                fromStringResult, Matchers.equalTo(expectedFromString));
    }
}
