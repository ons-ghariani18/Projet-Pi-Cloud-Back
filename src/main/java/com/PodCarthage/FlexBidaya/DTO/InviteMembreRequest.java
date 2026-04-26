package com.PodCarthage.FlexBidaya.DTO;

import com.PodCarthage.FlexBidaya.Entity.StartupMembre;
import com.PodCarthage.FlexBidaya.Entity.RoleStartup;
import com.PodCarthage.FlexBidaya.Entity.StatutMembre;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;


@Data

public class InviteMembreRequest {

    @NotBlank
    private String nomPrenom;

    @Email
    @NotBlank
    private String email;

    @NotNull
    private RoleStartup role;

    @NotNull
    private StatutMembre statutMembre;
}
