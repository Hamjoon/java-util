package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ThrowableConversions_toMap_1_SBTest {

    // Keys used by ThrowableConversions.toMap – they are not exposed as public constants,
    // so we refer to them directly by their literal values.
    private static final String KEY_CLASS = "class";
    private static final String KEY_MESSAGE = "message";
    private static final String KEY_CAUSE = "cause";
    private static final String KEY_CAUSE_MESSAGE = "causeMessage";

    @Test
    public void testToMap() {
        // ----- case 1: throwable with a cause -----
        Exception cause = new Exception("inner cause message");
        RuntimeException withCause = new RuntimeException("outer exception message", cause);

        // Converter is not used by the implementation, but we pass a mock to satisfy the signature
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);

        Map<String, Object> resultWithCause = ThrowableConversions.toMap(withCause, mockConverter);

        // Verify required keys are present
        assertThat(resultWithCause, allOf(
                hasKey(KEY_CLASS),
                hasKey(KEY_MESSAGE),
                hasKey(KEY_CAUSE),
                hasKey(KEY_CAUSE_MESSAGE)
        ));

        // Verify values
        assertEquals(RuntimeException.class.getName(), resultWithCause.get(KEY_CLASS));
        assertEquals("outer exception message", resultWithCause.get(KEY_MESSAGE));
        assertEquals(Exception.class.getName(), resultWithCause.get(KEY_CAUSE));
        assertEquals("inner cause message", resultWithCause.get(KEY_CAUSE_MESSAGE));

        // ----- case 2: throwable without a cause -----
        IllegalArgumentException withoutCause = new IllegalArgumentException("no cause here");

        Map<String, Object> resultWithoutCause = ThrowableConversions.toMap(withoutCause, mockConverter);

        // Verify required keys are present and cause‑related keys are absent
        assertThat(resultWithoutCause, allOf(
                hasKey(KEY_CLASS),
                hasKey(KEY_MESSAGE)
        ));
        assertThat(resultWithoutCause, not(anyOf(
                hasKey(KEY_CAUSE),
                hasKey(KEY_CAUSE_MESSAGE)
        )));

        // Verify values
        assertEquals(IllegalArgumentException.class.getName(), resultWithoutCause.get(KEY_CLASS));
        assertEquals("no cause here", resultWithoutCause.get(KEY_MESSAGE));
    }
}
