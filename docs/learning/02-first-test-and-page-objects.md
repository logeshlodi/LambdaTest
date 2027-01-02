# Chapter 2: first test and page objects (roadmap steps 5 to 7b, lesson 7)

## About this chapter

- **Read time:** 30 minutes
- **Level:** Beginner
- **You need first:** [Chapter 1](01-setup-and-settings.md)
- **By the end you can:** read the assignment script, choose a good locator, move a slider, and turn a
  long script into page objects

## The big picture

```mermaid
flowchart LR
  A[Lesson 1: one long script<br/>step 5] --> B[Locators: find elements]
  B --> C[Mouse and keys<br/>step 6: the slider]
  C --> D[Lesson 2: page objects<br/>step 7]
  D --> E[PageFactory<br/>step 7b]
  D --> F[Lesson 7: every common control]
  D --> W[Worked example:<br/>ScoreboardPage]
```

## Idea: the first script (step 5)

### What it is

[`PlaygroundScriptTest`](../../src/test/java/io/github/logeshlodi/lambdatest/lesson01_script/PlaygroundScriptTest.java)
is the LambdaTest Selenium 101 assignment as one test: fill the Simple Form, move a slider to 95, and
submit the Input Form. Every step is written out in one method, `runAssignment()`.

### Why we need it

You first learn what Selenium can do by seeing every click in order, with nothing hidden in helper classes.

### Cricket comparison

A net session where one batter faces every kind of ball: a yorker, a bouncer, a slower ball. It is not a
match, but it shows every shot you will need later.

### In this repository

`./mvnw test` runs it four times in parallel, once per browser and platform pair in
[`suites/certification.xml`](../../suites/certification.xml). On your laptop all four use your own browser.
Add `-Dheadless=false` (already the default) to watch.

### Common mistake

Keeping this style for a real project. A 150-line test method is hard to read and breaks in many places
when one page changes. Lesson 2 fixes that.

## Idea: locators (step 5)

### What it is

A locator tells Selenium how to find one element: `By.id("showInput")`, `By.name("name")`,
`By.cssSelector("input#user-message")`, `By.linkText("Simple Form Demo")` or an XPath.

### Why we need it

Selenium cannot click "the blue button on the right". It needs an exact, repeatable address.

### Cricket comparison

Fielding positions. "Deep mid-wicket" tells a fielder exactly where to stand. "Somewhere over there"
does not. A good locator is a named fielding position.

### In this repository

- Lesson 1 uses `By.id`, `By.name`, `By.linkText`, `By.cssSelector` and one XPath that finds the slider
  by the output next to it (`//output[@id='rangeSuccess']/preceding-sibling::input[@type='range']`).
- The worked example's [`ScoreboardPage`](../../src/main/java/io/github/logeshlodi/lambdatest/pages/ScoreboardPage.java)
  uses `data-testid` attributes that exist only for tests.

Choose in this order: an id or a test id, then a name, then a short CSS selector, then XPath when you must
walk from one element to another.

### Common mistake

Copying the long absolute XPath that the browser offers (`/html/body/div[2]/div/input[3]`). It breaks as
soon as anyone adds a box to the page.

## Idea: mouse actions and keys (step 6)

### What it is

The `Actions` class does what a mouse and keyboard do: drag, hover, right click, hold a key.
`sendKeys(Keys.ARROW_RIGHT)` presses one key on an element.

### Why we need it

Some controls, such as sliders, do not take typed text. You have to drag them, like a person does.

### Cricket comparison

Setting a field by hand signals. The captain does not shout "move 3 metres". The captain waves the fielder roughly
into place, then adjusts with small steps. The slider code does the same: one drag, then arrow keys.

### In this repository

[`SliderPage.moveTo(95)`](../../src/main/java/io/github/logeshlodi/lambdatest/pages/SliderPage.java) drags to
about the right place with `dragAndDropBy`, then presses the arrow keys until the output shows exactly 95.
Lesson 7's [`MouseActionsTest`](../../src/test/java/io/github/logeshlodi/lambdatest/lesson07_controls/MouseActionsTest.java)
and [`KeyboardTest`](../../src/test/java/io/github/logeshlodi/lambdatest/lesson07_controls/KeyboardTest.java)
show more.

### Common mistake

Dragging by a fixed number of pixels and expecting an exact value. The result changes with the browser and
the window width. Finish with keys, and check the value the page shows.

## Idea: the Page Object Model (step 7)

### What it is

A **page object** is one class per page. It holds the page's locators and offers actions in plain words,
such as `enterMessage` and `show`. The test calls those actions and checks the results.
[`BasePage`](../../src/main/java/io/github/logeshlodi/lambdatest/pages/BasePage.java) gives every page
object the driver and one explicit wait.

### Why we need it

When the page's HTML changes, only one class changes, not every test. And the test reads like the test
case written by a person.

### Cricket comparison

The team's scorer. Players do not write in the scorebook themselves; they tell the scorer "four runs" and
the scorer knows which box to fill. The page object is the scorer; the test is the player.

### In this repository

- [`SimpleFormPage`](../../src/main/java/io/github/logeshlodi/lambdatest/pages/SimpleFormPage.java),
  [`InputFormPage`](../../src/main/java/io/github/logeshlodi/lambdatest/pages/InputFormPage.java) and
  [`SliderPage`](../../src/main/java/io/github/logeshlodi/lambdatest/pages/SliderPage.java).
- [`PlaygroundPageObjectTest`](../../src/test/java/io/github/logeshlodi/lambdatest/lesson02_page_objects/PlaygroundPageObjectTest.java)
  is lesson 1 again, in three short tests.
- Each action returns the page, so calls chain: this is a **fluent API**.
- Run it: `./mvnw test -Dsuite=suites/lessons.xml`.

### Common mistake

Putting assertions inside the page object. Then every test checks the same thing. Let the page object
report what it sees and let the test decide what is right.

## Idea: PageFactory and `@FindBy` (step 7b)

### What it is

**PageFactory** is Selenium's older way to write page objects. Fields are marked `@FindBy(id = "showInput")`
and `PageFactory.initElements` fills them.

### Why we need it

Many company frameworks still use it, so you should be able to read it and explain how it differs.

### Cricket comparison

A printed team sheet handed in before the match versus a captain calling the next batter in. `@FindBy`
fields look printed in advance, but each one is really looked up when you use it, like the captain calling.

### In this repository

[`SimpleFormFactoryPage`](../../src/main/java/io/github/logeshlodi/lambdatest/pages/SimpleFormFactoryPage.java)
and [`PlaygroundPageFactoryTest`](../../src/test/java/io/github/logeshlodi/lambdatest/lesson02_page_objects/PlaygroundPageFactoryTest.java).
The class comment explains why the original version's `static` fields broke parallel runs.

### Common mistake

Keeping `@FindBy` elements in `static` fields. Two tests running at once then share one element from one
browser, and both fail in strange ways.

## Idea: every common control (lesson 7)

### What it is

[`lesson07_controls`](../../src/test/java/io/github/logeshlodi/lambdatest/lesson07_controls) has one test class
per kind of control: drop-downs, check boxes, alerts, frames, windows, shadow DOM, tables, file upload and more.

### Why we need it

Real applications use all of them, and each has its own trick, such as switching into a frame or accepting
an alert.

### Cricket comparison

A fielding drill that covers every position: slip catches, boundary throws, run-outs at the stumps. Match day
only uses some, but you practise them all.

### In this repository

- Local copies, no internet: `./mvnw test -Dsuite=suites/controls.xml -Dcontrols.site=local`.
- [`ControlsSite`](../../src/test/java/io/github/logeshlodi/lambdatest/support/ControlsSite.java) picks the live
  page or its local copy.

### Common mistake

Trying to click inside a frame without `switchTo().frame(...)` first. Selenium only sees the page you switched to.

## Try it yourself

1. Open [`SimpleFormPage`](../../src/main/java/io/github/logeshlodi/lambdatest/pages/SimpleFormPage.java) and
   rewrite one `By.id` locator as a CSS selector (`#showInput`). Run `./mvnw test -Dsuite=suites/lessons.xml`:
   it should still pass.
2. Compare the Simple Form part of `PlaygroundScriptTest` with `PlaygroundPageObjectTest.simpleFormShowsTheMessage`.
   Count the lines in each.
3. Run one lesson 7 class from your IDE (right-click, Run as TestNG test) with `-Dcontrols.site=local`.

## Quiz

1. Which locator should you try first?
   <details><summary>Answer</summary>An id or a test id such as <code>data-testid</code>: short, unique and not tied to the page's layout.</details>
2. Why does `SliderPage.moveTo` press arrow keys after dragging?
   <details><summary>Answer</summary>Where a drag lands depends on the browser and window width. Keys move the slider one step at a time until it shows exactly the value wanted.</details>
3. What does a page object hold, and what does it not hold?
   <details><summary>Answer</summary>It holds the locators and the actions for one page. It does not hold assertions: the test decides what to check.</details>
4. What went wrong with the original PageFactory page objects?
   <details><summary>Answer</summary>Their elements were in <code>static</code> fields, so tests running in parallel shared one element from one browser.</details>

## Summary

- Lesson 1 shows every step in one place; lesson 2 splits it into page objects.
- Prefer ids and test ids; keep XPath for walking between elements.
- Sliders: drag near, then arrow keys.
- Page objects hold locators and actions; tests hold checks.
- Lesson 7 has one example per common control, on local copies too.

## Next

[Chapter 3: waits, checks and data](03-waits-checks-and-data.md). Interview questions are in
[interview prep section 1](../interview-prep.md#1-selenium-webdriver-basics) and
[section 4](../interview-prep.md#4-page-object-model-and-design-patterns).
