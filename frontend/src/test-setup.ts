// Newer versions of Node have their own localStorage, which is empty by default and hides the one
// of the simulated browser (jsdom). The tests need the one of the browser.
const { jsdom } = globalThis as unknown as { jsdom: { window: Window } };

Object.defineProperty(globalThis, 'localStorage', {
  value: jsdom.window.localStorage,
  configurable: true,
});
