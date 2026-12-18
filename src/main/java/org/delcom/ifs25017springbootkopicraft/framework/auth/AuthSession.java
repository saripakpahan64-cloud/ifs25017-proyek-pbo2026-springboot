package org.delcom.ifs25017springbootkopicraft.framework.auth;

import org.delcom.ifs25017springbootkopicraft.domain.entity.User;
import org.delcom.ifs25017springbootkopicraft.usecase.UserUseCase;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.server.VaadinSession;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Sesi login berbasis VaadinSession (cookie KOPICRAFTSESSION); bertahan setelah refresh. */
@Component
public class AuthSession {
    public static final String USER_ID_KEY = "kopicraft.userId";
    public static final String LOGGED_OUT_KEY = "kopicraft.loggedOut";

    private final UserUseCase users;

    public AuthSession(UserUseCase users) {
        this.users = users;
    }

    public void login(User user) {
        VaadinSession s = VaadinSession.getCurrent();
        s.setAttribute(USER_ID_KEY, user.getId());
        s.setAttribute(LOGGED_OUT_KEY, null);
    }

    public void logout() {
        VaadinSession s = VaadinSession.getCurrent();
        s.setAttribute(USER_ID_KEY, null);
        s.setAttribute(LOGGED_OUT_KEY, Boolean.TRUE);
    }

    /** Pengguna aktif dibaca ulang dari database agar profil selalu segar. */
    public Optional<User> current() {
        VaadinSession s = VaadinSession.getCurrent();
        if (s == null) {
            return Optional.empty();
        }
        Object id = s.getAttribute(USER_ID_KEY);
        if (!(id instanceof Integer userId)) {
            return Optional.empty();
        }
        try {
            return Optional.of(users.get(userId));
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    public User require() {
        return current().orElseThrow(() -> new IllegalStateException("Belum login"));
    }

    public boolean isAdmin() {
        return current().map(User::isAdmin).orElse(false);
    }

    /** Guard rute: tanpa login -> /login; rute admin oleh USER -> /. Mengembalikan true bila boleh lanjut. */
    public boolean guard(BeforeEnterEvent event, boolean adminOnly) {
        Optional<User> user = current();
        if (user.isEmpty()) {
            event.forwardTo("login");
            return false;
        }
        if (adminOnly && !user.get().isAdmin()) {
            event.forwardTo("roastery");
            return false;
        }
        return true;
    }
}
