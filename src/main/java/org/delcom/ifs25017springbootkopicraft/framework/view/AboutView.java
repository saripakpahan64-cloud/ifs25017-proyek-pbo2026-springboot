package org.delcom.ifs25017springbootkopicraft.framework.view;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

/** Halaman informasi publik. */
@Route("about")
@PageTitle("Tentang | KopiCraft")
public class AboutView extends VerticalLayout {
    public AboutView() {
        addClassName("kc-auth-page");
        getElement().setAttribute("role", "main");
        setSizeFull();
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        add(new H1("Tentang KopiCraft"),
                new Paragraph("KopiCraft membantu roastery mencatat batch roasting dan membuat resep seduh dengan AI."),
                new RouterLink("Kembali ke beranda", HomeView.class));
    }
}
