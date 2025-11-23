package com.emobile.springtodo.json;


import lombok.SneakyThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.Resource;

@SpringBootTest
public class TodoJsonTests {


    @Value("classpath:actualCreateToDo.json")
    Resource actualCreateToDoJsonFromResourceFile;

    @Value("classpath:expectedCreateTodo.json")
    Resource expectedCreateTodoJsonFromResourceFile;

    @Value("classpath:actualUpdateTodoById.json")
    Resource actualUpdateTodoByIdJsonFromResourceFile;

    @Value("classpath:expectedUpdateTodoById.json")
    Resource expectedUpdateTodoByIdJsonFromResourceFile;


    @Value("classpath:expected_view_todo_list.json")
    Resource expected_view_todo_list_from_resource_file;

    @Value("classpath:actual_view_todo_list.json")
    Resource actual_view_todo_list_from_resource_file;



    @SneakyThrows
    @Test
    @DisplayName("Json comparison for create todo test")
    public void createTodoJsonTest() {
            String actualCreateToDoJson = readFromResourceFile(actualCreateToDoJsonFromResourceFile);
            String expectedCreateTodoJson = readFromResourceFile(expectedCreateTodoJsonFromResourceFile);
            JSONAssert.assertEquals(expectedCreateTodoJson, actualCreateToDoJson, JSONCompareMode.LENIENT);
    }

    @SneakyThrows
    @Test
    @DisplayName("Json comparison for update status todo by id test")
    public void updateStatusTodoByIdJsonTest() {
        String actualUpdateTodoByIdJson = readFromResourceFile(actualUpdateTodoByIdJsonFromResourceFile);
        String expectedUpdateTodoByIdJson = readFromResourceFile(expectedUpdateTodoByIdJsonFromResourceFile);
        JSONAssert.assertEquals(expectedUpdateTodoByIdJson, actualUpdateTodoByIdJson , JSONCompareMode.LENIENT);
    }

    @SneakyThrows
    @Test
    @DisplayName("Json comparison for view todo list test")
    public void view_todo_listJsonTest() {
        String actual_view_todo_list_json = readFromResourceFile(actual_view_todo_list_from_resource_file);
        String expected_view_todo_list_json = readFromResourceFile(expected_view_todo_list_from_resource_file);
        JSONAssert.assertEquals(expected_view_todo_list_json, actual_view_todo_list_json , JSONCompareMode.LENIENT);
    }




    @SneakyThrows
    private String readFromResourceFile(Resource resource)
    {
        try(var inputStream = resource.getInputStream()) {
            return new String(inputStream.readAllBytes());
        }
    }

}
