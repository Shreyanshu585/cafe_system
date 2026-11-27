package com.shree.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
public class UserDTO {
    private Long id;
    private String name;
    private String email;
    private String password;


}
