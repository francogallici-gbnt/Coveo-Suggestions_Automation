package com.beldenDNE.ui;

import com.microsoft.playwright.*;
import org.junit.jupiter.api.BeforeAll;

import java.util.Arrays;

public abstract class pageObjectTest {

    public static Playwright playwright;
    protected static Browser browser;

    @BeforeAll
    static void setUpBrowser() {
        if (playwright == null) {
            playwright = Playwright.create();

            browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions()
                            .setHeadless(false)   // 🔥 para ejecución por terminal
                            .setArgs(Arrays.asList("--no-sandbox", "--disable-extensions", "--disable-gpu"))
            );

            System.out.println(">>> BROWSER INICIADO (pageObjectTest)");
        }
    }
}





//package com.beldenDNE.ui;
//
//import com.microsoft.playwright.*;
//import org.junit.jupiter.api.AfterAll;
//import org.junit.jupiter.api.AfterEach;
//import org.junit.jupiter.api.BeforeAll;
//import org.junit.jupiter.api.BeforeEach;
//
//
//import java.nio.file.Paths;
//import java.util.Arrays;
//
//public abstract class pageObjectTest {
//
//    public static Playwright playwright;
//    protected static Browser browser;
//    public static BrowserContext browserContext;
//    protected static Page page;
//
//    @BeforeAll
//    protected static void setUpBrowser() {
//        playwright = Playwright.create();
//        browser = playwright.chromium().launch(
//                new BrowserType.LaunchOptions().setHeadless(true)
//                        .setArgs(Arrays.asList("--no-sandbox", "--disable-extensions", "--disable-gpu"))
//        );
//    }
////
////    @BeforeEach
////    protected void setUpBrowserContext() {
////        browserContext = browser.newContext();
////        page = browserContext.newPage(); // Inicializa la página aquí
////    }
//
////    protected void setUpBrowserForEachTest() {
////        int i = 0;
////        i++;
////        playwright = Playwright.create();
////        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true)
////                        .setArgs(Arrays.asList("--no-sandbox", "--disable-extensions", "--disable-gpu")));
////        browserContext = browser.newContext();
////
////
////        page = browserContext.newPage();
////    }
//
//    @AfterEach
//    public void closeContext() {
//        if (page != null) {
//            page.close(); // Cierra el page después de cada prueba
//        }
//        if (browserContext != null) {
//            browserContext.close(); // Cierra el contexto después de cada prueba
//        }
////        if (browser != null) {
////            browser.close(); // Cierra el browser después de cada prueba
////        }
////        if (playwright != null) {
////            playwright.close(); // Cierra el playwright después de cada prueba
////        }
//    }
////    void tearDownEachTest() {
////        if (browserContext != null) {
////            browserContext.close();
////        }
////        if (browser != null) {
////            browser.close();
////        }
////        if (playwright != null) {
////            playwright.close();
////        }
////    }
//
//    @AfterAll
//    static void tearDown() {
//        if (browserContext != null) {
//            browserContext.close();
//        }
//        if (browser != null) {
//            browser.close();
//        }
//        if (playwright != null) {
//            playwright.close();
//        }
//    }
//}
