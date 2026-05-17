package com.automation.api.clients;

import com.automation.api.models.Post;
import io.restassured.response.Response;

import java.util.List;

/**
 * Domain client for the /posts resource.
 * Extends RestAssuredClient – inherits all HTTP helpers.
 */
public class PostApiClient extends RestAssuredClient {

    private static final String POSTS = "/posts";

    public PostApiClient() { super(); }

    public Response getAllPosts()           { return get(POSTS); }
    public Response getPostById(int id)    { return get(POSTS + "/" + id); }
    public Response createPost(Post post)  { return post(POSTS, post); }
    public Response updatePost(int id, Post p) { return put(POSTS + "/" + id, p); }
    public Response deletePost(int id)    { return delete(POSTS + "/" + id); }

    /** Convenience – deserialise list directly */
    public List<Post> fetchAllPosts() {
        return getAllPosts()
                .then().statusCode(200)
                .extract().jsonPath().getList(".", Post.class);
    }

    /** Convenience – deserialise single post */
    public Post fetchPostById(int id) {
        return getPostById(id)
                .then().statusCode(200)
                .extract().as(Post.class);
    }
}
