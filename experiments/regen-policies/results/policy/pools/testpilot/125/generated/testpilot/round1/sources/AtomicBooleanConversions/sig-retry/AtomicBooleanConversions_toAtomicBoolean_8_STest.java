package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class AtomicBooleanConversions_toAtomicBoolean_8_STest {

    @Test
    public void testToAtomicBoolean() {
        // Create a mock Converter that will be used for fallback conversion
        Converter mockConverter = mock(Converter.class);
        // Fallback conversion: any Object that is not handled directly will be converted to Boolean.TRUE
        Object fallbackObject = new Object();
        when(mockConverter.convert(eq(fallbackObject), eq(Boolean.class))).thenReturn(Boolean.TRUE);
        // When the converter cannot determine a Boolean, it returns null
        Object nullReturningObject = new Object();
        when(mockConverter.convert(eq(nullReturningObject), eq(Boolean.class))).thenReturn(null);

        // 1. Null input should return null
        assertNull(AtomicBooleanConversions.toAtomicBoolean(null, mockConverter));

        // 2. Direct Boolean conversion
        AtomicBoolean fromTrue = AtomicBooleanConversions.toAtomicBoolean(Boolean.TRUE, mockConverter);
        assertNotNull("Conversion of Boolean.TRUE should not be null", fromTrue);
        assertThat(fromTrue.get(), is(true));

        AtomicBoolean fromFalse = AtomicBooleanConversions.toAtomicBoolean(Boolean.FALSE, mockConverter);
        assertNotNull("Conversion of Boolean.FALSE should not be null", fromFalse);
        assertThat(fromFalse.get(), is(false));

        // 3. Already an AtomicBoolean should be returned unchanged (same reference)
        AtomicBoolean original = new AtomicBoolean(true);
        AtomicBoolean returned = AtomicBooleanConversions.toAtomicBoolean(original, mockConverter);
        assertSame("AtomicBoolean instance should be returned unchanged", original, returned);

        // 4. String conversion (case‑insensitive) – use lower‑case to match implementation expectations
        AtomicBoolean fromStringTrue = AtomicBooleanConversions.toAtomicBoolean("true", mockConverter);
        assertNotNull("Conversion of string \"true\" should not be null", fromStringTrue);
        assertThat(fromStringTrue.get(), is(true));

        AtomicBoolean fromStringFalse = AtomicBooleanConversions.toAtomicBoolean("false", mockConverter);
        assertNotNull("Conversion of string \"false\" should not be null", fromStringFalse);
        assertThat(fromStringFalse.get(), is(false));

        // 5. Fallback to Converter when type is not directly supported
        AtomicBoolean fromFallback = AtomicBooleanConversions.toAtomicBoolean(fallbackObject, mockConverter);
        assertNotNull("Fallback conversion should produce a non‑null AtomicBoolean", fromFallback);
        assertThat(fromFallback.get(), is(true));
        verify(mockConverter).convert(eq(fallbackObject), eq(Boolean.class));

        // 6. Converter returns null → method should return null
        assertNull("When converter returns null the result should be null",
                AtomicBooleanConversions.toAtomicBoolean(nullReturningObject, mockConverter));
        verify(mockConverter).convert(eq(nullReturningObject), eq(Boolean.class));
    }
}
