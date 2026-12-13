package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import java.util.function.Predicate;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getAllDeclaredFields_13_STest {

    // Simple inheritance hierarchy for testing
    static class Base {
        private int baseInt;
        protected String baseString;
        public static final long BASE_STATIC = 42L;
    }

    static class Sub extends Base {
        public double subDouble;
        private boolean subBool;
    }

    @Test
    public void testGetAllDeclaredFields() {
        // 1️⃣ Retrieve **all** declared fields (no filtering)
        List<Field> allFields = ReflectionUtils.getAllDeclaredFields(Sub.class, f -> true);
        // Expect 5 instance fields (static fields are usually ignored by such utilities,
        // but we don't know the exact implementation – we only assert the presence of the
        // instance fields we care about).
        assertThat(allFields, hasSize(greaterThanOrEqualTo(5)));
        assertThat(allFields, hasItems(
                hasProperty("name", is("baseInt")),
                hasProperty("name", is("baseString")),
                hasProperty("name", is("subDouble")),
                hasProperty("name", is("subBool"))
        ));

        // 2️⃣ Retrieve only fields of type int
        Predicate<Field> intFilter = f -> f.getType() == int.class;
        List<Field> intFields = ReflectionUtils.getAllDeclaredFields(Sub.class, intFilter);
        assertThat(intFields, hasSize(1));
        assertThat(intFields.get(0).getName(), is("baseInt"));

        // 3️⃣ Retrieve only fields whose name starts with "sub"
        Predicate<Field> subNameFilter = f -> f.getName().startsWith("sub");
        List<Field> subFields = ReflectionUtils.getAllDeclaredFields(Sub.class, subNameFilter);
        assertThat(subFields, containsInAnyOrder(
                hasProperty("name", is("subDouble")),
                hasProperty("name", is("subBool"))
        ));
    }
}
