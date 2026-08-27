package ru.netology.springjpa.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import ru.netology.springjpa.model.Person;

import java.util.List;

@Repository
public class PersonRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional(readOnly = true)
    public List<Person> getPersonsByCity(String city) {
        return entityManager.createQuery(
                        "SELECT p FROM Person p "
                                + "WHERE LOWER(p.cityOfLiving) = LOWER(:city) "
                                + "ORDER BY p.name, p.surname, p.age",
                        Person.class
                )
                .setParameter("city", city)
                .getResultList();
    }
}
