package com.github.aabushmeleva.blog.controller;

import com.github.aabushmeleva.blog.service.CommentService;
import com.github.aabushmeleva.blog.service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest({PostController.class, CommentController.class})
abstract class AbstractWebMvcTest {

    @Autowired
    protected MockMvc mockMvc;

    @MockitoBean
    protected PostService postService;

    @MockitoBean
    protected CommentService commentService;
}
