package ru.netology.springjpa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.netology.springjpa.model.Person;
import ru.netology.springjpa.model.PersonId;

import java.util.List;
import java.util.Optional;

public interface PersonRepository extends JpaRepository<Person, PersonId> {

    List<Person> findByCityOfLiving(String city);

    List<Person> findByAgeLessThanOrderByAgeAsc(int age);

    Optional<Person> findByNameAndSurname(String name, String surname);
}
