/*
 * Screen code for bank.html.
 * The transfer, the exceptions and the threads all run in BankApi.java.
 * Java sends back which blocks ran and what each thread did; this file only draws it.
 */
{
  const BLOCKS = [
    ['outerTry', 'try {', ''], ['parse', 'double amt = parseAmount(text);', 'in'], ['innerTry', 'try {   // nested', 'in'],
    ['withdraw', 'transfer(a, b, amt);  // withdraw + deposit', 'in'], ['notify', 'sendNotifications(...);  // 3 threads', 'in'],
    ['innerFin', '} finally { session closed }', 'in'],
    ['c1', '} catch (InsufficientFundsException e)', ''], ['c2', '} catch (InvalidAmountException e)', ''], ['c3', '} catch (IllegalArgumentException e)', ''],
    ['outerFin', '} finally { request logged }', '']
  ];
  const VERDICT = {
    ok: 'No exception. Every catch was skipped; both finally blocks ran.',
    c1: 'Thrown and caught: InsufficientFundsException (custom, checked: withdraw() declares it with throws).',
    c2: 'Thrown and caught: InvalidAmountException (custom, unchecked: extends RuntimeException).',
    c3: 'Thrown and caught: IllegalArgumentException wrapping a NumberFormatException (chained exception).',
    uncaught: 'No catch matched, so the exception left the method. Java printed the stack trace (a real program would stop here). The finally blocks still ran.'
  };
  const fmt = n => 'Rs ' + Number(n).toLocaleString('en-IN', { minimumFractionDigits: 1, maximumFractionDigits: 2 });

  function balances(b, flash) {
    $('balA').textContent = fmt(b.A);
    $('balB').textContent = fmt(b.B);
    if (flash) ['A', 'B'].forEach(k => { $(k).classList.remove('flash'); void $(k).offsetWidth; $(k).classList.add('flash'); });
  }

  function paint(status, labels) {
    $('flow').innerHTML = BLOCKS.map(([id, text, cls]) => {
      const s = status[id] || 'skip';
      const tag = labels[id] || { run: 'ran', boom: 'throws', fin: 'always runs', skip: 'skipped' }[s];
      return '<div class="blk ' + cls + ' ' + s + '">' + esc(text) + '<em>' + esc(tag) + '</em></div>';
    }).join('');
  }

  async function request(text) {
    try {
      const res = await api('/api/bank/transfer', { amount: text, nocatch: $('nocatch').checked });
      const kind = res.result.kind;
      paint(res.status, res.labels);
      balances(res.balances, kind === 'ok');
      let html = res.console.map(esc).join('\n');
      if (kind === 'uncaught') html += '\n<span class="e">' + esc(res.result.trace) + '</span>';
      $('console').innerHTML = html;
      $('verdict').textContent = VERDICT[kind];
      if (res.result.threads) replay(res.result.threads);
    } catch (err) {
      $('console').textContent = err.message;
    }
  }

  /* Draws the real thread timeline Java recorded, slowed down 3x so it can be watched. */
  const SLOW = 3;
  function replay(t) {
    const total = Math.max(t.total, 1);
    $('tl').innerHTML = t.rows.map((r, i) =>
      '<div class="trow"><div class="tname">' + esc(r.name) + '<small>' + esc(r.info) + '</small></div>' +
      '<div class="track" id="tr' + i + '"></div><div class="st" id="st' + i + '">NEW</div></div>').join('') +
      '<pre class="term" id="states"></pre>';
    $('phone').innerHTML = '';
    const index = name => t.rows.findIndex(r => r.name === name);
    const t0 = performance.now();

    t.segments.forEach(s => setTimeout(() => {
      const bar = document.createElement('span');
      bar.className = 'seg ' + (s.kind === 'run' ? 'r' : s.kind === 'sleep' ? 'w' : 'm');
      bar.style.left = (s.from / total * 100) + '%';
      bar.style.width = Math.max(1, (s.to - s.from) / total * 100) + '%';
      $('tr' + index(s.who)).appendChild(bar);
    }, s.from * SLOW));

    t.messages.forEach(m => setTimeout(() => {
      const d = document.createElement('div');
      d.className = 'toast';
      d.innerHTML = '<b>' + esc(m.who) + '</b> · ' + esc(m.text);
      $('phone').prepend(d);
    }, m.at * SLOW));

    // State badges, worked out from the recorded segments at each moment
    function stateAt(name, ms, isRequest) {
      const mine = t.segments.filter(s => s.who === name);
      if (isRequest) return mine.some(s => s.kind === 'wait' && ms >= s.from && ms < s.to) ? 'WAITING' : 'RUNNABLE';
      if (!mine.length || ms < Math.min(...mine.map(s => s.from))) return 'NEW';
      if (ms >= Math.max(...mine.map(s => s.to))) return 'TERMINATED';
      return mine.some(s => s.kind === 'sleep' && ms >= s.from && ms < s.to) ? 'TIMED_WAITING' : 'RUNNABLE';
    }
    (function tick() {
      const ms = (performance.now() - t0) / SLOW;
      t.rows.forEach((r, i) => { $('st' + i).textContent = stateAt(r.name, Math.min(ms, total), i === 0); });
      if (ms < total) requestAnimationFrame(tick);
      else $('states').textContent = t.states.join('\n');
    })();
  }

  $('tf').addEventListener('submit', e => { e.preventDefault(); request($('amt').value); });
  document.querySelector('.chips').addEventListener('click', e => {
    const b = e.target.closest('[data-v]');
    if (b) { $('amt').value = b.dataset.v; request(b.dataset.v); }
  });
  $('aio').addEventListener('click', async () => { $('console').textContent = (await api('/api/bank/builtin', { kind: 'aio' })).text; });
  $('div0').addEventListener('click', async () => { $('console').textContent = (await api('/api/bank/builtin', { kind: 'div0' })).text; });
  $('reset').addEventListener('click', async () => balances(await api('/api/bank/reset', {}), true));

  paint({}, {});
  $('tl').innerHTML = '<p class="small">Make a successful transfer to start the threads.</p>';
  showBackend('header .tag');
  api('/api/bank').then(b => balances(b)).catch(() => {});
}
