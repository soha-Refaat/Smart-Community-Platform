package com.smartcommunity.platform.dto;

import com.smartcommunity.platform.model.Category;
import com.smartcommunity.platform.model.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class RequestCreateDto {
    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;

    @NotBlank(message = "Description is required")
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    @NotNull(message = "Category is required")
    private Category category;

    @NotBlank(message = "City is required")
    private String city;

    private String address;

    private Priority priority = Priority.MEDIUM;

    private List<String> image = new ArrayList<>();
}
