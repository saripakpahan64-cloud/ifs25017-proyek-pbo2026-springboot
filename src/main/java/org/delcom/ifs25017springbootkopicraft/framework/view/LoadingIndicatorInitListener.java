package org.delcom.ifs25017springbootkopicraft.framework.view;

import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.springframework.stereotype.Component;

/** Indikator loading global (bilah di atas halaman) untuk setiap request server. */
@Component
public class LoadingIndicatorInitListener implements VaadinServiceInitListener {
    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addUIInitListener(ui -> {
            var cfg = ui.getUI().getLoadingIndicatorConfiguration();
            cfg.setFirstDelay(100);
            cfg.setSecondDelay(1500);
            cfg.setThirdDelay(5000);
        });
    }
}
