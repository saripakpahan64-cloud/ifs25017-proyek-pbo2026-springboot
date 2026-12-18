package org.delcom.ifs25017springbootkopicraft.framework.view;

import org.delcom.ifs25017springbootkopicraft.domain.entity.User;
import org.delcom.ifs25017springbootkopicraft.framework.auth.AuthSession;
import org.delcom.ifs25017springbootkopicraft.adapter.storage.FileStorage;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.menubar.MenuBar;
import com.vaadin.flow.component.menubar.MenuBarVariant;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;

/** Kerangka aplikasi: sidebar (Roastery / Resep / Pengguna) dan menu avatar (Profil / Keluar). */
public class MainLayout extends AppLayout implements BeforeEnterObserver {
    private final AuthSession session;
    private final FileStorage storage;
    private boolean built;

    public MainLayout(AuthSession session, FileStorage storage) {
        this.session = session;
        this.storage = storage;
        setPrimarySection(Section.DRAWER);
        getElement().executeJs("""
                const appLayout = this;
                customElements.whenDefined('vaadin-app-layout').then(() => {
                    const content = appLayout.shadowRoot
                        && appLayout.shadowRoot.querySelector('[part="content"]');
                    if (content) content.setAttribute('role', 'main');
                });
                """);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (session.guard(event, false) && !built) {
            build(session.require());
            built = true;
        }
    }

    private void build(User user) {
        H1 title = new H1("KopiCraft");
        title.addClassName("kc-app-title");

        Avatar avatar = new Avatar(user.getName());
        if (user.getPhotoPath() != null) {
            avatar.setImage(storage.url(user.getPhotoPath()));
        }
        MenuBar menu = new MenuBar();
        menu.addThemeVariants(MenuBarVariant.LUMO_TERTIARY_INLINE);
        var root = menu.addItem(avatar);
        root.getSubMenu().addItem(user.getName() + " (" + user.getRole() + ")").setEnabled(false);
        root.getSubMenu().addItem("Profil", e -> UI.getCurrent().navigate("profile"));
        root.getSubMenu().addItem("Keluar", e -> {
            session.logout();
            UI.getCurrent().getPage().setLocation("login");
            UI.getCurrent().getSession().getSession().invalidate();
        });

        SideNav nav = new SideNav();
        nav.getElement().setAttribute("role", "navigation");
        nav.getElement().setAttribute("aria-label", "Navigasi utama");
        nav.addItem(new SideNavItem("Roastery", "roastery", com.vaadin.flow.component.icon.VaadinIcon.FIRE.create()));
        nav.addItem(new SideNavItem("Resep", "recipes", com.vaadin.flow.component.icon.VaadinIcon.COFFEE.create()));
        if (user.isAdmin()) {
            nav.addItem(new SideNavItem("Pengguna", "users", com.vaadin.flow.component.icon.VaadinIcon.USERS.create()));
        }

        com.vaadin.flow.component.orderedlayout.HorizontalLayout bar =
                new com.vaadin.flow.component.orderedlayout.HorizontalLayout(new DrawerToggle(), title, menu);
        bar.setWidthFull();
        bar.setAlignItems(com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment.CENTER);
        bar.expand(title);
        bar.addClassName("kc-navbar");
        bar.getElement().setAttribute("role", "banner");

        addToNavbar(bar);
        addToDrawer(nav);
    }
}
