package org.delcom.ifs25017springbootkopicraft.framework.view;

import com.vaadin.flow.component.html.Image;

/** Zoom foto (biji / kemasan / profil). */
public class ImagePreviewDialog extends KcDialog {
    public ImagePreviewDialog(String title, String url) {
        super(title);
        Image img = new Image(url, title);
        img.addClassName("kc-zoom-image");
        add(img);
        addCancel("Tutup");
        setCloseOnOutsideClick(true);
    }
}
