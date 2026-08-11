package com.starosta.orm;

import com.starosta.orm.entity.DefaultQueryGenerator;
import com.starosta.orm.entity.Person;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DefaultQueryGeneratorTest {
    @DisplayName("test generate select all")
    @Test
    public void testGenerateSelectAll(){
        String expectedQuery = "SELECT id, person_name, person_salary FROM Person;";
        DefaultQueryGenerator queryGenerator = new DefaultQueryGenerator(); //QueryGenerator queryGenerator = null;
        String selectAllQuery = queryGenerator.findAll(Person.class);
        assertEquals(expectedQuery, selectAllQuery); //selectAllQuery - это actualQuery
    }

    @DisplayName("test generate query find by id")
    @Test
    public void testGenerateQueryFindById(){
        Long id = 5L;
        String expectedQuery = "SELECT id, person_name, person_salary FROM Person WHERE id = 5;";
        DefaultQueryGenerator queryGenerator = new DefaultQueryGenerator();
        String selectQueryById = queryGenerator.findById(Person.class, id);
        assertEquals(expectedQuery, selectQueryById
        );
    }

    @DisplayName("test delete query by id")
    @Test
    public void testDeleteQueryById(){
        Long id = 5L;
        String expectedQuery = "DELETE FROM Person WHERE id = 5;";
        DefaultQueryGenerator queryGenerator = new DefaultQueryGenerator();
        String selectQuery = queryGenerator.deleteById(Person.class, id);
        assertEquals(expectedQuery, selectQuery);

    }

    @DisplayName("test insert query by id")
    @Test
    public void testGenerateInsertQuery() throws IllegalAccessException {
        Long id = 6L;
        String name = "Den";
        double salary = 5000;

        Person person = new Person(id, name, salary);

        String expectedQuery = "INSERT INTO Person (id, person_name, person_salary) VALUES (6, 'Den', 5000.0);";
        DefaultQueryGenerator queryGenerator = new DefaultQueryGenerator();
        String selectByID = queryGenerator.insert(person);
        assertEquals(expectedQuery, selectByID);
    }

    @DisplayName("test update query by id")
    @Test
    public void testUpdateQueryById() throws IllegalAccessException {
        Long id = 5L;
        String name = "Anton";
        double salary = 3000.0;

        Person person = new Person(id, name, salary);

        String expectedQuery = "UPDATE Person SET person_name = 'Anton', person_salary = 3000.0 WHERE id = 5;";
        DefaultQueryGenerator queryGenerator = new DefaultQueryGenerator();
        String selectByID = queryGenerator.update(person);
        assertEquals(expectedQuery, selectByID);
    }
}