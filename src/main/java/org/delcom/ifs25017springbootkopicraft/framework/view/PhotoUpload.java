package org.delcom.ifs25017springbootkopicraft.framework.view;

import org.delcom.ifs25017springbootkopicraft.adapter.storage.FileStorage;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.server.streams.UploadHandler;

/** Komponen unggah foto opsional; file baru disimpan ke FileStorage saat form disimpan. */
public class PhotoUpload extends VerticalLayout {
    private final Span status = new Span("Belum ada foto baru dipilih");
    private volatile byte[] data;
    private volatile String fileName;

    public PhotoUpload(String label) {
        setPadding(false);
        setSpacing(false);
        Upload upload = new Upload(UploadHandler.inMemory((meta, bytes) -> {
            this.data = bytes;
            this.fileName = meta.fileName();
            UI ui = getUI().orElse(null);
            if (ui != null) {
                ui.access(() -> status.setText("Dipilih: " + meta.fileName()));
            }
        }));
        upload.setAcceptedFileTypes("image/png", "image/jpeg", "image/gif", "image/webp");
        upload.setMaxFiles(1);
        upload.setMaxFileSize((int) FileStorage.MAX_BYTES);
        upload.setDropAllowed(true);
        add(new Span(label), upload, status);
    }

    public boolean hasNewFile() {
        return data != null;
    }

    /** Menyimpan file baru (bila ada) dan mengembalikan nama tersimpan; selain itu mengembalikan fallback. */
    public String storeOr(FileStorage storage, String fallback) {
        if (data == null) {
            return fallback;
        }
        String stored = storage.save(fileName, data);
        if (fallback != null && !fallback.equals(stored)) {
            storage.delete(fallback);
        }
        return stored;
    }
}
