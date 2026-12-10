package org.delcom.ifs25017springbootkopicraft.framework.view;

import org.delcom.ifs25017springbootkopicraft.adapter.presenter.BrewPresenter;
import org.delcom.ifs25017springbootkopicraft.domain.entity.AiGeneratedRecipe;
import org.delcom.ifs25017springbootkopicraft.domain.entity.BrewMethodFilter;
import org.delcom.ifs25017springbootkopicraft.domain.entity.BrewRecipe;
import org.delcom.ifs25017springbootkopicraft.domain.entity.RoastBatch;
import org.delcom.ifs25017springbootkopicraft.domain.entity.SortOption;
import org.delcom.ifs25017springbootkopicraft.framework.auth.AuthSession;
import org.delcom.ifs25017springbootkopicraft.usecase.BrewAiUseCase;
import org.delcom.ifs25017springbootkopicraft.usecase.BrewUseCase;
import org.delcom.ifs25017springbootkopicraft.usecase.RoastUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.concurrent.CompletableFuture;

/** Generator resep AI + daftar resep seduh milik pengguna. */
@Route(value = "recipes", layout = MainLayout.class)
@PageTitle("Resep | KopiCraft")
public class RecipesView extends VerticalLayout implements BeforeEnterObserver {
    private final AuthSession session;
    private final BrewUseCase brew;
    private final BrewAiUseCase brewAi;
    private final RoastUseCase roast;
    private final BrewPresenter presenter;

    private final Grid<BrewRecipe> grid = new Grid<>(BrewRecipe.class, false);
    private final TextField search = new TextField();
    private final Select<BrewMethodFilter> methodFilter = new Select<>();
    private final Select<SortOption> sort = new Select<>();

    public RecipesView(AuthSession session, BrewUseCase brew, BrewAiUseCase brewAi, RoastUseCase roast,
                       BrewPresenter presenter) {
        this.session = session;
        this.brew = brew;
        this.brewAi = brewAi;
        this.roast = roast;
        this.presenter = presenter;
        setSizeFull();

        search.setPlaceholder("Cari metode / giling / rasa");
        search.setPrefixComponent(VaadinIcon.SEARCH.create());
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.addValueChangeListener(e -> refresh());
        methodFilter.setItems(BrewMethodFilter.values());
        methodFilter.setItemLabelGenerator(BrewMethodFilter::label);
        methodFilter.setValue(BrewMethodFilter.ALL);
        methodFilter.addValueChangeListener(e -> refresh());
        sort.setItems(SortOption.recipeOptions());
        sort.setItemLabelGenerator(SortOption::label);
        sort.setValue(SortOption.NEWEST_FIRST);
        sort.addValueChangeListener(e -> refresh());
        Button reload = new Button("Muat ulang", VaadinIcon.REFRESH.create(), e -> refresh());
        Button ai = new Button("Generate AI", VaadinIcon.MAGIC.create(), e -> openAiDialog());
        ai.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS);
        HorizontalLayout toolbar = new HorizontalLayout(search, methodFilter, sort, reload, ai);
        toolbar.setWidthFull();
        toolbar.addClassName("kc-toolbar");

        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        grid.setSizeFull();
        grid.addColumn(BrewRecipe::getId).setHeader("ID").setSortable(true).setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(r -> r.getMethod().label()).setHeader("Metode").setSortable(true).setAutoWidth(true);
        grid.addColumn(r -> presenter.format(r)).setHeader("Resep").setFlexGrow(3);
        grid.addColumn(BrewRecipe::getGrindSize).setHeader("Giling").setSortable(true).setAutoWidth(true);
        grid.addColumn(r -> presenter.duration(r.getBrewSec())).setHeader("Waktu")
                .setComparator(BrewRecipe::getBrewSec).setAutoWidth(true);
        grid.addColumn(r -> r.getBatchId() == null ? "-" : "#" + r.getBatchId()).setHeader("Batch").setAutoWidth(true);
        grid.addColumn(r -> r.getFlavorNotes() == null ? "" : r.getFlavorNotes()).setHeader("Catatan rasa").setFlexGrow(2);
        grid.addComponentColumn(r -> {
            Button view = new Button(VaadinIcon.EYE.create(), e -> showSteps(r));
            view.setTooltipText("Lihat langkah");
            view.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            Button del = new Button(VaadinIcon.TRASH.create(), e -> KcDialog.confirmDelete(
                    "Hapus resep #" + r.getId() + " (" + r.getMethod().label() + ")?", () -> delete(r)));
            del.setTooltipText("Hapus");
            del.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
            return new HorizontalLayout(view, del);
        }).setHeader("Aksi").setAutoWidth(true).setFlexGrow(0);

        add(new H2("Resep Seduh"), toolbar, grid);
        expand(grid);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (session.guard(event, false)) {
            refresh();
        }
    }

    private void refresh() {
        grid.setItems(brew.list(session.require().getId(), methodFilter.getValue(), sort.getValue(),
                search.getValue()));
    }

    private void showSteps(BrewRecipe r) {
        KcDialog d = new KcDialog("Langkah Seduh #" + r.getId());
        d.add(new com.vaadin.flow.component.html.Pre(presenter.format(r) + "\n\n" + r.getSteps()));
        d.addCancel("Tutup");
        d.open();
    }

    private void delete(BrewRecipe r) {
        try {
            brew.delete(session.require().getId(), r.getId());
            ViewKit.ok("Resep dihapus");
            refresh();
        } catch (RuntimeException ex) {
            ViewKit.error(ex);
        }
    }

    private void openAiDialog() {
        int uid = session.require().getId();
        KcDialog d = new KcDialog("Generate Resep Seduh (AI)");
        d.setWidth("760px");
        Select<RoastBatch> batch = new Select<>();
        batch.setLabel("Profil dari batch roasting (opsional)");
        batch.setItems(roast.list(uid, null, SortOption.NEWEST_FIRST, null));
        batch.setItemLabelGenerator(b -> "#" + b.getId() + " " + b.getBeanName() + " [" + b.getRoastLevel().label() + "]");
        batch.setEmptySelectionAllowed(true);
        batch.setWidthFull();
        TextArea prompt = new TextArea("Prompt");
        prompt.setPlaceholder("Contoh: Buat 2 resep V60 untuk Ethiopia Guji natural, light roast, dosis 15 g");
        prompt.setWidthFull();
        prompt.setMinHeight("100px");
        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);
        Grid<AiGeneratedRecipe> preview = new Grid<>(AiGeneratedRecipe.class, false);
        preview.addColumn(AiGeneratedRecipe::method).setHeader("Metode");
        preview.addColumn(r -> r.doseG() + " g : " + r.waterMl() + " ml").setHeader("Dosis : Air");
        preview.addColumn(r -> presenter.temperature(r.waterTempC())).setHeader("Suhu");
        preview.addColumn(AiGeneratedRecipe::grindSize).setHeader("Giling");
        preview.addColumn(r -> presenter.duration(r.brewSec())).setHeader("Waktu");
        preview.addColumn(AiGeneratedRecipe::steps).setHeader("Langkah").setFlexGrow(3);
        preview.addColumn(AiGeneratedRecipe::flavorNotes).setHeader("Rasa").setFlexGrow(2);
        preview.setAllRowsVisible(true);
        preview.setVisible(false);

        Button run = new Button("Proses AI", VaadinIcon.MAGIC.create());
        run.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        run.addClickListener(e -> {
            String text;
            try {
                text = batch.getValue() != null
                        ? brewAi.promptForBatch(uid, batch.getValue().getId(), prompt.getValue())
                        : prompt.getValue();
            } catch (RuntimeException ex) {
                ViewKit.error(ex);
                return;
            }
            UI ui = UI.getCurrent();
            String finalText = text;
            run.setEnabled(false);
            progress.setVisible(true);
            CompletableFuture.supplyAsync(() -> brewAi.generate(finalText)).whenComplete((res, err) -> ui.access(() -> {
                run.setEnabled(true);
                progress.setVisible(false);
                if (err != null) {
                    ViewKit.error(err.getCause() == null ? err : err.getCause());
                    return;
                }
                preview.setItems(res);
                preview.select(res.get(0));
                preview.setVisible(true);
            }));
        });
        d.add(new VerticalLayout(batch, prompt, run, progress, preview));
        d.addCancel("Tutup");
        d.addPrimary("Simpan Terpilih", () -> {
            try {
                AiGeneratedRecipe selected = preview.asSingleSelect().getValue();
                if (selected == null) {
                    ViewKit.error("Pilih satu resep pada tabel preview");
                    return;
                }
                Integer batchId = batch.getValue() == null ? null : batch.getValue().getId();
                brewAi.save(uid, batchId, selected);
                d.close();
                ViewKit.ok("Resep AI disimpan");
                refresh();
            } catch (RuntimeException ex) {
                ViewKit.error(ex);
            }
        });
        d.open();
    }
}
