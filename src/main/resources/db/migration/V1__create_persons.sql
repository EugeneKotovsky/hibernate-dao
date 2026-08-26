CREATE TABLE PERSONS (
    name VARCHAR(100) NOT NULL,
    surname VARCHAR(100) NOT NULL,
    age INTEGER NOT NULL,
    phone_number VARCHAR(20),
    city_of_living VARCHAR(100),
    PRIMARY KEY (name, surname, age)
);
