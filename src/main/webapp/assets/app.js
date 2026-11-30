// HttpOnly демонстрациясы: JavaScript бұл cookie-лерді көре алмайды
document.querySelector('#jsCookies').textContent =
  'document.cookie = ' + JSON.stringify(document.cookie || '');
