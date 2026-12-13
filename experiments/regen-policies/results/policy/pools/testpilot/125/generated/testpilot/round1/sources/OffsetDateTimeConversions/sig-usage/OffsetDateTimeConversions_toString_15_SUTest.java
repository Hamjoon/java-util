package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentMatchers;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link OffsetDateTimeConversions#toString(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toString_15_SUTest {

    @Test
    public void testToString() {
        // -------------------------------------------------
        // 1) When the source object is an OffsetDateTime we expect the ISO‑8601 string.
        // -------------------------------------------------
        OffsetDateTime odt = OffsetDateTime.of(
                2023, 5, 10,               // year, month, day
                15, 30, 45, 123_456_789,   // hour, minute, second, nano
                ZoneOffset.ofHoursMinutes(2, 30)); // +02:30 offset

        // a mock Converter – it should NOT be used for OffsetDateTime values
        Converter mockConverter = Mockito.mock(Converter.class);

        String resultFromOdt = OffsetDateTimeConversions.toString(odt, mockConverter);
        assertEquals("OffsetDateTime should be converted to its ISO‑8601 string",
                odt.toString(), resultFromOdt);

        // verify that the mock was never touched
        Mockito.verifyZeroInteractions(mockConverter);

        // -------------------------------------------------
        // 2) When the source object is NOT an OffsetDateTime we expect delegation to the Converter.
        // -------------------------------------------------
        String nonOdt = "some arbitrary object";
        // stub the mock to return a known value when asked to convert to String
        Mockito.when(mockConverter.convert(ArgumentMatchers.eq(nonOdt), ArgumentMatchers.eq(String.class)))
               .thenReturn("delegated-string");

        String resultFromNonOdt = OffsetDateTimeConversions.toString(nonOdt, mockConverter);
        assertEquals("Non‑OffsetDateTime values should be delegated to the Converter",
                "delegated-string", resultFromNonOdt);

        // verify that the converter was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(ArgumentMatchers.eq(nonOdt), ArgumentMatchers.eq(String.class));
    }
}
