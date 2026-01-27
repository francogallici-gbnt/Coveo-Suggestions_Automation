Feature: Search for a specific product

  Scenario: Search for a Specific Product with a Specific Category Facet in Search Results Page
    Given the user navigates to the Atomic Search Belden page
    Then the user adds the item to the search query Category

  @run
  Scenario: Search for a Specific Product with a Specific Category Facet in Blog Page
    Given the user navigates to the Blogs page
    Then the user adds the item to the search query in Blog
