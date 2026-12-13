package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.ZoneId;

/**
 * Tests the {@code BigIntegerConversions.toLocalDate(Object, Converter)} method.
 * The method delegates to {@code toZonedDateTime} and extracts the {@code LocalDate}
 * part, so we verify that the returned date matches the date component of the
 * {@code ZonedDateTime} supplied to the method.
 *
 * A real {@link Converter} instance is used (with default {@link ConverterOptions}),
 * because {@code Converter} is a final class with no no‑arg constructor.
 * The test passes a {@link ZonedDateTime} directly; the conversion from
 * {@code ZonedDateTime} to {@code ZonedDateTime} is an identity operation,
 * allowing us to focus on the {@code toLocalDate} logic.
 */
public class BigIntegerConversions_toLocalDate_9_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange: a known ZonedDateTime that we will also use as the input.
        ZonedDateTime expectedZdt = ZonedDateTime.of(
                2023, 5, 17, 12, 30, 0, 0, ZoneId.of("UTC")
        );

        // The Converter class requires a ConverterOptions instance.
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

        // Act: invoke the method under test, passing the ZonedDateTime directly.
        LocalDate result = BigIntegerConversions.toLocalDate(expectedZdt, converter);

        // Assert: the result should be the LocalDate part of the supplied ZonedDateTime.
        assertEquals("The LocalDate returned should match the date component of the ZonedDateTime provided.",
                expectedZdt.toLocalDate(), result);
    }
}
