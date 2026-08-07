package com.smartcommunity.platform.dto;

import com.smartcommunity.platform.model.Category;
import com.smartcommunity.platform.model.Priority;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class RequestUpdateDto {
    @Size(max = 200)
    private String title;

    @Size(max = 2000)
    private String description;

    private Category category;

    private String city;

    private String address;

    private Priority priority;

    private List<String> images;
}
