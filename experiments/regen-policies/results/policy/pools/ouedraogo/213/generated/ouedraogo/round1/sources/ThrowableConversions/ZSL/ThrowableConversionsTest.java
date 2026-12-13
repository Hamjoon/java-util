package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ThrowableConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.util.Map;

import static com.cedarsoftware.util.convert.MapConversions.*;
import static org.junit.Assert.*;

public class ThrowableConversionsTest {

    /**
     * Helper to create a minimal Converter instance required by the API.
     * The {@code toMap} implementation does not actually use the Converter,
     * but the method signature requires it.
     */
    private static Converter createConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void toMap_IncludesClassAndMessage_WhenNoCause() {
        Exception ex = new Exception("top level message");
        Map<String, Object> result = ThrowableConversions.toMap(ex, createConverter());

        // Verify required entries
        assertEquals("Class entry must match the exception's class name",
                Exception.class.getName(), result.get(CLASS));
        assertEquals("Message entry must match the exception's message",
                "top level message", result.get(MESSAGE));

        // No cause, therefore no CAUSE or CAUSE_MESSAGE entries
        assertFalse("Result map should not contain a CAUSE key when there is no cause",
                result.containsKey(CAUSE));
        assertFalse("Result map should not contain a CAUSE_MESSAGE key when there is no cause",
                result.containsKey(CAUSE_MESSAGE));
    }

    @Test
    public void toMap_IncludesCauseAndCauseMessage_WhenCausePresent() {
        IllegalArgumentException cause = new IllegalArgumentException("invalid argument");
        RuntimeException top = new RuntimeException("runtime failure", cause);

        Map<String, Object> result = ThrowableConversions.toMap(top, createConverter());

        // Top level entries
        assertEquals(RuntimeException.class.getName(), result.get(CLASS));
        assertEquals("runtime failure", result.get(MESSAGE));

        // Cause entries
        assertEquals(IllegalArgumentException.class.getName(), result.get(CAUSE));
        assertEquals("invalid argument", result.get(CAUSE_MESSAGE));
    }

    @Test
    public void toMap_HandlesNullMessageAndNullCauseMessage() {
        // Cause with null message
        NullPointerException cause = new NullPointerException();
        // Top exception with null message but with a cause
        Exception top = new Exception(null, cause);

        Map<String, Object> result = ThrowableConversions.toMap(top, createConverter());

        // Verify that null messages are represented as null values in the map
        assertNull("Message should be null when exception's message is null", result.get(MESSAGE));
        assertEquals(NullPointerException.class.getName(), result.get(CAUSE));
        assertNull("Cause message should be null when cause's message is null", result.get(CAUSE_MESSAGE));
    }

    @Test(expected = ClassCastException.class)
    public void toMap_ThrowsClassCastException_WhenObjectIsNotThrowable() {
        // Pass a non‑Throwable object; the method casts directly to Throwable.
        String notAThrowable = "I am not a throwable";
        ThrowableConversions.toMap(notAThrowable, createConverter());
    }

    @Test(expected = NullPointerException.class)
    public void toMap_ThrowsNullPointerException_WhenFromIsNull() {
        // The implementation does not guard against a null argument.
        ThrowableConversions.toMap(null, createConverter());
    }

    @Test
    public void toMap_IgnoresConverterParameter() {
        // Create a converter that would throw if used (hypothetical scenario).
        // Since ThrowableConversions does not use the converter, the call must succeed.
        Exception ex = new Exception("test");
        Converter bogusConverter = new Converter(new ConverterOptions()) {
            @Override
            public <T> T convert(Object from, Class<T> toType) {
                fail("Converter should not be used by ThrowableConversions.toMap");
                return null; // unreachable
            }
        };

        Map<String, Object> result = ThrowableConversions.toMap(ex, bogusConverter);
        assertEquals("test", result.get(MESSAGE));
    }
}
