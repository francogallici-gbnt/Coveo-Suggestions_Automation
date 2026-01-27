package com.beldenDNE.ui.steps;

import com.beldenDNE.ui.actions.pageSearchItemActions;
import com.microsoft.playwright.*;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;

public class searchDNE_steps {

    private Playwright playwright;
    private Browser browser;
    private BrowserContext initialContext;
    private Page initialPage;

    public pageSearchItemActions searchItemActions = new pageSearchItemActions();

    @Given("the user navigates to the Atomic Search Belden page")
    public void goToThePage(){

        playwright = Playwright.create();
        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions().setHeadless(true)
        );

        // Initial Context
        initialContext = browser.newContext();
        initialPage = initialContext.newPage();

        searchItemActions.setBrowser(browser);
        searchItemActions.setInitialContext(initialContext);
        searchItemActions.setPage(initialPage);

        initialPage.navigate("https://condor-qa.belden.com/search");

        searchItemActions.goHomePage();
    }

    @Given("the user navigates to the Blogs page")
    public void goToTheBlogsPage(){

        playwright = Playwright.create();
        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions().setHeadless(true)
        );

        // Contexto inicial
        initialContext = browser.newContext();
        initialPage = initialContext.newPage();

        searchItemActions.setBrowser(browser);
        searchItemActions.setInitialContext(initialContext);
        searchItemActions.setPage(initialPage);

        initialPage.navigate("https://condor-qa.belden.com/blog");

        searchItemActions.goHomePage();
    }


    @Then("the user adds the item to the search query Category")
    public void addItemCategory() throws Exception {
        searchItemActions.startToTheItemSearchCategory();
    }

    @Then("the user adds the item to the search query in Blog")
    public void addItemCategoryBlog() throws Exception {
        searchItemActions.startToTheItemSearchCategoryBlog();
    }

   
}
