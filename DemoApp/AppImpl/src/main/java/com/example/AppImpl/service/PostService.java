package com.example.AppImpl.service;

import com.example.AppImpl.dto.PostDto;

public interface PostService {

    PostDto createPost(PostDto postDto);

    PostDto getPostById(Long id);
}
