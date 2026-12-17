/*
 * Screen code for fleet.html.
 * Every action calls FleetApi.java; the Vehicle objects live in the Java server.
 */
{
  const COLOR = { ElectricCar: '#2fd27a', Car: '#4aa3ff', Truck: '#ffb020' };

  function draw(d) {
    $('lanes').innerHTML = d.vehicles.length ? d.vehicles.map(v => {
      const pct = v.speed / 160;
      return '<div class="lane" data-reg="' + esc(v.reg) + '"><div class="meta"><span class="plate">' + esc(v.reg) + '</span><span>' + esc(v.type) + '</span>' +
        '<span>' + v.speed + ' / ' + v.max + ' km/h</span>' + (v.battery !== null ? '<span>⚡ ' + v.battery + '%</span>' : '') + '</div>' +
        '<div class="acts">' + (v.chargeable ? '<button data-a="charge">charge(60)</button>' : '') + (v.trackable ? '<button data-a="track">location()</button>' : '') + '</div>' +
        '<div class="veh" style="color:' + COLOR[v.type] + ';left:calc(12px + (100% - 120px) * ' + pct.toFixed(3) + ')"><svg><use href="#' + (v.type === 'Truck' ? 'truck' : 'car') + '"/></svg></div></div>';
    }).join('') : '<div class="empty">The depot is empty. Create a vehicle above.</div>';
  }

  function report(text) { $('report').textContent = text; }
  function compilerBox(source, compiler) {
    $('report').innerHTML = esc(source) + '\n<span class="e">' + esc(compiler) + '</span>';
  }

  document.querySelector('.depot').addEventListener('click', async e => {
    try {
      // new ElectricCar() / Car() / Truck() / Vehicle()
      const nb = e.target.closest('[data-new]');
      if (nb) {
        const res = await api('/api/fleet/new', { type: nb.dataset.new });
        if (res.compileError) compilerBox(res.source, res.compiler);
        else report('new ' + nb.dataset.new + '()  constructor order:\n' + res.trail.join('\n'));
        draw(res.data);
        return;
      }
      // Buttons on a lane
      const lb = e.target.closest('.lane button');
      if (lb) {
        const reg = lb.closest('.lane').dataset.reg;
        if (lb.dataset.a === 'charge') {
          const res = await api('/api/fleet/charge', { reg });
          report(res.text); draw(res.data);
        } else {
          report((await api('/api/fleet/locate?reg=' + encodeURIComponent(reg))).text);
        }
        return;
      }
    } catch (err) {
      report(err.message);
    }
  });

  $('acc').addEventListener('click', async () => draw(await api('/api/fleet/accelerate', {})));
  $('svc').addEventListener('click', async () => report((await api('/api/fleet/service')).text));
  $('clr').addEventListener('click', async () => { draw(await api('/api/fleet/clear', {})); report('Depot cleared.'); });

  // Class signs -> Java sends a short description
  $('tree').addEventListener('click', async e => {
    const n = e.target.closest('.node');
    if (!n) return;
    document.querySelectorAll('.node').forEach(x => x.classList.toggle('on', x === n));
    const res = await api('/api/fleet/info?name=' + n.dataset.n);
    $('info').textContent = res.text;
  });

  showBackend('.exit');
  api('/api/fleet').then(draw).catch(() => {});
}
