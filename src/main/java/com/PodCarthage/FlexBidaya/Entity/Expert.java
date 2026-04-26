package com.PodCarthage.FlexBidaya.Entity;

import jakarta.persistence.Entity;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Expert extends User {

    private String domaine;

    public Expert(String username, String email, String password) {
        super(username, email, password);
    }
}