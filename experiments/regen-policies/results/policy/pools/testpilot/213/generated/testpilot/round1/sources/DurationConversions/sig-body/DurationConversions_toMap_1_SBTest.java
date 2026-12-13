package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.time.Duration;
import java.util.Map;
import java.lang.reflect.Field;

import org.mockito.Mockito;

public class DurationConversions_toMap_1_SBTest {

    @Test
    public void testToMap() throws Exception {
        // Arrange
        Duration duration = Duration.ofSeconds(123, 456_000_000); // 123.456 seconds
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        Map result = DurationConversions.toMap(duration, mockConverter);

        // Assert
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // Retrieve the constant key name from DurationConversions (it may be package‑private)
        String keyName;
        try {
            Field f = DurationConversions.class.getDeclaredField("DURATION");
            f.setAccessible(true);
            keyName = (String) f.get(null);
        } catch (NoSuchFieldException e) {
            // Fallback to the expected literal if the field is not present
            keyName = "duration";
        }

        assertThat("Map should contain the expected key",
                result.keySet(), hasItem(keyName));
        assertEquals("Map value must be the string representation of the Duration",
                duration.toString(), result.get(keyName));
    }
}
