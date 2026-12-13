package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConcurrentSet_toString_3_SBTest {

    @Test
    public void testToString() {
        // 1. Empty set should return "{}"
        ConcurrentSet<String> empty = new ConcurrentSet<>();
        assertEquals("{}", empty.toString());

        // 2. Non‑empty set should be formatted with braces, commas and spaces
        ConcurrentSet<Integer> numbers = new ConcurrentSet<>();
        numbers.add(1);
        numbers.add(2);
        String result = numbers.toString();

        // basic structure
        assertTrue("Result should start with '{' and end with '}'", result.startsWith("{") && result.endsWith("}"));
        // contains both elements (order is not guaranteed)
        assertThat(result, Matchers.allOf(
                Matchers.containsString("1"),
                Matchers.containsString("2")
        ));
        // contains the separator ", "
        assertTrue("Result should contain a comma and a space between elements", result.contains(", "));

        // 3. Self‑reference should be rendered as "(this Set)"
        ConcurrentSet<Object> selfRef = new ConcurrentSet<>();
        selfRef.add(selfRef);
        assertEquals("{(this Set)}", selfRef.toString());
    }
}
