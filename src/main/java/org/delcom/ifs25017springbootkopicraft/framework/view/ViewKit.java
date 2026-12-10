package org.delcom.ifs25017springbootkopicraft.framework.view;

import org.delcom.ifs25017springbootkopicraft.domain.exception.DomainException;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.textfield.TextField;

/** Utilitas kecil untuk seluruh view. */
final class ViewKit {
    private ViewKit() {
    }

    static void ok(String message) {
        Notification n = Notification.show(message, 3000, Notification.Position.TOP_END);
        n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    static void error(String message) {
        Notification n = Notification.show(message, 5000, Notification.Position.TOP_END);
        n.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }

    static void error(Throwable t) {
        error(t instanceof DomainException ? t.getMessage() : "Terjadi kesalahan: " + t.getMessage());
    }

    static Div card(String title, String value) {
        Div card = new Div();
        card.addClassName("kc-card");
        Span t = new Span(title);
        t.addClassName("kc-card-title");
        Span v = new Span(value);
        v.addClassName("kc-card-value");
        card.add(t, v);
        return card;
    }

    static TextField field(String label) {
        TextField f = new TextField(label);
        f.setWidthFull();
        return f;
    }
}
