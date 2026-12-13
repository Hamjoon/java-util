package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ZonedDateTimeConversions#toLong(Object, Converter)}.
 *
 * The {@code toLong} method only supports {@link ZonedDateTime} instances directly.
 * For any other type it will attempt to cast the argument to {@code ZonedDateTime},
 * which results in a {@link ClassCastException}.  This test therefore verifies the
 * successful conversion of a proper {@code ZonedDateTime} and confirms that an
 * inappropriate argument fails as expected.
 */
public class ZonedDateTimeConversions_toLong_1_STest {

    @Test
    public void testToLong_WithZonedDateTime_DirectConversion() {
        // Arrange – a known ZonedDateTime in UTC
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 12, 30, 45, 0, ZoneId.of("UTC"));
        long expectedEpochMilli = zdt.toInstant().toEpochMilli();

        // A mock Converter that must NOT be used for a ZonedDateTime input
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        long actual = ZonedDateTimeConversions.toLong(zdt, mockConverter);

        // Assert – value matches and the mock was never interacted with
        assertThat("Epoch milli from ZonedDateTime should match", actual, is(expectedEpochMilli));
        Mockito.verifyNoInteractions(mockConverter);
    }

    @Test
    public void testToLong_WithInvalidType_ThrowsClassCastException() {
        // Arrange – a value that is NOT a ZonedDateTime
        String notZdt = "2023-05-10T12:30:45Z";

        // A mock Converter (its behaviour is irrelevant because the method will
        // attempt a direct cast before delegating to the converter)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – a ClassCastException is expected
        assertThrows(ClassCastException.class, () -> {
            ZonedDateTimeConversions.toLong(notZdt, mockConverter);
        });

        // Verify that the converter was never called – the method fails before
        // any conversion attempt.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
