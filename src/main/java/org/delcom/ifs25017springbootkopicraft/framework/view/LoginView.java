package org.delcom.ifs25017springbootkopicraft.framework.view;

import org.delcom.ifs25017springbootkopicraft.framework.auth.AuthSession;
import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

@Route("login")
@PageTitle("Masuk | KopiCraft")
public class LoginView extends VerticalLayout implements BeforeEnterObserver {
    private final AuthSession session;
    private final Html errorMessage = new Html("<p role=\"alert\">Username atau password salah</p>");

    public LoginView(AuthSession session) {
        this.session = session;
        addClassName("kc-auth-page");
        getElement().setAttribute("role", "main");
        setSizeFull();
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        Html form = new Html("""
                <form class="kc-auth-card" method="post" action="auth/login"
                      style="display:flex;flex-direction:column;gap:var(--lumo-space-m);padding:var(--lumo-space-l);width:min(380px,90vw)">
                  <label for="login-username">Username</label>
                  <input id="login-username" name="username" type="text" autocomplete="username" required>
                  <label for="login-password">Password</label>
                  <input id="login-password" name="password" type="password" autocomplete="current-password" required>
                  <button id="login-submit" type="submit">Masuk</button>
                </form>
                """);
        errorMessage.setVisible(false);
        add(new H1("KopiCraft"), errorMessage, form,
                new RouterLink("Belum punya akun? Daftar", RegisterView.class));
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (session.current().isPresent()) {
            event.forwardTo("roastery");
        }
        errorMessage.setVisible(event.getLocation().getQueryParameters().getParameters().containsKey("error"));
    }
}