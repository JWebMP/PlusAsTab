import test from 'node:test';
import assert from 'node:assert/strict';

const { openFixture, assertCleanLoad, closeBrowser } = await import(process.env.JWEBMP_BROWSER_HARNESS);
const dir = process.env.PLUGIN_DIR;

test.after(closeBrowser);

const active = (f) => f.page.evaluate(() => document.activeElement && document.activeElement.id);
async function focus(f, id) { await f.page.locator('#' + id).focus(); assert.equal(await active(f), id); }
async function press(f, key) { await f.page.keyboard.press(key); }

test('Enter moves focus to the next enabled field, skipping the disabled one; Shift+Enter moves back', async () => {
  const f = await openFixture(dir, 'plusastab-enter');
  try {
    assertCleanLoad(f);
    await focus(f, 'a');
    await press(f, 'Enter');
    assert.equal(await active(f), 'b');
    await press(f, 'Enter');
    assert.equal(await active(f), 'skip', 'the disabled #dis is passed over');
    await focus(f, 'b');
    await press(f, 'Shift+Enter');
    assert.equal(await active(f), 'a', 'Shift reverses the direction');
    assert.deepEqual(f.pageErrors, []);
  } finally { await f.close(); }
});

test('the key is consumed: default prevented and nothing typed', async () => {
  const f = await openFixture(dir, 'plusastab-enter');
  try {
    assertCleanLoad(f);
    await f.page.evaluate(() => { window.__prevented = []; document.addEventListener('keydown', (e) => window.__prevented.push(e.defaultPrevented), false); });
    await focus(f, 'a');
    await press(f, 'Enter');
    // the plugin handler runs on document in the bubble phase before this listener (registered later); it stops propagation, so a later listener on the document is skipped
    assert.deepEqual(await f.page.evaluate(() => window.__prevented), [], 'stopImmediatePropagation keeps the event from later handlers');
    assert.equal(await f.page.locator('#a').inputValue(), '');
  } finally { await f.close(); }
});

test('opt-out: a field with data-plus-as-tab=false and a field inside an opted-out container keep their own Enter', async () => {
  const f = await openFixture(dir, 'plusastab-enter');
  try {
    assertCleanLoad(f);
    await focus(f, 'skip');
    await press(f, 'Enter');
    assert.equal(await active(f), 'skip', 'opted-out field: Enter does nothing here');
    await focus(f, 'inside');
    await press(f, 'Enter');
    assert.equal(await active(f), 'inside', 'opted-out ancestor wins over the opted-in body');
    // the real Tab key still works in both
    await press(f, 'Tab');
    assert.equal(await active(f), 'c');
    // and the opted-out field can be tabbed into by the previous field
    await focus(f, 'b');
    await press(f, 'Enter');
    assert.equal(await active(f), 'skip');
  } finally { await f.close(); }
});

test('modifier keys leave Enter alone', async () => {
  const f = await openFixture(dir, 'plusastab-enter');
  try {
    assertCleanLoad(f);
    for (const combo of ['Control+Enter', 'Alt+Enter']) {
      await focus(f, 'a');
      await press(f, combo);
      assert.equal(await active(f), 'a', combo + ' must not be treated as tab');
    }
    await focus(f, 'a');
    await press(f, 'Space');
    await press(f, 'x');
    assert.equal(await f.page.locator('#a').inputValue(), ' x', 'other keys type normally');
    assert.deepEqual(f.pageErrors, []);
  } finally { await f.close(); }
});

test('text area and check box also move on Enter, so no new line can be typed in the text area', async () => {
  const f = await openFixture(dir, 'plusastab-enter');
  try {
    assertCleanLoad(f);
    await focus(f, 'c');
    await press(f, 'Enter');
    assert.equal(await active(f), 'area');
    await press(f, 'Enter');
    assert.equal(await active(f), 'chk');
    assert.equal(await f.page.locator('#area').inputValue(), '', 'Enter did not insert a line break');
    await press(f, 'Enter');
    assert.equal(await active(f), 'go');
  } finally { await f.close(); }
});

test('Enter on a button tabs away instead of clicking it, wraps from the last control to the first, and Space still clicks', async () => {
  const f = await openFixture(dir, 'plusastab-enter');
  try {
    assertCleanLoad(f);
    await focus(f, 'go');
    await press(f, 'Enter');
    assert.equal(await active(f), 'last');
    assert.equal(await f.page.evaluate(() => window.__clicks), undefined, 'Enter did not click the button');
    await press(f, 'Enter');
    assert.equal(await active(f), 'a', 'after the last control focus wraps around');
    await focus(f, 'go');
    await press(f, 'Space');
    assert.equal(await f.page.evaluate(() => window.__clicks), 1, 'Space is not taken over');
  } finally { await f.close(); }
});

test('repeating the feature script does not make Enter move twice', async () => {
  const f = await openFixture(dir, 'plusastab-enter');
  try {
    assertCleanLoad(f);
    await f.page.evaluate(() => { JoelPurra.PlusAsTab.setOptions({ key: 13 }); JoelPurra.PlusAsTab.plusAsTab($('body')); JoelPurra.PlusAsTab.setOptions({ key: 13 }); JoelPurra.PlusAsTab.plusAsTab($('body')); });
    await focus(f, 'a');
    await press(f, 'Enter');
    assert.equal(await active(f), 'b');
  } finally { await f.close(); }
});

test('a key configured through the feature replaces Enter: numpad plus advances, Enter does not', async () => {
  const f = await openFixture(dir, 'plusastab-numpad');
  try {
    assertCleanLoad(f);
    await focus(f, 'a');
    await press(f, 'Enter');
    assert.equal(await active(f), 'a', 'Enter is no longer the tab key');
    await press(f, 'NumpadAdd');
    assert.equal(await active(f), 'b');
    assert.equal(await f.page.locator('#a').inputValue(), '', 'the plus was not typed');
  } finally { await f.close(); }
});

test('any key code can be configured: F2 advances', async () => {
  const f = await openFixture(dir, 'plusastab-f2');
  try {
    assertCleanLoad(f);
    await focus(f, 'a');
    await press(f, 'F2');
    assert.equal(await active(f), 'b');
    await press(f, 'Enter');
    assert.equal(await active(f), 'b');
  } finally { await f.close(); }
});

test('without the feature the script keeps its own default (numpad plus), not the Enter key the feature defaults to', async () => {
  const f = await openFixture(dir, 'plusastab-nofeature');
  try {
    assertCleanLoad(f);
    await focus(f, 'a');
    await press(f, 'Enter');
    assert.equal(await active(f), 'a');
    await press(f, 'NumpadAdd');
    assert.equal(await active(f), 'b', 'the page configurator alone marks the body, so the script default key works');
  } finally { await f.close(); }
});

test('teardown: switching the body off or removing the handler stops the emulation', async () => {
  const f = await openFixture(dir, 'plusastab-enter');
  try {
    assertCleanLoad(f);
    await f.page.evaluate(() => document.body.setAttribute('data-plus-as-tab', 'false'));
    await focus(f, 'a');
    await press(f, 'Enter');
    assert.equal(await active(f), 'a', 'body opted out');
    await f.page.evaluate(() => { document.body.setAttribute('data-plus-as-tab', 'true'); });
    await press(f, 'Enter');
    assert.equal(await active(f), 'b');
    await f.page.evaluate(() => $(document).off('keydown.PlusAsTab'));
    await press(f, 'Enter');
    assert.equal(await active(f), 'b', 'handler removed');
    // the programmatic switch writes the attribute that the script reads
    await f.page.evaluate(() => { $('#c').plusAsTab(false); });
    assert.equal(await f.page.locator('#c').getAttribute('data-plus-as-tab'), 'false');
    assert.deepEqual(f.pageErrors, []);
  } finally { await f.close(); }
});

test('without plusastab.js the page script fails loudly (regression guard)', async () => {
  const f = await openFixture(dir, 'plusastab-enter', {
    extraRoutes: { '/node_modules/plusastab/src/plusastab.joelpurra.js': (req, res) => { res.writeHead(404); res.end('gone'); return true; } },
  });
  try {
    assert.ok(f.pageErrors.some((e) => /setOptions|JoelPurra/.test(e)), JSON.stringify(f.pageErrors));
  } finally { await f.close(); }
});

test('without jquery-emulatetab the first emulated tab fails loudly (regression guard for the second script)', async () => {
  const f = await openFixture(dir, 'plusastab-enter', {
    extraRoutes: { '/node_modules/jquery-emulatetab/src/emulatetab.joelpurra.js': (req, res) => { res.writeHead(404); res.end('gone'); return true; } },
  });
  try {
    await focus(f, 'a');
    await press(f, 'Enter');
    assert.ok(f.pageErrors.some((e) => /emulateTab/.test(e)), JSON.stringify(f.pageErrors));
  } finally { await f.close(); }
});

test('plusastab calls jQuery.isArray, which jQuery 4 removed: every other key press needs jQuery Migrate', async () => {
  const f = await openFixture(dir, 'plusastab-enter');
  try {
    assertCleanLoad(f);
    await focus(f, 'a');
    await press(f, 'x');
    assert.ok(f.consoleMessages.some((m) => /JQMIGRATE: jQuery\.isArray\(\) is removed/.test(m)), 'Migrate supplies the removed API: ' + JSON.stringify(f.consoleMessages));
    assert.deepEqual(f.pageErrors, []);
  } finally { await f.close(); }
  const g = await openFixture(dir, 'plusastab-enter', {
    extraRoutes: { '/node_modules/jquery-migrate/dist/jquery-migrate.js': (req, res) => { res.writeHead(200, { 'content-type': 'text/javascript' }); res.end(''); return true; } },
  });
  try {
    await focus(g, 'a');
    await press(g, 'x');
    assert.ok(g.pageErrors.some((e) => /isArray/.test(e)), 'without Migrate typing any other key throws: ' + JSON.stringify(g.pageErrors));
  } finally { await g.close(); }
});
