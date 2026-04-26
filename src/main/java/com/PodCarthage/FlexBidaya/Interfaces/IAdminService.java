package com.PodCarthage.FlexBidaya.Interfaces;

import com.PodCarthage.FlexBidaya.Entity.Admin;
import java.util.List;

public interface IAdminService {
    Admin saveAdmin(Admin admin);
    List<Admin> getAllAdmins();
    Admin getAdminById(Long id);
    void deleteAdmin(Long id);
}