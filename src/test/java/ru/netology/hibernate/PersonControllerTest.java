package ru.netology.hibernate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:hibernate_dao;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE",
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
        "INSERT INTO PERSONS(name, surname, age, phone_number, city_of_living) VALUES ('Maria', 'Petrova', 25, '+79990000001', 'MOSCOW')",
        "INSERT INTO PERSONS(name, surname, age, phone_number, city_of_living) VALUES ('Ivan', 'Sidorov', 40, '+79990000002', 'Kazan')"
})
class PersonControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnPersonsByCityIgnoringCase() throws Exception {
        mockMvc.perform(get("/persons/by-city").param("city", "mOsCoW"))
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
}
