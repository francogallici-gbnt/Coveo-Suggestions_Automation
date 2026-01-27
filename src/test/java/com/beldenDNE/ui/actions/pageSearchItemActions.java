package com.beldenDNE.ui.actions;


import com.beldenDNE.config.ExcelReaderUtil;
import com.beldenDNE.ui.HeadlessChromeOptions;
import com.beldenDNE.ui.actions.componentes.SearchPage;
import com.beldenDNE.ui.pageObjectTest;
import com.microsoft.playwright.*;
import com.microsoft.playwright.junit.UsePlaywright;

import java.io.IOException;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@UsePlaywright(HeadlessChromeOptions.class)
public class pageSearchItemActions extends pageObjectTest {
    SearchPage componente = new SearchPage();


    public void goHomePage(){


        componente.homePage();
    }

    public void selectFacetCategory(){
        componente.selectFacetCategoryCable();
    }

//    public void startToTheItemSearchCategory() throws IOException {
//        String filePath = "src/test/resources/data/Inventory.xlsx";
//        String sheetName = "sce wfacetOLD";
//        List<String> productNames = ExcelReaderUtil.readProductNames(filePath, sheetName);
//        System.out.println(productNames.size());
//        int i = 0;
//        for (String productName : productNames) {
//            i++;
//                System.out.println("#" + i + " | Buscando producto: " + productName);
//
//
//
//                componente.addItemToSearch(productName);
////               componente.selectProductButton();
//                componente.selectFacetCategoryCable();
//                componente.Select2ndResult();
////               componente.viewResults();
////                closeContext();
//
////                setUpBrowser();
////                setUpBrowserContext();
////                setUpBrowserForEachTest();
//            page.navigate(
//                    "https://condor-qa.belden.com/search#",
//                    new Page.NavigateOptions()
//                            .setTimeout(60000) // 60s en lugar de 30s
//                            .setWaitUntil(WaitUntilState.DOMCONTENTLOADED) // menos exigente que "load"
//            );
//                componente.setPage(page);
//                componente.closeCookiesIfPresent();
////                componente.homePage();
//
//
//        }
//    }


    private BrowserContext initialContext;

    public void setBrowser(Browser browser) {
        this.browser = browser;
    }

    public void setInitialContext(BrowserContext ctx) {
        this.initialContext = ctx;
    }

    private Page page;

    public void setPage(Page page) {
        this.page = page;
        componente.setPage(page); // <-- esto es clave
    }


    public void startToTheItemSearchCategory() throws IOException {

        String filePath = "src/test/resources/data/Inventory.xlsx";
        String sheetName = "forSuggestions";
        List<String> productNames = ExcelReaderUtil.readProductNames(filePath, sheetName);

        if (playwright == null) {
            playwright = Playwright.create();
        }


        if (initialContext != null) {
            initialContext.close();
            initialContext = null;
        }

        int i = 0;

        for (String productName : productNames) {
            i++;

            String runId = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String harPath = "har_runs/" + runId + "/har-" + i + ".har";

            // 🔥 1) Crear browser NUEVO por sesión (CLIENT ID NUEVO para Coveo)
            Browser browserLocal = playwright.chromium().launch(
                    new BrowserType.LaunchOptions()
                            .setHeadless(false)
//                            .setChannel("chrome")
            );

            // 🔥 2) Cada sesión usa un contexto nuevo
            BrowserContext context = browserLocal.newContext(
                    new Browser.NewContextOptions()
                            .setRecordHarPath(Paths.get(harPath))
                            .setRecordHarOmitContent(true)
            );

            Page page = context.newPage();
            componente.setPage(page);





            boolean pageLoaded = false;
            int attempts = 0;

            while (!pageLoaded && attempts < 2) {
                attempts++;

                try {
                    System.out.println("🌐 Loading page (attemp " + attempts + ")...");
                    page.onRequestFinished(request -> {
                        String url = request.url();

                        if (url.contains("analytics.org.coveo.com/rest/v15/analytics/search")) {

                            String body = request.postData();

                            System.out.println("🚀 Analytics Event Found:");
                            System.out.println("URL: " + url);

                            if (body != null && body.contains("\"clientId\"")) {
                                int idx = body.indexOf("\"clientId\":\"") + "\"clientId\":\"".length();
                                String sub = body.substring(idx);
                                String clientId = sub.substring(0, sub.indexOf("\""));

                                System.out.println("🎯 Extracted Client ID: " + clientId);
                            }
                        }
                    });

                    page.navigate(
                            "https://condor-qa.belden.com/search",
                            new Page.NavigateOptions().setTimeout(20000)
                    );

                    pageLoaded = true;
                    System.out.println("✔ Loading page success");
                }
                catch (PlaywrightException e) {

                    System.out.println("⛔ Error loading page: " + e.getMessage());
                    System.out.println("🔄 Rebooting context and trying again...");

                    try { page.close(); } catch (Exception ignored) {}
                    try { context.close(); } catch (Exception ignored) {}

                    context = browserLocal.newContext(
                            new Browser.NewContextOptions()
                                    .setRecordHarPath(Paths.get(harPath))
                                    .setRecordHarOmitContent(true)
                    );

                    page = context.newPage();
                    componente.setPage(page);

                    if (attempts == 2) {
                        System.out.println("⚠ No se pudo cargar después de 2 intentos. Saltando...");
                        break;
                    }
                }

            }

            if (!pageLoaded) {
                browserLocal.close();
                continue;
            }

            // --- Página cargó correctamente ---


            componente.closeCookiesIfPresent();
            componente.addItemToSearch(productName, i);

//            componente.selectFacetCategoryCable();
            componente.Select2ndResult();


            // 🔥 3) Cerrar sesión COMPLETA
            context.close();
            browserLocal.close();   // 🔥 *ESTE cierre es lo que crea ClientIDs diferentes*
        }
    }

    public void startToTheItemSearchCategoryBlog() throws IOException {

        String filePath = "src/test/resources/data/Inventory.xlsx";
        String sheetName = "forSuggestions1000";
        List<String> productNames = ExcelReaderUtil.readProductNames(filePath, sheetName);

        if (playwright == null) {
            playwright = Playwright.create();
        }


        if (initialContext != null) {
            initialContext.close();
            initialContext = null;
        }

        int i = 0;

        for (String productName : productNames) {
            i++;

//            String runId = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
//            String harPath = "har_runs/" + runId + "/har-" + i + ".har";

            // 🔥 1) Crear browser NUEVO por sesión (CLIENT ID NUEVO para Coveo)
            Browser browserLocal = playwright.chromium().launch(
                    new BrowserType.LaunchOptions()
                            .setHeadless(true)
//                            .setChannel("chrome")
            );

            // 🔥 2) Cada sesión usa un contexto nuevo
            BrowserContext context = browserLocal.newContext(
//                    new Browser.NewContextOptions()
//                            .setRecordHarPath(Paths.get(harPath))
//                            .setRecordHarOmitContent(true)
            );

            Page page = context.newPage();
            componente.setPage(page);





            boolean pageLoaded = false;
            int attempts = 0;

            while (!pageLoaded && attempts < 2) {
                attempts++;

                try {
                    System.out.println("🌐 Intentando cargar página (intento " + attempts + ")...");
                    page.onRequestFinished(request -> {
                        String url = request.url();

                        if (url.contains("analytics.org.coveo.com/rest/v15/analytics/search")) {

                            String body = request.postData();

                            System.out.println("🚀 Analytics Event Found:");
                            //System.out.println("URL: " + url);

                            if (body != null && body.contains("\"clientId\"")) {
                                int idx = body.indexOf("\"clientId\":\"") + "\"clientId\":\"".length();
                                String sub = body.substring(idx);
                                String clientId = sub.substring(0, sub.indexOf("\""));

                                System.out.println("🎯 Extracted Client ID: " + clientId);
                            }
                        }
                    });

                    page.navigate(
                            "https://condor-qa.belden.com/blog",
                            new Page.NavigateOptions().setTimeout(20000)
                    );

                    pageLoaded = true;
                    System.out.println("✔ Page loaded successfully");
                }
                catch (PlaywrightException e) {

                    System.out.println("⛔ Error loading the page: " + e.getMessage());
                    System.out.println("🔄 Rebooting context and trying again...");

                    try { page.close(); } catch (Exception ignored) {}
                    try { context.close(); } catch (Exception ignored) {}

                    context = browserLocal.newContext(
                            new Browser.NewContextOptions()
//                                    .setRecordHarPath(Paths.get(harPath))
//                                    .setRecordHarOmitContent(true)
                    );

                    page = context.newPage();
                    componente.setPage(page);

                    if (attempts == 2) {
                        System.out.println("⚠ Can't load after 2 attempts. Skipping...");
                        break;
                    }
                }

            }

            if (!pageLoaded) {
                browserLocal.close();
                continue;
            }

            // --- Página cargó correctamente ---


            componente.closeCookiesIfPresent();
            componente.addItemToSearch(productName, i);

//            componente.selectFacetCategoryCable();
            componente.Select2ndResult();


            // 🔥 3) Cerrar sesión COMPLETA
            context.close();
            browserLocal.close();   // 🔥 *ESTE cierre es lo que crea ClientIDs diferentes*
        }
    }
}
