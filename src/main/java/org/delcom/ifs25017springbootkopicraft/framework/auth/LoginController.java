package org.delcom.ifs25017springbootkopicraft.framework.auth;

import jakarta.servlet.http.HttpServletRequest;
import org.delcom.ifs25017springbootkopicraft.usecase.AuthUseCase;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {
    private final AuthUseCase auth;

    public LoginController(AuthUseCase auth) {
        this.auth = auth;
    }

    @PostMapping("/auth/login")
    public String login(@RequestParam(name = "username", defaultValue = "") String username,
                        @RequestParam(name = "password", defaultValue = "") String password,
                        HttpServletRequest request) {
        try {
            var user = auth.login(username, password);
            request.getSession(true).setAttribute(AuthSession.HTTP_USER_KEY, user.getId());
            return "redirect:/roastery";
        } catch (RuntimeException e) {
            return "redirect:/login?error";
        }
    }
}
