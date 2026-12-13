package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.Traverser;
import com.cedarsoftware.util.Traverser.NodeVisit;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;
import java.util.function.Consumer;
import java.lang.reflect.Field;

public class Traverser_traverse_1_SDUTest {

    // Simple POJOs used for the traversal test
    public static class Address {
        String city;

        public Address(String city) {
            this.city = city;
        }
    }

    public static class Person {
        String name;
        Address address;

        public Person(String name, Address address) {
            this.name = name;
            this.address = address;
        }
    }

    @Test
    public void testTraverse() {
        // Build an object graph: Person -> Address -> String (city)
        Person root = new Person("John", new Address("NewYork"));

        // Skip traversing into String instances – we only want to visit Person and Address nodes
        Set<Class<?>> classesToSkip = new HashSet<>();
        classesToSkip.add(String.class);

        // Capture visited nodes and their field maps
        List<Object> visitedNodes = new ArrayList<>();
        List<Map<Field, Object>> visitedFieldMaps = new ArrayList<>();

        Consumer<NodeVisit> visitor = visit -> {
            visitedNodes.add(visit.getNode());
            visitedFieldMaps.add(visit.getFields());
        };

        // Perform the traversal
        Traverser.traverse(root, visitor, classesToSkip);

        // -----------------------------------------------------------------
        // Verify that exactly two nodes were visited: the Person and the Address
        // -----------------------------------------------------------------
        assertThat("Exactly two distinct nodes should be visited", visitedNodes,
                Matchers.containsInAnyOrder(root, root.address));

        // Ensure that no String instances were visited as nodes
        for (Object node : visitedNodes) {
            assertFalse("String instances must be skipped", node instanceof String);
        }

        // -----------------------------------------------------------------
        // Verify field information for each visited node
        // -----------------------------------------------------------------
        // Helper to find the field map for a given node instance
        Map<Field, Object> fieldsForPerson = null;
        Map<Field, Object> fieldsForAddress = null;
        for (int i = 0; i < visitedNodes.size(); i++) {
            Object node = visitedNodes.get(i);
            if (node == root) {
                fieldsForPerson = visitedFieldMaps.get(i);
            } else if (node == root.address) {
                fieldsForAddress = visitedFieldMaps.get(i);
            }
        }

        // Person should have two fields: name (String) and address (Address)
        assertNotNull("Fields for Person should be captured", fieldsForPerson);
        assertEquals("Person should have exactly 2 fields", 2, fieldsForPerson.size());

        // Verify presence and values of Person fields
        Field nameField = null;
        Field addressField = null;
        for (Field f : fieldsForPerson.keySet()) {
            if (f.getName().equals("name")) {
                nameField = f;
            } else if (f.getName().equals("address")) {
                addressField = f;
            }
        }
        assertNotNull("Person should have a 'name' field", nameField);
        assertNotNull("Person should have an 'address' field", addressField);
        assertEquals("Person.name value should match", "John", fieldsForPerson.get(nameField));
        assertEquals("Person.address value should match", root.address, fieldsForPerson.get(addressField));

        // Address should have one field: city (String)
        assertNotNull("Fields for Address should be captured", fieldsForAddress);
        assertEquals("Address should have exactly 1 field", 1, fieldsForAddress.size());

        Field cityField = null;
        for (Field f : fieldsForAddress.keySet()) {
            if (f.getName().equals("city")) {
                cityField = f;
            }
        }
        assertNotNull("Address should have a 'city' field", cityField);
        assertEquals("Address.city value should match", "NewYork", fieldsForAddress.get(cityField));
    }
}
