package com.PodCarthage.FlexBidaya.Playload;

import java.util.Collections;
import java.util.List;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SignupRequest {

    private String username;
    private String email;
    private String password;
    private String tel;
    private List<String> roles;


    private String startupDescription; // Entrepreneur
    private String domaine;            // Expert
    private String organisation;      // Organisateur

    public String getTel() { return tel; }
    public void setTel(String tel) { this.tel = tel; }


}