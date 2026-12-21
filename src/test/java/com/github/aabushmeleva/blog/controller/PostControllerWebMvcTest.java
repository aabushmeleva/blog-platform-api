package com.github.aabushmeleva.blog.controller;

import com.github.aabushmeleva.blog.dto.CommentCreateRequest;
import com.github.aabushmeleva.blog.dto.CommentResponse;
import com.github.aabushmeleva.blog.dto.PostResponse;
import com.github.aabushmeleva.blog.exception.PostNotFoundException;
import com.github.aabushmeleva.blog.service.CommentService;
import com.github.aabushmeleva.blog.service.PostService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class PostControllerWebMvcTest extends AbstractWebMvcTest {

    @Test
    void shouldReturnPostById() throws Exception {
        when(postService.findById(POST_ID)).thenReturn(
                new PostResponse(POST_ID, "Title", "Full text", List.of("java", "spring"), 3L, 2L));

        mockMvc.perform(get("/api/posts/{id}", POST_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(POST_ID))
                .andExpect(jsonPath("$.title").value("Title"))
                .andExpect(jsonPath("$.text").value("Full text"))
                .andExpect(jsonPath("$.tags[0]").value("java"))
                .andExpect(jsonPath("$.tags[1]").value("spring"))
                .andExpect(jsonPath("$.likesCount").value(3))
                .andExpect(jsonPath("$.commentsCount").value(2));
    }

    @Test
    void shouldReturn404WhenPostNotFound() throws Exception {
        when(postService.findById(POST_NOT_FOUND_ID)).thenThrow(new PostNotFoundException(POST_NOT_FOUND_ID));

        mockMvc.perform(get("/api/posts/{id}", POST_NOT_FOUND_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Post not found: " + POST_NOT_FOUND_ID));
    }

    @Test
    void shouldReturn400WithErrorsWhenPostTitleIsBlank() throws Exception {
        mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "", "text": "Text", "tags": []}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Request validation failed"))
                .andExpect(jsonPath("$.errors.title").exists());
    }

    // Test data and helper methods

    private static final long POST_ID = 1L;
    private static final long POST_NOT_FOUND_ID = 30L;

}
