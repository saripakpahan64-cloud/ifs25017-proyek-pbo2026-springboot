package org.delcom.ifs25017springbootkopicraft.framework.view;

import org.delcom.ifs25017springbootkopicraft.domain.entity.User;
import org.delcom.ifs25017springbootkopicraft.framework.auth.AuthSession;
import org.delcom.ifs25017springbootkopicraft.usecase.UserUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.Route;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/** Daftar pengguna (khusus ADMIN). */
@Route(value = "users", layout = MainLayout.class)
@PageTitle("Pengguna | KopiCraft")
public class UsersView extends VerticalLayout implements BeforeEnterObserver {
    private final AuthSession session;
    private final UserUseCase users;
    private final Grid<User> grid = new Grid<>(User.class, false);

    public UsersView(AuthSession session, UserUseCase users) {
        this.session = session;
        this.users = users;
        setSizeFull();
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        grid.setSizeFull();
        grid.addColumn(User::getId).setHeader("ID").setSortable(true).setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(User::getUsername).setHeader("Username").setSortable(true);
        grid.addColumn(User::getName).setHeader("Nama").setSortable(true);
        grid.addColumn(u -> u.getRole().name()).setHeader("Role").setSortable(true).setAutoWidth(true);
        grid.addColumn(u -> u.getCreatedAt() == null ? "-"
                : u.getCreatedAt().format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm"))).setHeader("Terdaftar");
        grid.addComponentColumn(u -> {
            Button b = new Button("Lihat Data", VaadinIcon.EYE.create(), e -> UI.getCurrent().navigate(
                    "user-batches", QueryParameters.simple(Map.of("userId", String.valueOf(u.getId())))));
            b.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            return b;
        }).setHeader("Aksi").setAutoWidth(true).setFlexGrow(0);
        add(new H2("Daftar Pengguna"), grid);
        expand(grid);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (session.guard(event, true)) {
            grid.setItems(users.list());
        }
    }
}
