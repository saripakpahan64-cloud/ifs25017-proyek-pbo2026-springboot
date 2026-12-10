package org.delcom.ifs25017springbootkopicraft.framework.view;

import org.delcom.ifs25017springbootkopicraft.adapter.presenter.BrewPresenter;
import org.delcom.ifs25017springbootkopicraft.adapter.presenter.RoastPresenter;
import org.delcom.ifs25017springbootkopicraft.domain.entity.BrewRecipe;
import org.delcom.ifs25017springbootkopicraft.domain.entity.ProductionSummary;
import org.delcom.ifs25017springbootkopicraft.domain.entity.RoastBatch;
import org.delcom.ifs25017springbootkopicraft.domain.entity.SortOption;
import org.delcom.ifs25017springbootkopicraft.domain.entity.User;
import org.delcom.ifs25017springbootkopicraft.framework.auth.AuthSession;
import org.delcom.ifs25017springbootkopicraft.usecase.BrewUseCase;
import org.delcom.ifs25017springbootkopicraft.usecase.RoastUseCase;
import org.delcom.ifs25017springbootkopicraft.usecase.UserUseCase;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.List;

/** Batch dan resep milik user lain (ADMIN, read-only). */
@Route(value = "user-batches", layout = MainLayout.class)
@PageTitle("Data Pengguna | KopiCraft")
public class UserBatchesView extends VerticalLayout implements BeforeEnterObserver {
    private final AuthSession session;
    private final UserUseCase users;
    private final RoastUseCase roast;
    private final BrewUseCase brew;
    private final RoastPresenter roastPresenter;
    private final BrewPresenter brewPresenter;

    public UserBatchesView(AuthSession session, UserUseCase users, RoastUseCase roast, BrewUseCase brew,
                           RoastPresenter roastPresenter, BrewPresenter brewPresenter) {
        this.session = session;
        this.users = users;
        this.roast = roast;
        this.brew = brew;
        this.roastPresenter = roastPresenter;
        this.brewPresenter = brewPresenter;
        setSizeFull();
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!session.guard(event, true)) {
            return;
        }
        removeAll();
        List<String> ids = event.getLocation().getQueryParameters().getParameters().getOrDefault("userId", List.of());
        if (ids.isEmpty()) {
            event.forwardTo("users");
            return;
        }
        try {
            User target = users.get(Integer.parseInt(ids.get(0)));
            render(target);
        } catch (RuntimeException ex) {
            ViewKit.error(ex);
            event.forwardTo("users");
        }
    }

    private void render(User target) {
        int uid = target.getId();
        ProductionSummary s = roast.summary(uid);
        Div cards = new Div();
        cards.addClassName("kc-summary-row");
        cards.add(ViewKit.card("Total Batch", String.valueOf(s.totalBatches())),
                ViewKit.card("Rata-rata Weight Loss", roastPresenter.percent(s.avgWeightLossPercent())),
                ViewKit.card("Rata-rata DTR", roastPresenter.percent(s.avgDtrPercent())),
                ViewKit.card("Total Resep", String.valueOf(s.totalRecipes())));

        Grid<RoastBatch> batches = new Grid<>(RoastBatch.class, false);
        batches.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        batches.addColumn(RoastBatch::getId).setHeader("ID").setAutoWidth(true);
        batches.addColumn(RoastBatch::getBeanName).setHeader("Biji").setFlexGrow(2);
        batches.addColumn(b -> roastPresenter.weight(b.getGreenWeightG()) + " → "
                + roastPresenter.weight(b.getRoastedWeightG())).setHeader("Berat");
        batches.addColumn(b -> roastPresenter.percent(b.weightLossPercent())).setHeader("Loss");
        batches.addColumn(b -> roastPresenter.percent(b.developmentRatio())).setHeader("DTR");
        batches.addColumn(b -> b.getRoastLevel().label()).setHeader("Level");
        batches.setItems(roast.list(uid, null, SortOption.NEWEST_FIRST, null));
        batches.setHeight("260px");

        Grid<BrewRecipe> recipes = new Grid<>(BrewRecipe.class, false);
        recipes.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        recipes.addColumn(BrewRecipe::getId).setHeader("ID").setAutoWidth(true);
        recipes.addColumn(brewPresenter::format).setHeader("Resep").setFlexGrow(3);
        recipes.addColumn(BrewRecipe::getGrindSize).setHeader("Giling");
        recipes.addColumn(r -> r.getFlavorNotes() == null ? "" : r.getFlavorNotes()).setHeader("Catatan rasa");
        recipes.setItems(brew.list(uid, null, SortOption.NEWEST_FIRST, null));
        recipes.setHeight("260px");

        add(new H2("Data " + target.getName() + " (" + target.getUsername() + ") — read-only"), cards,
                new H3("Batch Roasting"), batches, new H3("Resep Seduh"), recipes);
    }
}
