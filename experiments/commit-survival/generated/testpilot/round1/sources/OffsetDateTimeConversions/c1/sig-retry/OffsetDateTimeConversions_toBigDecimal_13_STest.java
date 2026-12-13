package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import org.mockito.Mockito;

/**
 * Tests the {@code OffsetDateTimeConversions#toBigDecimal(Object, Converter)} method.
 */
public class OffsetDateTimeConversions_toBigDecimal_13_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange – a known OffsetDateTime with nanosecond precision
        OffsetDateTime odt = OffsetDateTime.of(
                2020, 1, 2,               // 2020‑01‑02
                3, 4, 5,                  // 03:04:05
                123_456_789,              // 123,456,789 nanoseconds
                ZoneOffset.UTC);          // UTC

        // Expected BigDecimal: epoch seconds + fractional nanoseconds
        // 2020‑01‑02T03:04:05Z = 1 577 934 245 seconds since epoch
        // Fractional part = 0.123456789
        BigDecimal expected = new BigDecimal("1577934245.123456789");

        // A mock Converter that should never be invoked for a direct OffsetDateTime conversion
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        BigDecimal result = OffsetDateTimeConversions.toBigDecimal(odt, mockConverter);

        // Assert – correct conversion
        assertNotNull("Result must not be null", result);
        assertThat("Converted value must match expected epoch representation",
                result, comparesEqualTo(expected));

        // Verify that the mock Converter was not used
        Mockito.verifyNoInteractions(mockConverter);

        // Additional check: null input should yield null (covers a second branch in the same test)
        assertNull("Null input should return null",
                OffsetDateTimeConversions.toBigDecimal(null, mockConverter));
    }
}
