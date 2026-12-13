package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.regex.Pattern;

public class ConcurrentSet_toString_3_SBTest {

    @Test
    public void testToString() {
        // 1. Empty set should produce "{}"
        ConcurrentSet<String> empty = new ConcurrentSet<>();
        assertEquals("Empty set string representation", "{}", empty.toString());

        // 2. Set containing itself should produce "{(this Set)}"
        ConcurrentSet<Object> selfRef = new ConcurrentSet<>();
        selfRef.add(selfRef);
        assertEquals("Self‑reference set string representation", "{(this Set)}", selfRef.toString());

        // 3. Normal set with multiple elements – order is not guaranteed,
        //    so we accept either "{a, b}" or "{b, a}".
        ConcurrentSet<String> normal = new ConcurrentSet<>();
        normal.add("a");
        normal.add("b");
        String result = normal.toString();

        // Verify the format starts with '{' and ends with '}'
        assertTrue("Result should start with '{'", result.startsWith("{"));
        assertTrue("Result should end with '}'", result.endsWith("}"));

        // Verify it contains both elements separated by ", "
        Pattern allowed = Pattern.compile("\\{a, b\\}|\\{b, a\\}");
        assertTrue("Result should be either '{a, b}' or '{b, a}'", allowed.matcher(result).matches());
    }
}
