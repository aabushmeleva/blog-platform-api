package com.github.aabushmeleva.blog.controller;

import com.github.aabushmeleva.blog.dto.CommentCreateRequest;
import com.github.aabushmeleva.blog.dto.CommentResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class CommentControllerWebMvcTest extends AbstractWebMvcTest {

    @Test
    void shouldReturn201WhenCommentCreated() throws Exception {
        when(commentService.create(eq(1L), any(CommentCreateRequest.class)))
                .thenReturn(new CommentResponse(4L, "Some post", 1L));

        mockMvc.perform(post("/api/posts/1/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"text": "Some post", "postId": 1}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.postId").value(1));
    }

    @Test
    void shouldReturn400WhenCommentPostIdDoesNotMatchPath() throws Exception {
        mockMvc.perform(post("/api/posts/{postId}/comments", POST_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"text": "Some post", "postId": 2}
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Path postId 1 does not match body postId 2"));
    }

    @Test
    void shouldReturn400WithEmptyBodyWhenPostIdIsNotNumber() throws Exception {
        mockMvc.perform(get("/api/posts/not_number_id/comments"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(""));
    }

    // Test data and helper methods

    private static final long POST_ID = 1L;
}
