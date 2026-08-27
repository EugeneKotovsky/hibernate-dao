package ru.netology.springjpa;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import ru.netology.springjpa.model.Person;
import ru.netology.springjpa.model.PersonId;
import ru.netology.springjpa.repository.PersonRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:spring_jpa;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.flyway.enabled=true",
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.sql.init.mode=never"
})
@AutoConfigureMockMvc
@Sql(statements = {
        "DELETE FROM PERSONS",
        "INSERT INTO PERSONS(name, surname, age, phone_number, city_of_living) VALUES ('Alexey', 'Ivanov', 30, '+79990000000', 'Moscow')",
        "INSERT INTO PERSONS(name, surname, age, phone_number, city_of_living) VALUES ('Maria', 'Petrova', 25, '+79990000001', 'Moscow')",
        "INSERT INTO PERSONS(name, surname, age, phone_number, city_of_living) VALUES ('Ivan', 'Sidorov', 40, '+79990000002', 'Kazan')"
})
class PersonControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PersonRepository personRepository;

    @Test
    void shouldReturnPersonsByCity() throws Exception {
        mockMvc.perform(get("/persons/by-city").param("city", "Moscow"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Alexey"))
                .andExpect(jsonPath("$[1].name").value("Maria"));
    }

    @Test
    void shouldReturnEmptyListForUnknownCity() throws Exception {
        mockMvc.perform(get("/persons/by-city").param("city", "Omsk"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void shouldReturnPersonsYoungerThanAgeInAscendingOrder() throws Exception {
        mockMvc.perform(get("/persons/by-age").param("age", "35"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].age").value(25))
                .andExpect(jsonPath("$[1].age").value(30));
    }

    @Test
    void shouldReturnPersonByNameAndSurname() throws Exception {
        mockMvc.perform(get("/persons/by-name-and-surname")
                        .param("name", "Maria")
                        .param("surname", "Petrova"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Maria"))
                .andExpect(jsonPath("$.surname").value("Petrova"))
                .andExpect(jsonPath("$.age").value(25));
    }

    @Test
    void shouldReturnNotFoundForUnknownPerson() throws Exception {
        mockMvc.perform(get("/persons/by-name-and-surname")
                        .param("name", "Unknown")
                        .param("surname", "Person"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldProvideCrudOperations() {
        Person person = new Person("Pavel", "Morozov", 28, "+79990000003", "Omsk");
        PersonId personId = new PersonId("Pavel", "Morozov", 28);

        personRepository.save(person);

        assertThat(personRepository.findById(personId)).isPresent();

        personRepository.deleteById(personId);

        assertThat(personRepository.existsById(personId)).isFalse();
    }
}
