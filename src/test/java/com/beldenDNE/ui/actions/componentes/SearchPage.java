package com.beldenDNE.ui.actions.componentes;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.WaitForSelectorState;


import java.util.Random;
import java.util.regex.Pattern;


public class SearchPage {
    private Page page;


    public void setPage(Page page) {
        this.page = page;

    }
//
//    public void homePage() {
//        page.locator("//h1[@class='hero__title hero__title--secondary']").waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
//        page.locator("//div[@class='hero__slide__content__info__buttons']").waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
//    }

    public void closeCookiesIfPresent() {
        // 1) Scope al banner principal y filtrar por el botón de Cerrar (X)
        Locator closeBtn = page.locator("#onetrust-banner-sdk button.onetrust-close-btn-handler[aria-label='Close']");

        // 2) Fallback: excluir el "Save Settings" (que también tiene onetrust-close-btn-handler)
        if (closeBtn.count() == 0) {
            closeBtn = page.locator("button.onetrust-close-btn-handler[aria-label='Close']:not(.save-preference-btn-handler)");
        }

        // 3) Si aún no aparece, último intento genérico dentro del banner
        if (closeBtn.count() == 0) {
            closeBtn = page.locator("#onetrust-banner-sdk button.onetrust-close-btn-handler:not(.save-preference-btn-handler)");
        }

        // Espera corta y click si existe (sin romper si no aparece)
        try {
            closeBtn.first().waitFor(new Locator.WaitForOptions()
                    .setState(WaitForSelectorState.VISIBLE)
                    .setTimeout(3000));
            if (closeBtn.count() > 0) {
                closeBtn.first().click();
            }
        } catch (Exception ignore) {
            // Si no apareció en 3s, seguimos sin bloquear el flujo
        }
    }

    public void homePage() {
        closeCookiesIfPresent();
    // Esperar a que cargue y a que el search nuevo esté visible
//    page.waitForLoadState();
//    page.locator("atomic-search-box textarea[placeholder='Search']")
//            .waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));

}

    public void selectFacetCategoryCable() {

        Locator productCategoryButton = page.locator("button[aria-label*='Product Category']").first();

        try {
            productCategoryButton.waitFor(new Locator.WaitForOptions()
                    .setState(WaitForSelectorState.VISIBLE)
                    .setTimeout(5000));

        } catch (Exception e) {
            System.out.println("⚠️ Could not find the Product Category facet button. Trying to refresh the page...");

            // Refrescar la página
            page.reload();
            page.waitForTimeout(800); // pequeña espera para re-render

            // Reintentar localizar el botón
            productCategoryButton = page.locator("button[aria-label*='Product Category']").first();

            try {
                productCategoryButton.waitFor(new Locator.WaitForOptions()
                        .setState(WaitForSelectorState.VISIBLE)
                        .setTimeout(5000));

            } catch (Exception ex) {
                System.out.println("❌ After refresh, still could not find the Product Category facet button. Skipping...");
                return;  // No vale la pena seguir sin el facet
            }
        }

        String expanded = productCategoryButton.getAttribute("aria-expanded");

        if (!"true".equals(expanded)) {
            System.out.println("📂➡️ Facet 'Product Category' is colapsed. Expanding...");
            productCategoryButton.click();
            page.waitForTimeout(200); // le da tiempo a expandir
        } else {
            System.out.println("📂➡ Facet 'Product Category' is already expanded.");
        }

        // Seleccionar el checkbox exacto "Cable"
        Locator cableCheckbox = page.getByRole(
                AriaRole.CHECKBOX,
                new Page.GetByRoleOptions().setName(
                        Pattern.compile("^Inclusion filter on Cable;")
                )
        );

        try {
            cableCheckbox.first().click();
            System.out.println("✔ 'Cable' selected");
        } catch (Exception e) {
            System.out.println("❌ Not able to select 'Cable': " + e.getMessage());
        }
    }


    public void addItemToSearch(String item, int index) {


     //   try {

            // NUEVO: caja de búsqueda (Atomic/Coveo) como textarea con placeholder="Search"
            Locator box = page.locator("atomic-search-box [redirection-url='/search#tab=blogs']");
            //Locator box = page.locator("atomic-search-box >> textarea[part='textarea']");


            if (box.count() == 0) {
                // Fallback por si cambia un poco el DOM (aria-controls típico de Atomic)
                box = page.locator("textarea[placeholder='Search all blogs entries'][aria-controls*='atomic-search-box']");
            }

            box.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(12000));
            box.first().click();
            box.first().fill(item);

            System.out.println("#" + index + " | Keyword searched: " + item);
            // En esta UI suele bastar Enter
            page.keyboard().press("Enter");
            page.waitForLoadState(LoadState.DOMCONTENTLOADED);

    }




public void Select2ndResult() {

    // Toma todos los links de resultados
//    Locator results = page.locator("div > div > atomic-result");
    Locator results = page.locator("atomic-result:visible a:visible");


    try {
        results.first().waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(15000));
    } catch (TimeoutError e) {
        System.out.println("❌ No search results showed to selection.");

    }
    int total = results.count();
    if (total == 0) {
        System.out.println("❌ No results after wait.");
        return;
    }

    // Genera un índice aleatorio
    int randomIndex = new Random().nextInt(total);

    Locator randomResult = results.nth(randomIndex);

    System.out.println("🎲 Selecting random result #" + (randomIndex + 1)
            + " of " + total);

    try {
        randomResult.click();
        System.out.println("✔ Randomly search result selected correctly.");
    } catch (Exception e) {
        System.out.println("❌ Error selecting random result. Details: " + e.getMessage());
        System.out.println("🔄 Trying again with another index...");

        // Reintento simple con otro índice
        if (total > 1) {
            int retryIndex = (randomIndex + 1) % total;
            results.nth(retryIndex).click();
            System.out.println("✔ Second successful attempt with result #" + (retryIndex + 1));
        }
    }
}
}