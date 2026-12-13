package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.mockito.Mockito;

/**
 * Tests for {@link OffsetDateTimeConversions#toLong(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toLong_2_STest {

    @Test
    public void testToLong() {
        // Arrange: a known OffsetDateTime (UTC) and the expected epoch‑millisecond value.
        OffsetDateTime odt = OffsetDateTime.of(2020, 1, 2, 3, 4, 5, 0, ZoneOffset.UTC);
        long expected = odt.toInstant().toEpochMilli();

        // The Converter argument is not used by the implementation, but we provide a mock
        // to satisfy the method signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method.
        long actual = OffsetDateTimeConversions.toLong(odt, mockConverter);

        // Assert: the conversion yields the correct epoch‑millisecond value.
        assertEquals("OffsetDateTime should be converted to epoch milliseconds", expected, actual);
    }
}
