package org.example.day12todobackend;

import com.google.gson.Gson;
import org.example.day12todobackend.entity.Todo;
import org.example.day12todobackend.repository.TodoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TodoControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private TodoRepository todoRepository;

    @BeforeEach
    void setup() {
        todoRepository.deleteAll();
    }

    @Test
    void should_response_empty_list_when_index_with_no_todo() throws Exception {
        MockHttpServletRequestBuilder request = get("/todos").contentType(MediaType.APPLICATION_JSON);
        mockMvc.perform(request).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

    }

    @Test
    void should_response_one_todo_when_index_with_one_todo() throws Exception {
        //given
        Todo todo = new Todo(null, "But Milk", false);
        todoRepository.save(todo);
        MockHttpServletRequestBuilder request = get("/todos").contentType(MediaType.APPLICATION_JSON);
        mockMvc.perform(request).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").exists()).andExpect(jsonPath("$[0].text").exists()).andExpect(jsonPath("$[0].done").exists());
    }


    @Test
    void should_response_new_todo_when_add_one_todo() throws Exception {
        //given
        Todo todo = new Todo(null, "But Milk", false);
        Gson gson = new Gson();
        MockHttpServletRequestBuilder request = post("/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(gson.toJson(todo).toString());
        mockMvc.perform(request).andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists()).andExpect(jsonPath("$.text").value(todo.getText())).andExpect(jsonPath("$.done").value(false));
    }

    @Test
    void should_response_status_422_when_post_empty_todo() throws Exception {
        //given
        Todo todo = new Todo(null, "", false);
        Gson gson = new Gson();
        MockHttpServletRequestBuilder request = post("/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(gson.toJson(todo).toString());
        mockMvc.perform(request).andExpect(status().isUnprocessableEntity());
    }

    @Test
    void should_response_status_422_when_post_todo_without_text_fields() throws Exception {
        //given
        String msg = """
                {
                    "done": false
                }
                """;
        MockHttpServletRequestBuilder request = post("/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(msg);
        mockMvc.perform(request).andExpect(status().isUnprocessableEntity());
    }

    @Test
    void should_response_one_todo_when_index_with_specific_id() throws Exception {
        //given
        Todo todo = new Todo("client-sent", "Buy bread", false);
        Gson gson = new Gson();
        MockHttpServletRequestBuilder request = post("/todos").contentType(MediaType.APPLICATION_JSON).content(gson.toJson(todo).toString());
        mockMvc.perform(request).andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(not("client-sent")));
    }

    @Test
    void should_response_updated_todo_when_update_with_specific_id() throws Exception {
        //given
        Todo todo = new Todo(null, "want snacks", false);
        Gson gson = new Gson();
        MockHttpServletRequestBuilder request = post("/todos").contentType(MediaType.APPLICATION_JSON).content(gson.toJson(todo).toString());
        String content = mockMvc.perform(request).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        Todo updatedTodo = gson.fromJson(content, Todo.class);
        updatedTodo.setDone(true);
        updatedTodo.setText("Buy snacks");
        MockHttpServletRequestBuilder updateRequest = put("/todos/" + updatedTodo.getId()).contentType(MediaType.APPLICATION_JSON).content(gson.toJson(updatedTodo).toString());
        mockMvc.perform(updateRequest).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(updatedTodo.getId()))
                .andExpect(jsonPath("$.text").value(updatedTodo.getText()))
                .andExpect(jsonPath("$.done").value(updatedTodo.getDone()));
    }

    @Test
    void should_response_updated_todo_when_update_with_duplicate_id() throws Exception {
        //given
        Todo todo = new Todo(null, "want snacks", false);
        Gson gson = new Gson();
        MockHttpServletRequestBuilder request = post("/todos").contentType(MediaType.APPLICATION_JSON).content(gson.toJson(todo).toString());
        String content = mockMvc.perform(request).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        Todo savedTodo = gson.fromJson(content, Todo.class);
        String readID = savedTodo.getId();
        savedTodo.setId("123456");
        savedTodo.setDone(true);
        MockHttpServletRequestBuilder updateRequest = put("/todos/" + readID).contentType(MediaType.APPLICATION_JSON).content(gson.toJson(savedTodo).toString());
        mockMvc.perform(updateRequest).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(readID))
                .andExpect(jsonPath("$.text").value(savedTodo.getText()))
                .andExpect(jsonPath("$.done").value(savedTodo.getDone()));
    }

    @Test
    void should_response_404_when_update_with_non_existent_id() throws Exception {
        //given
        Todo todo = new Todo(null, "want snacks", false);
        Gson gson = new Gson();
        MockHttpServletRequestBuilder updateRequest = put("/todos/" + "123456").contentType(MediaType.APPLICATION_JSON).content(gson.toJson(todo).toString());
        mockMvc.perform(updateRequest).andExpect(status().isNotFound());
    }

    @Test
    void should_response_unprocessable_status_when_update_with_empty_data() throws Exception {
        Todo todo = new Todo(null, "want snacks", false);
        Gson gson = new Gson();
        MockHttpServletRequestBuilder request = post("/todos").contentType(MediaType.APPLICATION_JSON).content(gson.toJson(todo).toString());
        String content = mockMvc.perform(request).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        Todo savedTodo = gson.fromJson(content, Todo.class);
        MockHttpServletRequestBuilder updateRequest = put("/todos/" + savedTodo.getId()).contentType(MediaType.APPLICATION_JSON).content("{}");
        mockMvc.perform(updateRequest).andExpect(status().isUnprocessableEntity());
    }

    @Test
    void should_response_204_when_delete_with_specific_id() throws Exception {
        //given
        Todo todo = new Todo(null, "want snacks", false);
        Gson gson = new Gson();
        MockHttpServletRequestBuilder request = post("/todos").contentType(MediaType.APPLICATION_JSON).content(gson.toJson(todo).toString());
        String content = mockMvc.perform(request).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        Todo savedTodo = gson.fromJson(content, Todo.class);
        MockHttpServletRequestBuilder deleteRequest = delete("/todos/" + savedTodo.getId());
        mockMvc.perform(deleteRequest).andExpect(status().isNoContent());
    }

    @Test
    void should_response_404_when_delete_with_non_existent_id() throws Exception {
        //given
        MockHttpServletRequestBuilder deleteRequest = delete("/todos/" + "123456");
        mockMvc.perform(deleteRequest).andExpect(status().isNotFound());
    }

    @Test
    void should_allow_cors() throws Exception {
        MockHttpServletRequestBuilder request = options("/todos")
                .header("Access-Control-Request-Method", "GET", "POST", "PUT", "DELETE", "OPTIONS")
                .header("Origin", "http://localhost:3000");
        mockMvc.perform(request).andExpect(status().isOk());
//                .andExpect(header().string("Access-Control-Allow-Origin", "*"))
//                .andExpect(header().string("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS"))
//                .andExpect(header().string("Access-Control-Allow-Headers", "Content-Type, Authorization"));
    }
}
