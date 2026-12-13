package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalTime;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class BigDecimalConversions_toLocalTime_4_STest {

    @Test
    public void testToLocalTime() {
        // Arrange: a LocalTime instance and a mock Converter that should never be used
        LocalTime expected = LocalTime.of(13, 45, 30, 123_456_789);
        // Converter is a raw type in this library, so we mock it without generics
        @SuppressWarnings("unchecked")
        Converter mockConverter = mock(Converter.class);

        // Act: invoke the static conversion method
        LocalTime actual = BigDecimalConversions.toLocalTime(expected, mockConverter);

        // Assert: the same instance is returned and the converter was not interacted with
        assertSame("When the source object is already a LocalTime the same instance must be returned",
                expected, actual);
        verifyNoInteractions(mockConverter);
    }
}
