package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.Date;
import static org.junit.Assert.assertEquals;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toDate(Object, Converter)}.
 *
 * The original test used a {@code String} as the source value, which caused a
 * {@code ClassCastException} because {@code NumberConversions.toDate} expects a
 * {@code Number} (or a value that can be converted via the supplied {@code Converter}).
 * This fixed version supplies a {@code Long} directly, which is the natural
 * representation for epoch‑millis, and verifies that the conversion occurs
 * without delegating to the {@code Converter}.
 */
public class NumberConversions_toDate_27_SBTest {

    @Test
    public void testToDate() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        long expectedMillis = 1622505600000L; // 2021‑06‑01T00:00:00Z
        Long source = expectedMillis;        // a Number, not a String

        // Act
        Date actualDate = NumberConversions.toDate(source, mockConverter);

        // Assert
        assertEquals(new Date(expectedMillis), actualDate);
        // The converter should not be invoked because the source is already a Number.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
