package org.teamtaskmanager.web;

import org.teamtaskmanager.domain.AppUser;
import org.teamtaskmanager.repository.UserRepository;
import org.teamtaskmanager.security.CurrentUser;
import org.springframework.web.bind.annotation.ModelAttribute;

public abstract class ViewControllerBase {
    private final UserRepository userRepository;

    protected ViewControllerBase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    protected AppUser currentUserEntity() {
        var principal = CurrentUser.require();
        return userRepository.findById(principal.getId()).orElseThrow();
    }

    @ModelAttribute("currentUserName")
    public String currentUserName() {
        try {
            return CurrentUser.require().getName();
        } catch (Exception ignored) {
            return null;
        }
    }

    @ModelAttribute("currentUserRole")
    public String currentUserRole() {
        try {
            return CurrentUser.require().getAuthorities().stream().findFirst().map(a -> a.getAuthority()).orElse(null);
        } catch (Exception ignored) {
            return null;
        }
    }

    @ModelAttribute("currentUserId")
    public Long currentUserId() {
        try {
            return CurrentUser.require().getId();
        } catch (Exception ignored) {
            return null;
        }
    }
}
