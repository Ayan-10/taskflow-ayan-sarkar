package com.taskflow.dto.request.project;

import com.fasterxml.jackson.annotation.JsonSetter;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UpdateProjectRequest {

    @Pattern(regexp = ".*\\S.*", message = "must not be blank")
    @Size(max = 160, message = "must be at most 160 characters")
    private String name;

    @Size(max = 5000, message = "must be at most 5000 characters")
    private String description;

    private boolean nameSet;
    private boolean descriptionSet;

    public String getName() {
        return name;
    }

    @JsonSetter("name")
    public void setName(String name) {
        this.name = name;
        this.nameSet = true;
    }

    public String getDescription() {
        return description;
    }

    @JsonSetter("description")
    public void setDescription(String description) {
        this.description = description;
        this.descriptionSet = true;
    }

    public boolean hasAnyField() {
        return nameSet || descriptionSet;
    }

    public boolean isNameSet() {
        return nameSet;
    }

    public boolean isDescriptionSet() {
        return descriptionSet;
    }
}
