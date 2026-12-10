package org.delcom.ifs25017springbootkopicraft.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;

/** Dialog modal bertema Delcom: header primer #2563EB, footer abu-abu #F3F4F6, tombol di kanan. */
public class KcDialog extends Dialog {
    private final HorizontalLayout footerBar = new HorizontalLayout();

    public KcDialog(String title) {
        setHeaderTitle(title);
        setModal(true);
        setDraggable(false);
        setCloseOnOutsideClick(false);
        addClassName("kc-dialog");
        footerBar.setWidthFull();
        footerBar.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        getFooter().add(footerBar);
    }

    public Button addCancel(String label) {
        Button b = new Button(label, e -> close());
        footerBar.add(b);
        return b;
    }

    public Button addPrimary(String label, Runnable action) {
        Button b = new Button(label, e -> action.run());
        b.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        footerBar.add(b);
        return b;
    }

    public Button addDanger(String label, Runnable action) {
        Button b = new Button(label, e -> action.run());
        b.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        footerBar.add(b);
        return b;
    }

    /** Dialog konfirmasi hapus. */
    public static void confirmDelete(String message, Runnable onConfirm) {
        KcDialog d = new KcDialog("Konfirmasi Hapus");
        d.add(new com.vaadin.flow.component.html.Span(message));
        d.addCancel("Batal");
        d.addDanger("Hapus", () -> {
            d.close();
            onConfirm.run();
        });
        d.open();
    }
}
