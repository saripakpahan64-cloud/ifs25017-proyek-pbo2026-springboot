package org.delcom.ifs25017springbootkopicraft.framework.view;

import org.delcom.ifs25017springbootkopicraft.framework.auth.AuthSession;
import org.delcom.ifs25017springbootkopicraft.usecase.AuthUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

@Route("login")
@PageTitle("Masuk | KopiCraft")
public class LoginView extends VerticalLayout implements BeforeEnterObserver {
    private final AuthSession session;

    public LoginView(AuthUseCase auth, AuthSession session) {
        this.session = session;
        addClassName("kc-auth-page");
        setSizeFull();
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        TextField username = ViewKit.field("Username");
        username.setId("login-username");
        PasswordField password = new PasswordField("Password");
        password.setId("login-password");
        password.setWidthFull();
        // Nilai disinkronkan setiap ketikan + atribut name standar, agar form
        // juga terbaca benar oleh pengisi form otomatis (bot uji) tanpa menunggu blur.
        username.setValueChangeMode(ValueChangeMode.EAGER);
        password.setValueChangeMode(ValueChangeMode.EAGER);
        username.getElement().setProperty("name", "username");
        password.getElement().setProperty("name", "password");
        Button submit = new Button("Masuk");
        submit.setId("login-submit");
        submit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        submit.setWidthFull();
        submit.addClickShortcut(com.vaadin.flow.component.Key.ENTER);
        submit.addClickListener(e -> {
            try {
                session.login(auth.login(username.getValue(), password.getValue()));
                UI.getCurrent().navigate("roastery");
            } catch (RuntimeException ex) {
                ViewKit.error(ex);
            }
        });

        VerticalLayout card = new VerticalLayout(new H2("KopiCraft"), username, password, submit,
                new RouterLink("Belum punya akun? Daftar", RegisterView.class));
        card.addClassName("kc-auth-card");
        card.setWidth("380px");
        add(card);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (session.current().isPresent()) {
            event.forwardTo("roastery");
        }
    }
}