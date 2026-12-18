package org.delcom.ifs25017springbootkopicraft.framework.view;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

/** Beranda publik: tidak memerlukan login dan tidak melakukan redirect. */
@Route("")
@PageTitle("KopiCraft | Roastery & Resep Seduh AI")
public class HomeView extends VerticalLayout {
    public HomeView() {
        addClassName("kc-auth-page");
        getElement().setAttribute("role", "main");
        setSizeFull();
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        H1 title = new H1("KopiCraft");
        Paragraph desc = new Paragraph(
                "Kelola batch roasting kopi dan buat resep seduh dengan bantuan AI.");
        HorizontalLayout links = new HorizontalLayout(
                new RouterLink("Masuk", LoginView.class),
                new RouterLink("Daftar", RegisterView.class),
                new RouterLink("Tentang", AboutView.class));
        links.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        add(title, desc, links);
    }
}
