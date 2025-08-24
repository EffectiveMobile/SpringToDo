package com.emobile.springtodo.swagger;

import com.emobile.springtodo.dto.request.ToDoRequestDto;
import com.emobile.springtodo.dto.response.DeleteResponseDto;
import com.emobile.springtodo.dto.response.ToDoResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.UUID;

@Tag(name = "ToDo API", description = "API для управления списком дел")
public interface IToDoController {

    @Operation(
            summary = "Create a new task",
            description = "Saves a new ToDo task",
            responses = {
                    @ApiResponse(
                            description = "Task successfully created",
                            responseCode = "200",
                            content = @Content(
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                        "id":"0029d35b-c371-4461-b127-43725835c92e",
                                                        "description":"Wash the dishes",
                                                        "expirationDate":"2025-11-25T12:59:10",
                                                        "done":false
                                                    }"""
                                    )
                            )
                    ),
                    @ApiResponse(
                            description = "Invalid request data",
                            responseCode = "400",
                            content = @Content(
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                        "timestamp":"2025-08-21T12:00:00Z",
                                                        "status":400,
                                                        "error":"Bad Request",
                                                        "message": "
                                                                    description: Description can not be blank,
                                                                    description: Description must contain from 1 to 255 characters,
                                                                    expirationDate: Expiration date must be in future
                                                                    "
                                                    }"""
                                    )
                            )
                    ),
                    @ApiResponse(
                            description = "Database error",
                            responseCode = "409",
                            content = @Content(
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                       "timestamp": "2025-08-21T15:06:28.723422",
                                                       "status": 500,
                                                       "error": "Internal Server Error",
                                                       "message": "Failed to save ToDo"
                                                     }"""
                                    )
                            )
                    ),

                    @ApiResponse(
                            description = "Internal server error",
                            responseCode = "500",
                            content = @Content(
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                        "timestamp":"2025-08-21T12:00:00Z",
                                                        "status":500,
                                                        "error":"Unexpected server error",
                                                    }"""
                                    )
                            )
                    )
            }
    )
    ToDoResponseDto save(@RequestBody @Validated ToDoRequestDto requestDto);

    @Operation(
            summary = "Get a task by ID",
            description = "Fetches a ToDo task by its unique ID",
            responses = {
                    @ApiResponse(
                            description = "Task found",
                            responseCode = "200",
                            content = @Content(
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                        "id":"0029d35b-c371-4461-b127-43725835c92e",
                                                        "description":"Wash the dishes",
                                                        "expirationDate":"2025-11-25T12:59:10",
                                                        "done":false
                                                    }"""
                                    )
                            )
                    ),
                    @ApiResponse(
                            description = "Invalid UUID format",
                            responseCode = "400",
                            content = @Content(
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                        "timestamp":"2025-08-21T12:00:00Z",
                                                        "status":400,
                                                        "error":"Bad Request",
                                                        "message":"Invalid UUID format for id"
                                                    }"""
                                    )
                            )
                    ),
                    @ApiResponse(
                            description = "Task not found",
                            responseCode = "404",
                            content = @Content(
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                        "timestamp":"2025-08-21T12:00:00Z",
                                                        "status":404,
                                                        "error":"Not Found",
                                                        "message":"ToDo with id '0029d35b-c371-4461-b127-43725835c92e' not found"
                                                    }"""
                                    )
                            )
                    ),
                    @ApiResponse(
                            description = "Database unavailable",
                            responseCode = "500",
                            content = @Content(
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                        "timestamp":"2025-08-21T15:06:28.723422",
                                                        "status":500,
                                                        "error":"Internal Server Error",
                                                        "message":"Failed to access database while fetching ToDo by id 0029d35b-c371-4461-b127-43725835c92e"
                                                    }"""
                                    )
                            )
                    ),
                    @ApiResponse(
                            description = "Unexpected server error",
                            responseCode = "500",
                            content = @Content(
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                        "timestamp":"2025-08-21T12:00:00Z",
                                                        "status":500,
                                                        "error":"Unexpected server error"
                                                    }"""
                                    )
                            )
                    )
            }
    )
    ToDoResponseDto findById(@PathVariable UUID id);

    @Operation(
            summary = "Update a task by ID",
            description = "Updates an existing ToDo task by its unique ID",
            responses = {
                    @ApiResponse(
                            description = "Task successfully updated",
                            responseCode = "200",
                            content = @Content(
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                        "id":"0029d35b-c371-4461-b127-43725835c92e",
                                                        "description":"Wash the dishes",
                                                        "expirationDate":"2025-11-25T12:59:10",
                                                        "done":true
                                                    }"""
                                    )
                            )
                    ),
                    @ApiResponse(
                            description = "Invalid request data or UUID format",
                            responseCode = "400",
                            content = @Content(
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                        "timestamp":"2025-08-21T12:00:00Z",
                                                        "status":400,
                                                        "error":"Bad Request",
                                                        "message": "
                                                            description: Description can not be blank,
                                                            description: Description must contain from 1 to 255 characters,
                                                            expirationDate: Expiration date must be in future,
                                                            id: Invalid UUID format
                                                        "
                                                    }"""
                                    )
                            )
                    ),
                    @ApiResponse(
                            description = "Task not found",
                            responseCode = "404",
                            content = @Content(
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                        "timestamp":"2025-08-21T12:00:00Z",
                                                        "status":404,
                                                        "error":"Not Found",
                                                        "message":"ToDo with id '0029d35b-c371-4461-b127-43725835c92e' not found"
                                                    }"""
                                    )
                            )
                    ),
                    @ApiResponse(
                            description = "Database unavailable",
                            responseCode = "500",
                            content = @Content(
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                        "timestamp":"2025-08-21T15:06:28.723422",
                                                        "status":500,
                                                        "error":"Internal Server Error",
                                                        "message":"Failed to access database while updating ToDo with id 0029d35b-c371-4461-b127-43725835c92e"
                                                    }"""
                                    )
                            )
                    ),
                    @ApiResponse(
                            description = "Unexpected server error",
                            responseCode = "500",
                            content = @Content(
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                        "timestamp":"2025-08-21T12:00:00Z",
                                                        "status":500,
                                                        "error":"Unexpected server error"
                                                    }"""
                                    )
                            )
                    )
            }
    )
    ToDoResponseDto update(@RequestBody @Validated ToDoRequestDto requestDto, @PathVariable UUID id);

    @Operation(
            summary = "Delete a task by ID",
            description = "Deletes an existing ToDo task by its unique ID",
            responses = {
                    @ApiResponse(
                            description = "Task successfully deleted",
                            responseCode = "200",
                            content = @Content(
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                        "message": "ToDo has been deleted successfully",
                                                        "id": "0029d35b-c371-4461-b127-43725835c92e"
                                                    }
                                                    """
                                    )
                            )
                    ),
                    @ApiResponse(
                            description = "Invalid UUID format",
                            responseCode = "400",
                            content = @Content(
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                        "timestamp":"2025-08-21T12:00:00Z",
                                                        "status":400,
                                                        "error":"Bad Request",
                                                        "message":"Invalid UUID format for id 'abc-123'"
                                                    }"""
                                    )
                            )
                    ),
                    @ApiResponse(
                            description = "Task not found",
                            responseCode = "404",
                            content = @Content(
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                        "timestamp":"2025-08-21T12:00:00Z",
                                                        "status":404,
                                                        "error":"Not Found",
                                                        "message":"ToDo with id '0029d35b-c371-4461-b127-43725835c92e' not found"
                                                    }"""
                                    )
                            )
                    ),
                    @ApiResponse(
                            description = "Database unavailable",
                            responseCode = "500",
                            content = @Content(
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                        "timestamp":"2025-08-21T15:06:28.723422",
                                                        "status":500,
                                                        "error":"Internal Server Error",
                                                        "message":"Failed to access database while deleting ToDo with id 0029d35b-c371-4461-b127-43725835c92e"
                                                    }"""
                                    )
                            )
                    ),
                    @ApiResponse(
                            description = "Unexpected server error",
                            responseCode = "500",
                            content = @Content(
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                        "timestamp":"2025-08-21T12:00:00Z",
                                                        "status":500,
                                                        "error":"Unexpected server error"
                                                    }"""
                                    )
                            )
                    )
            }
    )
    DeleteResponseDto delete(@PathVariable UUID id);

    @Operation(
            summary = "Get a paginated list of tasks",
            description = "Returns a paginated list of ToDo tasks",
            responses = {
                    @ApiResponse(
                            description = "List of tasks successfully retrieved",
                            responseCode = "200",
                            content = @Content(
                                    examples = @ExampleObject(
                                            value = """
                                                    [
                                                        {
                                                            "id":"0029d35b-c371-4461-b127-43725835c92e",
                                                            "description":"Wash the dishes",
                                                            "expirationDate":"2025-11-25T12:59:10",
                                                            "done":false
                                                        },
                                                        {
                                                            "id":"a123d35b-c371-4461-b127-43725835c92f",
                                                            "description":"Buy groceries",
                                                            "expirationDate":"2025-09-10T18:00:00",
                                                            "done":true
                                                        }
                                                    ]"""
                                    )
                            )
                    ),
                    @ApiResponse(
                            description = "No tasks found",
                            responseCode = "200",
                            content = @Content(
                                    examples = @ExampleObject(
                                            value = "[]"
                                    )
                            )
                    ),
                    @ApiResponse(
                            description = "Invalid request parameters",
                            responseCode = "400",
                            content = @Content(
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                        "timestamp":"2025-08-21T12:00:00Z",
                                                        "status":400,
                                                        "error":"Bad Request",
                                                        "message":"Invalid pagination parameters: limit must be positive and offset must be non-negative"
                                                    }"""
                                    )
                            )
                    ),
                    @ApiResponse(
                            description = "Database unavailable",
                            responseCode = "500",
                            content = @Content(
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                        "timestamp":"2025-08-21T15:06:28.723422",
                                                        "status":500,
                                                        "error":"Internal Server Error",
                                                        "message":"Failed to access database while fetching ToDo list"
                                                    }"""
                                    )
                            )
                    ),
                    @ApiResponse(
                            description = "Unexpected server error",
                            responseCode = "500",
                            content = @Content(
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                        "timestamp":"2025-08-21T12:00:00Z",
                                                        "status":"500",
                                                        "error":"Unexpected server error"
                                                    }"""
                                    )
                            )
                    )
            }
    )
    List<ToDoResponseDto> findAll(@RequestParam @Positive int limit, @RequestParam @PositiveOrZero int offset);

}