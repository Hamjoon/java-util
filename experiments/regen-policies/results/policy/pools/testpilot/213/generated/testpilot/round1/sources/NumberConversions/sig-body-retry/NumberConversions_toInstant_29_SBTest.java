package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import java.time.Instant;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toInstant(Object, Converter)}.
 *
 * The original test passed a {@link String} as the source value, which caused a
 * {@code ClassCastException} because {@code NumberConversions.toInstant} expects
 * the source to be a {@link Number}.  The fixed test supplies a {@code Long}
 * (which is a {@code Number}) and verifies that the conversion produces the
 * correct {@link Instant}.  It also confirms that the {@link Converter}
 * argument is not used when the source is already a {@code Number}.
 */
public class NumberConversions_toInstant_29_SBTest {

    @Test
    public void testToInstant_WithNumberSource() {
        // Arrange
        long epochMilli = 1_609_459_200_123L;               // 2021‑01‑01T00:00:00.123Z
        Object source = epochMilli;                        // a Number (Long)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        Instant instant = NumberConversions.toInstant(source, mockConverter);

        // Assert
        assertEquals("Instant should be created directly from the Number source",
                     Instant.ofEpochMilli(epochMilli), instant);

        // The converter should not be invoked because the source is already a Number
        Mockito.verifyNoInteractions(mockConverter);
    }
}
