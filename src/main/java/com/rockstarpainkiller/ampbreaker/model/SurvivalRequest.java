package com.rockstarpainkiller.ampbreaker.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.util.List;

@Data
public class SurvivalRequest {
    @NotBlank
    @Size(max = 500)
    private String scenario;

    @Size(max = 200)
    private String location;

    @NotNull
    @Size(max = 25)
    private List<@NotBlank @Size(max = 100) String> inventory;
}
