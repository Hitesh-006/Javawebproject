/*
 * Screen code for quiz.html.
 * The questions, the answer checking, the score and the grade all come from QuizApi.java.
 */
{
  let state = null;          // last answer from Java
  let lastChoice = null;     // the option button pressed, to colour it
  let baseSeconds = 0, baseTime = Date.now();

  function draw(s) {
    state = s;
    baseSeconds = s.seconds; baseTime = Date.now();
    $('lamps').innerHTML = s.lamps.map(l => '<span class="lamp ' + l + '"></span>').join('');
    $('score').textContent = s.score + ' / ' + s.maxScore;
    $('stats').textContent = 'Correct ' + s.right + ' · Skipped ' + s.skipped;
    $('fb').textContent = s.message || '';

    if (s.result) {                                   // quiz finished: show the result table
      const status = s.result.find(r => r.name === 'Status').value;
      $('qnum').textContent = 'Result';
      $('qtext').textContent = status === 'PASS' ? 'You passed!' : 'Not this time. Try again!';
      $('opts').innerHTML = '<div class="res" style="grid-column:1/-1"><table>' +
        s.result.map(r => '<tr><td>' + esc(r.name) + '</td><td>' + esc(r.value) + '</td></tr>').join('') + '</table></div>';
      $('skip').hidden = true; $('quit').hidden = true;
      $('next').hidden = false; $('next').textContent = 'Play again';
      return;
    }

    const q = s.question;
    $('qnum').textContent = 'Question ' + q.number + ' of ' + s.total;
    $('qtext').textContent = q.text;
    $('opts').innerHTML = q.options.map(o => {
      let cls = 'opt';
      if (q.answered && o.label === q.correctAnswer) cls += ' right';
      else if (q.answered && o.label === lastChoice) cls += ' wrong';
      return '<button class="' + cls + '" data-c="' + o.label + '"' + (q.answered ? ' disabled' : '') + '><b>' + o.label + '</b><span>' + esc(o.text) + '</span></button>';
    }).join('');
    $('skip').hidden = q.answered; $('quit').hidden = q.answered;
    $('next').hidden = !q.answered;
    $('next').textContent = q.number === s.total ? 'See result' : 'Next question';
    if (q.answered) $('next').focus();
  }

  async function send(choice) {
    lastChoice = choice;
    try { draw(await api('/api/quiz/answer', { choice })); } catch (e) { $('fb').textContent = e.message; }
  }

  $('opts').addEventListener('click', e => { const b = e.target.closest('.opt'); if (b && !b.disabled) send(b.dataset.c); });
  $('skip').addEventListener('click', () => send('S'));
  $('quit').addEventListener('click', () => send('Q'));
  $('next').addEventListener('click', async () => {
    lastChoice = null;
    draw(await api(state && state.result ? '/api/quiz/restart' : '/api/quiz/next', {}));
  });

  // Keyboard: any single letter is sent to Java, which decides if it is valid
  document.addEventListener('keydown', e => {
    if (e.ctrlKey || e.metaKey || e.altKey || e.key.length !== 1 || !state || state.result) return;
    if (state.question && state.question.answered) return;
    send(e.key.toUpperCase());
  });

  setInterval(() => {
    if (state && !state.result) $('timer').textContent = (baseSeconds + Math.floor((Date.now() - baseTime) / 1000)) + ' s';
  }, 500);

  showBackend('header .tag');
  api('/api/quiz/restart', {}).then(draw).catch(() => {});
}
