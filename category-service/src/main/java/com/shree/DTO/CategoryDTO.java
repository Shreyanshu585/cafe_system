package com.shree.DTO;


import jdk.jshell.Snippet;
import lombok.*;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CategoryDTO {

    private Long id;

    private String name;

    private String description;

    private String imageURL;

    private boolean active = true;


}
