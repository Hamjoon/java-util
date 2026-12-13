package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;

/**
 * Tests for {@link ZonedDateTimeConversions#toDouble(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toDouble_2_STest {

    @Test
    public void testToDouble() {
        // Arrange: a known ZonedDateTime instance (UTC) and a mock Converter (not used)
        ZonedDateTime zdt = ZonedDateTime.of(2020, 5, 4, 12, 34, 56, 0, ZoneOffset.UTC);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Expected double value – the epoch‑millisecond representation of the ZonedDateTime
        double expected = (double) zdt.toInstant().toEpochMilli();

        // Act: invoke the method under test
        double actual = ZonedDateTimeConversions.toDouble(zdt, mockConverter);

        // Assert: the conversion matches the expected epoch‑millisecond value
        assertEquals("ZonedDateTime should be converted to its epoch‑millisecond double representation",
                     expected, actual, 0.0);

        // Verify that the Converter argument is not used by the method
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
