package com.emobile.springtodo.swagger;

import com.emobile.springtodo.model.Todo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RequestMapping("/api")
@Tag(name = "Todo controller", description = "This controller is for accessing the Todo functions")
public interface ITodoController {


    @Operation(summary = "Adds todo with status pending by default assuming the admin is creating todo for the performer",parameters ={
                @Parameter(name = "ToDo",description = "saves the info of Todo")},
    responses = { @ApiResponse(responseCode = "200", description = "If filling all the blank with optional comment is successful"),
    @ApiResponse(responseCode = "400", description = "throws TodoException if description,title,priority are empty"),
    @ApiResponse(responseCode = "400",description = "throws TodoException assuming the admin is not allowed to set the status of todo to 'COMPLETED' or 'IN_PROGRESS' which only should be done by the performer when he/she updates todo")})
    @PostMapping("/add_todo")
    void addToDo(@RequestBody Todo toDo);


    @Operation(summary = "Updates the status of todo assuming the performer is informing the admin about his/her status",parameters = {
            @Parameter(name = "todo",description = "it saves the updated status of todo"),
            @Parameter(name = "id",description = "searches for the id of todo that requires update")},
    responses = {@ApiResponse(responseCode = "200",description = "if status is update to different status like COMPLETED or IN_PROGRESS and also the metric gets incremented if COMPLETED status is used")})
    @ApiResponse(responseCode = "404",description = "throws TodoException if the searched id does not exists")
    @ApiResponse(responseCode = "404",description = "throws TodoException if the status is updated like the previous one")
    @PutMapping("/update_todo_by_id/{id}")
    void updateToDoById(@RequestBody Todo todo, @PathVariable Long id);

    @Operation(summary = "Views the list of saved todos",
            responses = {@ApiResponse(responseCode = "200",content = @Content(mediaType = "application/json", schema = @Schema(implementation = Todo.class)), description = "returns list of todos")})
    @ApiResponse(responseCode = "404",description = "throws TodoException if no saved todo exits")
    @GetMapping("/view_todo_list")
    List<Todo> findAllToDo();


    @Operation(summary = "Views filtered list of todos",parameters = {
            @Parameter(name = "todo",description = "used to work as filter by wither by it's status or priority"),
            @Parameter(name = "size",description = "size limits results to be viewed in each page and it is set by default to 10"),
            @Parameter(name = "page",description = "pages displays the amount of results that was set by the parameter size else it displays the whole results that was filtered by the parameter todo and here it is set by default to 0")
    },responses = {@ApiResponse(responseCode = "200",content = @Content(mediaType = "application/json", schema = @Schema(implementation = Todo.class))),
            @ApiResponse(responseCode = "500",description = "This response code is displayed if todo doesn't exits"),
    })
    @GetMapping("/view_todo_list_filterBy")
    ResponseEntity<Page<Todo>> getToDo(Todo toDo, @RequestParam(value = "size", defaultValue = "10") int size, @RequestParam(value = "page", defaultValue = "0") int page);


    @Operation(summary = "Deletes todo by it's id",parameters = @Parameter(name = "id",description = "searches for id in todo and deletes it and also the metric gets decrement if todo with status 'COMPLETED' is deleted"),
    responses = {@ApiResponse(responseCode = "200",description = "returns 200 if id was existed and it got deleted"),
    @ApiResponse(responseCode = "404",description = "throws TodoException if id is already deleted or does not exist")})
    @DeleteMapping("/delete_by_id/{id}")
    void deleteToDoById(@PathVariable Long id);

    @Operation(summary = "Deletes all todos",responses = @ApiResponse(responseCode = "200",description = "returns 200 if deleteAll operation was done successfully"))
    @DeleteMapping("/delete_all")
    void deleteAllToDo();
}
