package com.PodCarthage.FlexBidaya.Entity;

import jakarta.persistence.Entity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Organisateur extends User {

    private String organisation;

    public Organisateur(String username, String email, String password) {
        super(username, email, password);
    }
}