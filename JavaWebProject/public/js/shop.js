/*
 * Screen code for shop.html.
 * Products, cart, totals and orders all live in ShopApi.java; this file only draws them.
 */
{
  let filter = '';            // current category name, '' = all
  const money = n => 'Rs ' + Number(n).toLocaleString('en-IN', { maximumFractionDigits: 0 });

  function draw(s) {
    filter = s.filter || '';
    $('cats').innerHTML = '<button class="chip' + (filter ? '' : ' on') + '" data-c="">All</button>' +
      s.categories.map(c => '<button class="chip' + (filter === c.name ? ' on' : '') + '" data-c="' + c.name + '">' + c.name + ' <small>(' + c.ordinal + ')</small></button>').join('');

    $('grid').innerHTML = s.products.map(p =>
      '<article class="pt"><span class="cat">' + esc(p.category) + ' · GST ' + esc(p.gst) + '</span><h3>' + esc(p.name) + '</h3>' +
      '<div class="price">' + money(p.price) + ' <small>Double</small></div>' +
      '<div class="stock' + (p.stock ? '' : ' out') + '">' + (p.stock ? 'Integer stock = ' + p.stock : 'Out of stock (stock = 0)') + '</div>' +
      '<div class="addrow"><input aria-label="Quantity for ' + esc(p.name) + '" value="1" inputmode="numeric" data-q="' + p.id + '">' +
      '<button class="btn" data-add="' + p.id + '"' + (p.stock ? '' : ' disabled style="opacity:.45"') + '>Add</button></div></article>'
    ).join('');

    $('cart').innerHTML = s.cart.length
      ? s.cart.map((l, i) => '<li><span>' + esc(l.name) + '</span><span>× ' + l.qty + '</span><span>' + money(l.amount) + ' <button aria-label="Remove" data-rm="' + i + '">×</button></span></li>').join('')
      : '<li class="empty">Cart is empty. Add a product.</li>';
    $('exp').checked = s.express;
    $('total').textContent = money(s.total);
    if (s.message) say(s.message, false);

    if (s.order) {
      $('orderBox').hidden = false;
      $('oid').textContent = 'Order ' + s.order.id + ': Pair<String, OrderStatus>';
      $('track').innerHTML = s.order.steps.map(st =>
        '<div class="stp ' + (st.ordinal < s.order.ordinal ? 'done' : st.ordinal === s.order.ordinal ? 'now' : '') + '"><i></i><b>' + st.name + '</b>ordinal ' + st.ordinal + '</div>').join('');
      $('olabel').textContent = s.order.status + ' – ' + s.order.label;
      $('nextSt').disabled = s.order.status === 'DELIVERED';
      $('nextSt').textContent = s.order.status === 'DELIVERED' ? 'Delivered' : 'status.next()';
    }
  }

  function say(text, isError) {
    $('smsg').textContent = text;
    $('smsg').className = 'msg' + (isError ? ' e' : '');
  }

  async function call(path, data) {
    try { draw(await api(path, data)); } catch (e) { say(e.message, true); }
  }

  // Category chips -> GET /api/shop?category=...  (Java uses Category.valueOf)
  $('cats').addEventListener('click', e => {
    const b = e.target.closest('.chip');
    if (b) call('/api/shop?category=' + encodeURIComponent(b.dataset.c));
  });

  // The valueOf box -> Java's real Category.valueOf(...)
  $('vof').addEventListener('submit', async e => {
    e.preventDefault();
    try {
      const c = await api('/api/shop/valueof?name=' + encodeURIComponent($('vin').value));
      $('vmsg').className = 'msg';
      $('vmsg').textContent = '→ Category.' + c.name + ' (ordinal ' + c.ordinal + ')';
      call('/api/shop?category=' + c.name);
    } catch (err) {
      $('vmsg').className = 'msg e';
      $('vmsg').textContent = err.message;
    }
  });

  $('grid').addEventListener('click', e => {
    const b = e.target.closest('[data-add]');
    if (!b) return;
    const qty = document.querySelector('[data-q="' + b.dataset.add + '"]').value;
    call('/api/shop/add', { id: b.dataset.add, qty, category: filter });
  });
  $('cart').addEventListener('click', e => {
    const b = e.target.closest('[data-rm]');
    if (b) call('/api/shop/remove', { index: b.dataset.rm, category: filter });
  });
  $('exp').addEventListener('change', () => call('/api/shop/express', { on: $('exp').checked, category: filter }));
  $('place').addEventListener('click', () => call('/api/shop/place', { category: filter }));
  $('nextSt').addEventListener('click', () => call('/api/shop/next', { category: filter }));

  showBackend('header .tag');
  call('/api/shop');
}
