package com.PodCarthage.FlexBidaya.Entity;

import jakarta.persistence.Entity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Entrepreneur extends User {

    private String startupDescription;

    public Entrepreneur(String username, String email, String password, String startupDescription) {
        super(username, email, password);
        this.startupDescription = startupDescription;
    }
}