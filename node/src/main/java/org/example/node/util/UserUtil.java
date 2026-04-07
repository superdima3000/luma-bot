package org.example.node.util;

import lombok.RequiredArgsConstructor;
import org.example.commonjpa.entity.enums.Role;
import org.example.commonjpa.repository.AppUserRepository;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserUtil {

    private final AppUserRepository appUserRepository;

    public boolean isAdmin(Long userId) {
        var persistedAppUser = appUserRepository.findByUserId(userId);
        var role = persistedAppUser.getRole();

        return role.equals(org.example.commonjpa.entity.enums.Role.ADMIN);
    }
}
