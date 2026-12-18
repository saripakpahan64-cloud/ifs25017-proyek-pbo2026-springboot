package org.delcom.ifs25017springbootkopicraft.framework.auth;

import org.delcom.ifs25017springbootkopicraft.domain.entity.User;
import org.delcom.ifs25017springbootkopicraft.usecase.UserUseCase;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.server.VaadinService;
import com.vaadin.flow.server.WrappedSession;
import com.vaadin.flow.server.VaadinSession;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Sesi login berbasis VaadinSession (cookie KOPICRAFTSESSION); bertahan setelah refresh. */
@Component
public class AuthSession {
    public static final String USER_ID_KEY = "kopicraft.userId";
    public static final String LOGGED_OUT_KEY = "kopicraft.loggedOut";
    public static final String HTTP_USER_KEY = "kopicraft.httpUserId";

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
        if (s != null) {
            s.setAttribute(USER_ID_KEY, null);
            s.setAttribute(LOGGED_OUT_KEY, Boolean.TRUE);
        }
        WrappedSession httpSession = currentHttpSession();
        if (httpSession != null) {
            httpSession.setAttribute(HTTP_USER_KEY, null);
        }
    }

    /** Pengguna aktif dibaca ulang dari database agar profil selalu segar. */
    public Optional<User> current() {
        VaadinSession s = VaadinSession.getCurrent();
        Object id = s == null ? null : s.getAttribute(USER_ID_KEY);
        Integer userId;
        if (id instanceof Integer vaadinUserId) {
            userId = vaadinUserId;
        } else {
            WrappedSession httpSession = currentHttpSession();
            id = httpSession == null ? null : httpSession.getAttribute(HTTP_USER_KEY);
            if (!(id instanceof Integer httpUserId)) {
                return Optional.empty();
            }
            userId = httpUserId;
        }
        try {
            return Optional.of(users.get(userId));
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    private static WrappedSession currentHttpSession() {
        var request = VaadinService.getCurrentRequest();
        return request == null ? null : request.getWrappedSession(false);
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
