package org.teamtaskmanager.api;

import org.teamtaskmanager.domain.AppUser;
import org.teamtaskmanager.repository.UserRepository;
import org.teamtaskmanager.security.CurrentUser;

public abstract class ApiBase {
    private final UserRepository userRepository;

    protected ApiBase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    protected AppUser currentUserEntity() {
        var principal = CurrentUser.require();
        return userRepository.findById(principal.getId()).orElseThrow();
    }
}

