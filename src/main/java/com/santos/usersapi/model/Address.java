package com.santos.usersapi.model;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Address {

    private Integer id;
    private String name;
    private String street;
    private String countryCode;

}
