/*
 * Shared browser code. It does NOT contain the project logic:
 * it only sends requests to the Java server and shows what Java answers.
 */
const $ = id => document.getElementById(id);

/** Makes text safe to put inside HTML. */
const esc = s => String(s).replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

/**
 * Calls the Java server.
 *   api('/api/students')                    -> GET request
 *   api('/api/students/create', {usn: ...}) -> POST request with form data
 * Returns the JSON answer, or throws an Error with Java's error message.
 */
async function api(path, data) {
  const options = data
    ? { method: 'POST', headers: { 'Content-Type': 'application/x-www-form-urlencoded' }, body: new URLSearchParams(data) }
    : {};
  let res;
  try {
    res = await fetch(path, options);
  } catch (e) {
    showOffline();
    throw new Error('The Java server is not running.');
  }
  const json = await res.json();
  if (!res.ok) throw new Error(json.error || 'Request failed (' + res.status + ')');
  return json;
}

/** Shows which Java version is running the page, or a warning if the server is off. */
function showBackend(tagSelector) {
  fetch('/api/info')
    .then(r => r.json())
    .then(info => {
      const tag = document.querySelector(tagSelector);
      if (tag) tag.textContent += ' · Running on Java ' + info.java;
    })
    .catch(showOffline);
}

function showOffline() {
  if (document.getElementById('offline')) return;
  const box = document.createElement('div');
  box.id = 'offline';
  box.style.cssText = 'background:#e5484d;color:#fff;padding:14px 18px;font:600 16px/1.5 system-ui,sans-serif;text-align:center';
  box.innerHTML = 'The Java server is not running. Start it with <code>run.bat</code> (Windows) or <code>./run.sh</code> (Mac/Linux), then open <u>http://localhost:8080</u>.';
  document.body.prepend(box);
}
