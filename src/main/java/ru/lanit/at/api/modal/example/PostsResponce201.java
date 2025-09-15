package ru.lanit.at.api.modal.example;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PostsResponce201 {

    @NotNull
    @JsonProperty("title")
    String title;

    @JsonProperty("name")
    String name;

    @NotNull
    @JsonProperty("body")
    String body;

    @NotNull
    @JsonProperty("userId")
    Integer userId;

    @NotNull
    @JsonProperty("id")
    String id;

}
