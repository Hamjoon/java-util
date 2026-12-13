package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.ZoneId;

/**
 * Tests the {@code BigIntegerConversions.toLocalDate(Object, Converter)} method.
 * The method delegates to {@code toZonedDateTime} and extracts the {@code LocalDate}
 * part, so we verify that the returned date matches the date component of the
 * {@code ZonedDateTime} supplied by a custom {@link Converter}.
 */
public class BigIntegerConversions_toLocalDate_9_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange: a dummy input (its value is irrelevant because the Converter
        // will ignore it) and a Converter that always returns a known ZonedDateTime.
        Object dummyInput = new Object();
        ZonedDateTime expectedZdt = ZonedDateTime.of(
                2023, 5, 17, 12, 30, 0, 0, ZoneId.of("UTC")
        );

        Converter stubConverter = new Converter() {
            @SuppressWarnings("unchecked")
            @Override
            public <T> T convert(Object from, Class<T> toClass) {
                if (toClass == ZonedDateTime.class) {
                    return (T) expectedZdt;
                }
                return null;
            }
        };

        // Act: invoke the method under test.
        LocalDate result = BigIntegerConversions.toLocalDate(dummyInput, stubConverter);

        // Assert: the result should be the LocalDate part of the ZonedDateTime we supplied.
        assertEquals("The LocalDate returned should match the date component of the ZonedDateTime provided by the Converter.",
                expectedZdt.toLocalDate(), result);
    }
}
