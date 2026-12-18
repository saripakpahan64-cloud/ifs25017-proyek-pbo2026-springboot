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
            ui.getUI().getPage().executeJs("""
                    const markConnectionIndicator = () => {
                        const indicator = document.querySelector('vaadin-connection-indicator');
                        if (!indicator) return false;
                        indicator.setAttribute('role', 'region');
                        indicator.setAttribute('aria-label', 'Status koneksi');
                        return true;
                    };
                    if (!markConnectionIndicator()) {
                        const observer = new MutationObserver(() => {
                            if (markConnectionIndicator()) observer.disconnect();
                        });
                        observer.observe(document.documentElement, { childList: true, subtree: true });
                        window.setTimeout(() => observer.disconnect(), 10000);
                    }
                    """);
        });
    }
}
