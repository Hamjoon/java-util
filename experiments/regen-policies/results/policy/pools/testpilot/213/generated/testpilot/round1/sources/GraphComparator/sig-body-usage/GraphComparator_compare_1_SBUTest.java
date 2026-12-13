package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class GraphComparator_compare_1_SBUTest {

    /** Simple POJO used for the test – it has an ID and a mutable field. */
    public static class MyClass {
        private final int id;
        private String name;

        public MyClass(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() {
            return id;
        }

        // getters / setters not required for the test – GraphComparator uses reflection
    }

    @Test
    public void testCompare() throws Exception {
        // Arrange – two objects with the same ID but different logical state.
        MyClass source = new MyClass(1, "Alice");
        MyClass target = new MyClass(1, "Bob");

        // ID fetcher required by GraphComparator.
        GraphComparator.ID idFetcher = obj -> {
            if (obj instanceof MyClass) {
                return ((MyClass) obj).getId();
            }
            throw new IllegalArgumentException("Unsupported type");
        };

        // Act – compare the two graphs.
        List<Delta> deltas = GraphComparator.compare(source, target, idFetcher);

        // Assert – there should be exactly one delta indicating a field assignment.
        assertEquals("Exactly one delta expected", 1, deltas.size());

        Delta delta = deltas.get(0);

        // The command is stored in a private field named 'cmd'.  Use reflection to read it.
        Field cmdField = delta.getClass().getDeclaredField("cmd");
        cmdField.setAccessible(true);
        Command cmd = (Command) cmdField.get(delta);

        assertEquals("Delta command should be OBJECT_ASSIGN_FIELD",
                Command.OBJECT_ASSIGN_FIELD, cmd);

        // Verify that the delta refers to the differing field ('name').
        Field fieldNameField = delta.getClass().getDeclaredField("fieldName");
        fieldNameField.setAccessible(true);
        String fieldName = (String) fieldNameField.get(delta);
        assertEquals("Delta should reference the 'name' field", "name", fieldName);
    }
}
