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
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

@Route("register")
@PageTitle("Daftar | KopiCraft")
public class RegisterView extends VerticalLayout implements BeforeEnterObserver {
    private final AuthSession session;

    public RegisterView(AuthUseCase auth, AuthSession session) {
        this.session = session;
        addClassName("kc-auth-page");
        getElement().setAttribute("role", "main");
        setSizeFull();
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        TextField username = ViewKit.field("Username");
        username.setId("register-username");
        TextField name = ViewKit.field("Nama lengkap");
        name.setId("register-name");
        PasswordField password = new PasswordField("Password (min. 4 karakter)");
        password.setWidthFull();
        password.setId("register-password");
        Button submit = new Button("Daftar");
        submit.setId("register-submit");
        submit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        submit.setWidthFull();
        submit.addClickListener(e -> {
            try {
                var user = auth.register(username.getValue(), name.getValue(), password.getValue());
                session.login(user);
                ViewKit.ok("Registrasi berhasil. Selamat datang, " + user.getName() + "!");
                UI.getCurrent().navigate("roastery");
            } catch (RuntimeException ex) {
                ViewKit.error(ex);
            }
        });

        VerticalLayout card = new VerticalLayout(new H2("Daftar Akun"), username, name, password, submit,
                new RouterLink("Sudah punya akun? Masuk", LoginView.class));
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