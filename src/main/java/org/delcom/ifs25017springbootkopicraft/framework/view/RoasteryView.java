package org.delcom.ifs25017springbootkopicraft.framework.view;

import org.delcom.ifs25017springbootkopicraft.adapter.presenter.RoastPresenter;
import org.delcom.ifs25017springbootkopicraft.adapter.storage.FileStorage;
import org.delcom.ifs25017springbootkopicraft.domain.Validation;
import org.delcom.ifs25017springbootkopicraft.domain.entity.AiGeneratedRoastProfile;
import org.delcom.ifs25017springbootkopicraft.domain.entity.BeanProcess;
import org.delcom.ifs25017springbootkopicraft.domain.entity.ProductionSummary;
import org.delcom.ifs25017springbootkopicraft.domain.entity.RoastBatch;
import org.delcom.ifs25017springbootkopicraft.domain.entity.RoastLevel;
import org.delcom.ifs25017springbootkopicraft.domain.entity.RoastLevelFilter;
import org.delcom.ifs25017springbootkopicraft.domain.entity.SortOption;
import org.delcom.ifs25017springbootkopicraft.framework.auth.AuthSession;
import org.delcom.ifs25017springbootkopicraft.usecase.RoastAiUseCase;
import org.delcom.ifs25017springbootkopicraft.usecase.RoastBatchInput;
import org.delcom.ifs25017springbootkopicraft.usecase.RoastUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/** Dashboard batch roasting + kartu ringkasan produksi + Generate AI profil roasting. */
@Route(value = "roastery", layout = MainLayout.class)
@PageTitle("Roastery | KopiCraft")
public class RoasteryView extends VerticalLayout implements com.vaadin.flow.router.BeforeEnterObserver {
    private final AuthSession session;
    private final RoastUseCase roast;
    private final RoastAiUseCase roastAi;
    private final RoastPresenter presenter;
    private final FileStorage storage;

    private final Div summaryRow = new Div();
    private final Grid<RoastBatch> grid = new Grid<>(RoastBatch.class, false);
    private final TextField search = new TextField();
    private final Select<RoastLevelFilter> levelFilter = new Select<>();
    private final Select<SortOption> sort = new Select<>();

    public RoasteryView(AuthSession session, RoastUseCase roast, RoastAiUseCase roastAi,
                        RoastPresenter presenter, FileStorage storage) {
        this.session = session;
        this.roast = roast;
        this.roastAi = roastAi;
        this.presenter = presenter;
        this.storage = storage;
        setSizeFull();
        summaryRow.addClassName("kc-summary-row");

        search.setPlaceholder("Cari nama biji / origin");
        search.setPrefixComponent(VaadinIcon.SEARCH.create());
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.addValueChangeListener(e -> refresh());
        levelFilter.setItems(RoastLevelFilter.values());
        levelFilter.setItemLabelGenerator(RoastLevelFilter::label);
        levelFilter.setValue(RoastLevelFilter.ALL);
        levelFilter.addValueChangeListener(e -> refresh());
        sort.setItems(SortOption.batchOptions());
        sort.setItemLabelGenerator(SortOption::label);
        sort.setValue(SortOption.NEWEST_FIRST);
        sort.addValueChangeListener(e -> refresh());
        Button reload = new Button("Muat ulang", VaadinIcon.REFRESH.create(), e -> refresh());
        Button add = new Button("Tambah Batch", VaadinIcon.PLUS.create(), e -> openForm(null));
        add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button ai = new Button("Generate AI", VaadinIcon.MAGIC.create(), e -> openAiDialog());
        ai.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS);
        HorizontalLayout toolbar = new HorizontalLayout(search, levelFilter, sort, reload, add, ai);
        toolbar.setWidthFull();
        toolbar.addClassName("kc-toolbar");

        configureGrid();
        add(new H2("Batch Roasting Saya"), summaryRow, toolbar, grid);
        expand(grid);
    }

    @Override
    public void beforeEnter(com.vaadin.flow.router.BeforeEnterEvent event) {
        if (session.guard(event, false)) {
            refresh();
        }
    }

    private void configureGrid() {
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        grid.setSizeFull();
        grid.addColumn(RoastBatch::getId).setHeader("ID").setSortable(true).setAutoWidth(true).setFlexGrow(0);
        grid.addComponentColumn(b -> photo(b)).setHeader("Foto").setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(b -> b.getBeanName() + (b.getOrigin() == null || b.getOrigin().isBlank() ? ""
                : " (" + b.getOrigin() + ")")).setHeader("Biji").setSortable(true).setFlexGrow(2);
        grid.addColumn(b -> b.getProcess().label()).setHeader("Proses").setSortable(true).setAutoWidth(true);
        grid.addColumn(b -> presenter.weight(b.getGreenWeightG()) + " → " + presenter.weight(b.getRoastedWeightG()))
                .setHeader("Berat (hijau → sangrai)").setAutoWidth(true);
        grid.addColumn(b -> presenter.percent(b.weightLossPercent())).setHeader("Loss")
                .setComparator(RoastBatch::weightLossPercent).setAutoWidth(true);
        grid.addColumn(b -> presenter.percent(b.developmentRatio())).setHeader("DTR")
                .setComparator(RoastBatch::developmentRatio).setAutoWidth(true);
        grid.addColumn(b -> b.getRoastLevel().label()).setHeader("Level").setSortable(true).setAutoWidth(true);
        grid.addColumn(b -> presenter.temperature(b.getDropTempC())).setHeader("Drop").setAutoWidth(true);
        grid.addColumn(b -> presenter.duration(b.getDurationSec())).setHeader("Durasi").setAutoWidth(true);
        grid.addComponentColumn(b -> {
            Button edit = new Button(VaadinIcon.EDIT.create(), e -> openForm(b));
            edit.setTooltipText("Ubah");
            edit.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            Button del = new Button(VaadinIcon.TRASH.create(), e -> KcDialog.confirmDelete(
                    "Hapus batch \"" + b.getBeanName() + "\"? Resep terkait tidak ikut terhapus.", () -> delete(b)));
            del.setTooltipText("Hapus");
            del.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
            return new HorizontalLayout(edit, del);
        }).setHeader("Aksi").setAutoWidth(true).setFlexGrow(0);
    }

    private com.vaadin.flow.component.Component photo(RoastBatch b) {
        if (b.getPhotoPath() == null || b.getPhotoPath().isBlank()) {
            return new com.vaadin.flow.component.html.Span("-");
        }
        Image img = new Image(storage.url(b.getPhotoPath()), b.getBeanName());
        img.addClassName("kc-thumb");
        img.addClickListener(e -> new ImagePreviewDialog(b.getBeanName(), storage.url(b.getPhotoPath())).open());
        return img;
    }

    private void refresh() {
        int uid = session.require().getId();
        grid.setItems(roast.list(uid, levelFilter.getValue(), sort.getValue(), search.getValue()));
        ProductionSummary s = roast.summary(uid);
        summaryRow.removeAll();
        summaryRow.add(ViewKit.card("Total Batch", String.valueOf(s.totalBatches())),
                ViewKit.card("Total Biji Hijau", presenter.weight((int) Math.min(Integer.MAX_VALUE, s.totalGreenWeightG()))),
                ViewKit.card("Rata-rata Weight Loss", presenter.percent(s.avgWeightLossPercent())),
                ViewKit.card("Rata-rata DTR", presenter.percent(s.avgDtrPercent())),
                ViewKit.card("Total Resep", String.valueOf(s.totalRecipes())));
    }

    private void delete(RoastBatch b) {
        try {
            roast.delete(session.require().getId(), b.getId());
            if (b.getPhotoPath() != null) {
                storage.delete(b.getPhotoPath());
            }
            ViewKit.ok("Batch dihapus");
            refresh();
        } catch (RuntimeException ex) {
            ViewKit.error(ex);
        }
    }

    // ------------------------------------------------------------ form tambah / ubah
    private void openForm(RoastBatch existing) {
        KcDialog d = new KcDialog(existing == null ? "Tambah Batch Roasting" : "Ubah Batch Roasting");
        d.setWidth("560px");
        TextField name = ViewKit.field("Nama biji");
        TextField origin = ViewKit.field("Origin");
        Select<BeanProcess> process = new Select<>();
        process.setLabel("Proses");
        process.setItems(BeanProcess.values());
        process.setItemLabelGenerator(BeanProcess::label);
        process.setValue(BeanProcess.WASHED);
        Select<RoastLevel> level = new Select<>();
        level.setLabel("Level roasting");
        level.setItems(RoastLevel.values());
        level.setItemLabelGenerator(RoastLevel::label);
        level.setValue(RoastLevel.MEDIUM);
        TextField green = ViewKit.field("Berat hijau (g)");
        TextField roasted = ViewKit.field("Berat sangrai (g)");
        TextField firstCrack = ViewKit.field("First crack (detik)");
        TextField drop = ViewKit.field("Suhu drop (°C, 150-260)");
        TextField duration = ViewKit.field("Durasi total (detik)");
        TextArea notes = new TextArea("Catatan");
        notes.setWidthFull();
        PhotoUpload photo = new PhotoUpload("Foto biji / kemasan (opsional)");
        if (existing != null) {
            name.setValue(existing.getBeanName());
            origin.setValue(existing.getOrigin() == null ? "" : existing.getOrigin());
            process.setValue(existing.getProcess());
            level.setValue(existing.getRoastLevel());
            green.setValue(String.valueOf(existing.getGreenWeightG()));
            roasted.setValue(String.valueOf(existing.getRoastedWeightG()));
            firstCrack.setValue(String.valueOf(existing.getFirstCrackSec()));
            drop.setValue(String.valueOf(existing.getDropTempC()));
            duration.setValue(String.valueOf(existing.getDurationSec()));
            notes.setValue(existing.getNotes() == null ? "" : existing.getNotes());
        }
        com.vaadin.flow.component.formlayout.FormLayout form = new com.vaadin.flow.component.formlayout.FormLayout(
                name, origin, process, level, green, roasted, firstCrack, drop, duration);
        form.setResponsiveSteps(new com.vaadin.flow.component.formlayout.FormLayout.ResponsiveStep("0", 1),
                new com.vaadin.flow.component.formlayout.FormLayout.ResponsiveStep("480px", 2));
        d.add(form, notes, photo);
        d.addCancel("Batal");
        d.addPrimary("Simpan", () -> {
            try {
                String stored = photo.storeOr(storage, existing == null ? null : existing.getPhotoPath());
                RoastBatchInput in = new RoastBatchInput(name.getValue(), origin.getValue(), process.getValue(),
                        Validation.parseInt("Berat hijau", green.getValue()),
                        Validation.parseInt("Berat sangrai", roasted.getValue()), level.getValue(),
                        Validation.parseInt("First crack", firstCrack.getValue()),
                        Validation.parseInt("Suhu drop", drop.getValue()),
                        Validation.parseInt("Durasi", duration.getValue()), notes.getValue(), stored);
                int uid = session.require().getId();
                if (existing == null) {
                    roast.create(uid, in);
                } else {
                    roast.update(uid, existing.getId(), in);
                }
                d.close();
                ViewKit.ok("Batch disimpan");
                refresh();
            } catch (RuntimeException ex) {
                ViewKit.error(ex);
            }
        });
        d.open();
    }

    // ------------------------------------------------------------ Generate AI
    private void openAiDialog() {
        KcDialog d = new KcDialog("Generate Profil Roasting (AI)");
        d.setWidth("720px");
        TextArea prompt = new TextArea("Deskripsi biji");
        prompt.setPlaceholder("Contoh: Ethiopia Guji natural, ketinggian 2000 mdpl, ingin light roast floral");
        prompt.setWidthFull();
        prompt.setMinHeight("100px");
        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);
        Grid<AiGeneratedRoastProfile> preview = new Grid<>(AiGeneratedRoastProfile.class, false);
        preview.addColumn(AiGeneratedRoastProfile::beanName).setHeader("Biji");
        preview.addColumn(AiGeneratedRoastProfile::origin).setHeader("Origin");
        preview.addColumn(AiGeneratedRoastProfile::roastLevel).setHeader("Level");
        preview.addColumn(p -> presenter.duration(p.firstCrackSec())).setHeader("1st crack");
        preview.addColumn(p -> presenter.temperature(p.dropTempC())).setHeader("Drop");
        preview.addColumn(p -> presenter.duration(p.durationSec())).setHeader("Durasi");
        preview.addColumn(AiGeneratedRoastProfile::notes).setHeader("Catatan").setFlexGrow(2);
        preview.setAllRowsVisible(true);
        preview.setVisible(false);
        Select<BeanProcess> process = new Select<>();
        process.setLabel("Proses");
        process.setItems(BeanProcess.values());
        process.setItemLabelGenerator(BeanProcess::label);
        process.setValue(BeanProcess.WASHED);
        TextField green = ViewKit.field("Berat hijau (g)");
        TextField roasted = ViewKit.field("Berat sangrai (g)");
        HorizontalLayout saveRow = new HorizontalLayout(process, green, roasted);
        saveRow.setVisible(false);

        Button run = new Button("Proses AI", VaadinIcon.MAGIC.create());
        run.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        run.addClickListener(e -> {
            UI ui = UI.getCurrent();
            String text = prompt.getValue();
            run.setEnabled(false);
            progress.setVisible(true);
            CompletableFuture.supplyAsync(() -> roastAi.generate(text)).whenComplete((res, err) -> ui.access(() -> {
                run.setEnabled(true);
                progress.setVisible(false);
                if (err != null) {
                    ViewKit.error(err.getCause() == null ? err : err.getCause());
                    return;
                }
                preview.setItems(res);
                preview.select(res.get(0));
                preview.setVisible(true);
                saveRow.setVisible(true);
            }));
        });
        d.add(new VerticalLayout(prompt, run, progress, preview, saveRow));
        d.addCancel("Tutup");
        d.addPrimary("Simpan Terpilih", () -> {
            try {
                AiGeneratedRoastProfile selected = preview.asSingleSelect().getValue();
                if (selected == null) {
                    ViewKit.error("Pilih satu profil pada tabel preview");
                    return;
                }
                roastAi.save(session.require().getId(), selected, process.getValue(),
                        Validation.parseInt("Berat hijau", green.getValue()),
                        Validation.parseInt("Berat sangrai", roasted.getValue()));
                d.close();
                ViewKit.ok("Profil AI disimpan sebagai batch");
                refresh();
            } catch (RuntimeException ex) {
                ViewKit.error(ex);
            }
        });
        d.open();
    }
}
