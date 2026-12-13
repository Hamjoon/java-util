package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import java.util.function.Predicate;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ReflectionUtils_getDeclaredFields_10_STest {

    @Test
    public void testGetDeclaredFields() {
        // Base class with a field that should NOT be returned (inherited fields are ignored)
        class Base {
            public long baseField;
        }

        // Subclass with two declared fields
        class Sub extends Base {
            private int subInt;
            protected String subStr;
        }

        // 1️⃣ Retrieve *all* declared fields (no filtering)
        List<Field> allFields = ReflectionUtils.getDeclaredFields(Sub.class, f -> true);
        // Only the two fields declared in Sub should be present
        assertEquals("Only fields declared in Sub should be returned", 2, allFields.size());
        assertThat(allFields, Matchers.containsInAnyOrder(
                Matchers.hasProperty("name", Matchers.is("subInt")),
                Matchers.hasProperty("name", Matchers.is("subStr"))
        ));

        // 2️⃣ Retrieve only fields of type int
        Predicate<Field> intFilter = f -> f.getType() == int.class;
        List<Field> intFields = ReflectionUtils.getDeclaredFields(Sub.class, intFilter);
        assertEquals("Exactly one int field should be returned", 1, intFields.size());
        assertEquals("subInt", intFields.get(0).getName());

        // 3️⃣ Verify that a filter that rejects everything yields an empty list
        List<Field> none = ReflectionUtils.getDeclaredFields(Sub.class, f -> false);
        assertTrue("Filter rejecting all fields should return an empty list", none.isEmpty());
    }
}
