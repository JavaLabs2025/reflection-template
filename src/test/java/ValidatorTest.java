
import org.example.classes.Person;
import org.example.generator.Generator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PersonTest {

    private final Generator generator = new Generator();

    @Test
    void person_isGenerated() throws Exception {
        Object result = generator.generateValueOfType(Person.class);
        assertInstanceOf(Person.class, result);
    }

    @Test
    void person_nameIsNotEmpty() throws Exception {
        Person p = (Person) generator.generateValueOfType(Person.class);
        assertNotNull(p.getName());
        assertFalse(p.getName().isEmpty());
    }

    @Test
    void person_birthDaysGreaterThan1910() throws Exception {
        for (int i = 0; i < 50; i++) {
            Person p = (Person) generator.generateValueOfType(Person.class);
            assertTrue(p.getBirthDaysSince1900() > 3652,
                    "birthDaysSince1900 must be > days since 1910, but was "
                            + p.getBirthDaysSince1900());
        }
    }
}