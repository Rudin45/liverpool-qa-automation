// Pegar en DevTools Console, solo en Liverpool y en la página que estés inspeccionando.
// Lectura DOM: no navega, modifica, envía datos ni imprime valores de inputs.
console.table([...document.querySelectorAll('main button,main a,main input,main select,main [data-testid]')]
  .filter(e=>e.getClientRects().length>0)
  .slice(0,150)
  .map(e=>({tag:e.tagName,testid:e.getAttribute('data-testid'),id:e.id||null,
    aria:e.getAttribute('aria-label'),role:e.getAttribute('role'),name:e.getAttribute('name'),
    text:e.matches('button,a')?e.innerText.trim().slice(0,100):null})));
