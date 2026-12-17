/*
 * Screen code for students.html.
 * Every action calls StudentApi.java; the Student objects live in the Java server.
 */
{
  let data = null;            // last list received from Java
  let selected = [];          // object numbers picked for "compare"
  let mode = 4;               // which constructor: 4 or 2 arguments

  function draw(d) {
    data = d;
    $('count').textContent = d.count;
    selected = selected.filter(no => d.students.some(s => s.no === no));
    $('cards').innerHTML = d.students.length ? d.students.map(s =>
      '<article class="idc' + (selected.includes(s.no) ? ' sel' : '') + '" data-no="' + s.no + '">' +
        '<header><span>Object #' + s.no + '</span><span>AMC · ' + esc(s.branch) + '</span></header>' +
        '<div class="refs">' + s.refs.map(n => '<i>' + esc(n) + '</i>').join('') + '</div>' +
        '<div class="body"><div class="av">' + esc(s.name.charAt(0).toUpperCase()) + '</div><div><strong>' + esc(s.name) + '</strong>' +
        '<dl><dt>USN</dt><dd>' + esc(s.usn) + '</dd><dt>Phone</dt><dd>' + esc(s.phone) + '</dd>' +
        '<dt>Marks</dt><dd>' + s.marks.join(', ') + '</dd><dt>Avg</dt><dd>' + s.avg.toFixed(1) + '</dd></dl></div></div>' +
        '<div class="acts"><button data-a="sel">Select</button><button data-a="phone">setPhone()</button><button data-a="rec">total(0)</button>' +
        '<button data-a="ref">Student ref = this</button><button data-a="del">= null</button></div></article>'
    ).join('') : '<p class="small">No objects left. Create a new one with the form.</p>';
  }

  function say(text, isError) {
    $('rep').textContent = text;
    $('rep').style.color = isError ? '#ff9b9b' : '';
  }

  // Constructor switch
  document.querySelector('.seg').addEventListener('click', e => {
    const b = e.target.closest('button');
    if (!b) return;
    mode = +b.dataset.k;
    document.querySelectorAll('.seg button').forEach(x => x.classList.toggle('on', x === b));
    document.querySelectorAll('.four').forEach(f => f.hidden = mode === 2);
  });

  // Create object -> POST /api/students/create
  $('form').addEventListener('submit', async e => {
    e.preventDefault();
    try {
      const res = await api('/api/students/create', {
        mode, usn: $('usn').value, name: $('nm').value, branch: $('br').value, phone: $('ph').value,
        m1: $('k1').value, m2: $('k2').value, m3: $('k3').value
      });
      $('err').textContent = '';
      draw(res.data);
      say(res.message);
      e.target.reset();
      $('usn').focus();
    } catch (err) {
      $('err').textContent = err.message;
    }
  });

  // Buttons on each card
  $('cards').addEventListener('click', async e => {
    const b = e.target.closest('button[data-a]');
    if (!b) return;
    const card = b.closest('.idc'), no = +card.dataset.no, a = b.dataset.a;
    try {
      if (a === 'sel') {
        selected = selected.includes(no) ? selected.filter(x => x !== no) : selected.concat(no).slice(-2);
        draw(data);
        if (selected.length === 2) {
          const res = await api('/api/students/compare?a=' + selected[0] + '&b=' + selected[1]);
          $('cmp').textContent = res.text;
        } else {
          $('cmp').textContent = selected.length ? 'Select one more…' : 'Select two students…';
        }
      } else if (a === 'phone') {
        const res = await api('/api/students/phone', { no });
        draw(res.data); say(res.message);
      } else if (a === 'rec') {
        const res = await api('/api/students/recursion?no=' + no);
        say('Recursion for ' + res.name + ':\n' + res.steps.join('\n') + '\nResult: ' + res.total);
      } else if (a === 'ref') {
        const res = await api('/api/students/ref', { no });
        draw(res.data); say(res.message);
      } else if (a === 'del') {
        card.classList.add('gone');
        const res = await api('/api/students/delete', { no });
        setTimeout(() => { draw(res.data); say(res.message); }, 450);
      }
    } catch (err) {
      say(err.message, true);
    }
  });

  // Report cards -> inner class ReportCard in Java
  $('report').addEventListener('click', async () => {
    try { say((await api('/api/students/report')).text); } catch (err) { say(err.message, true); }
  });

  showBackend('header .tag');
  api('/api/students').then(draw).catch(() => {});
}
