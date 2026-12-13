package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toDuration(Object, Converter)}.
 */
public class StringConversions_toDuration_19_STest {

    @Test
    public void testToDuration() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert a textual representation of a duration.
        // Use ISO‑8601 format which Duration.parse can handle.
        String textual = "P1DT2H3M4S";
        Duration expectedFromText = Duration.ofDays(1)
                                            .plusHours(2)
                                            .plusMinutes(3)
                                            .plusSeconds(4);

        // Act
        Duration actualFromText = StringConversions.toDuration(textual, mockConverter);

        // Assert
        assertEquals("String representation should be parsed correctly",
                     expectedFromText, actualFromText);

        // 2. Pass an already‑converted Duration – the method should return the same instance.
        Duration original = Duration.ofMinutes(5);
        Duration returned = StringConversions.toDuration(original, mockConverter);

        assertSame("When a Duration is supplied it should be returned unchanged",
                   original, returned);
    }
}
