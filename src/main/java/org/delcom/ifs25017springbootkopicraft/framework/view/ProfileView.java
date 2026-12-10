package org.delcom.ifs25017springbootkopicraft.framework.view;

import org.delcom.ifs25017springbootkopicraft.adapter.storage.FileStorage;
import org.delcom.ifs25017springbootkopicraft.domain.entity.User;
import org.delcom.ifs25017springbootkopicraft.framework.auth.AuthSession;
import org.delcom.ifs25017springbootkopicraft.usecase.UserUseCase;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "profile", layout = MainLayout.class)
@PageTitle("Profil | KopiCraft")
public class ProfileView extends VerticalLayout implements BeforeEnterObserver {
    private final AuthSession session;
    private final UserUseCase users;
    private final FileStorage storage;
    private final Avatar avatar = new Avatar();
    private final TextField username = ViewKit.field("Username");
    private final TextField name = ViewKit.field("Nama");
    private final PasswordField password = new PasswordField("Password baru (kosongkan bila tidak diubah)");
    private final PhotoUpload photo = new PhotoUpload("Foto profil");

    public ProfileView(AuthSession session, UserUseCase users, FileStorage storage) {
        this.session = session;
        this.users = users;
        this.storage = storage;
        setMaxWidth("520px");
        username.setReadOnly(true);
        password.setWidthFull();
        Button save = new Button("Simpan Profil", e -> save());
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        add(new H2("Profil Saya"), avatar, username, name, password, photo, save);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (session.guard(event, false)) {
            User u = session.require();
            username.setValue(u.getUsername());
            name.setValue(u.getName());
            avatar.setName(u.getName());
            avatar.setImage(u.getPhotoPath() == null ? null : storage.url(u.getPhotoPath()));
        }
    }

    private void save() {
        try {
            User u = session.require();
            String stored = photo.storeOr(storage, null);
            users.updateProfile(u.getId(), name.getValue(), password.getValue(), stored);
            if (stored != null && u.getPhotoPath() != null && !u.getPhotoPath().equals(stored)) {
                storage.delete(u.getPhotoPath());
            }
            password.clear();
            ViewKit.ok("Profil diperbarui");
            beforeEnterRefresh();
        } catch (RuntimeException ex) {
            ViewKit.error(ex);
        }
    }

    private void beforeEnterRefresh() {
        User u = session.require();
        avatar.setName(u.getName());
        avatar.setImage(u.getPhotoPath() == null ? null : storage.url(u.getPhotoPath()));
    }
}
