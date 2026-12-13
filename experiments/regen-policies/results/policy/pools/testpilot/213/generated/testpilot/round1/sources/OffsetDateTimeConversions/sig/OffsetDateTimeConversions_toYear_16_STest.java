package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.Year;

/**
 * Tests for {@link OffsetDateTimeConversions#toYear(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toYear_16_STest {

    @Test
    public void testToYear() {
        // Arrange: a known OffsetDateTime instance
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 17, 10, 15, 30, 0, ZoneOffset.ofHours(2));

        // A mock Converter – the method under test does not use it for OffsetDateTime inputs,
        // but we provide it to satisfy the signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the conversion
        Year result = OffsetDateTimeConversions.toYear(odt, mockConverter);

        // Assert: the extracted year matches the year of the OffsetDateTime
        assertThat(result, equalTo(Year.of(2023)));

        // Verify that the mock Converter was never interacted with (optional sanity check)
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
