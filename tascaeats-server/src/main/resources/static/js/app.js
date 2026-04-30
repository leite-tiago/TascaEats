/* ═══════════════════════════════════════════════════
   TascaEats - Frontend JavaScript Utilities
   ═══════════════════════════════════════════════════ */

const API = '';  // Same-origin - endpoints relativos

/* ── REST helpers ──────────────────────────────── */
async function apiFetch(url, opts = {}) {
  const defaults = {
    headers: { 'Content-Type': 'application/json' },
    credentials: 'same-origin'           // envia cookies de sessão
  };
  const res = await fetch(API + url, { ...defaults, ...opts });
  if (!res.ok) {
    let msg = 'Erro na operação';
    try { const body = await res.json(); msg = body.message || body.error || msg; } catch (_) { }
    throw new Error(msg);
  }
  if (res.status === 204) return null;
  return res.json();
}

function apiGet(url) { return apiFetch(url); }
function apiPost(url, body) { return apiFetch(url, { method: 'POST', body: JSON.stringify(body) }); }
function apiPut(url, body) { return apiFetch(url, { method: 'PUT', body: JSON.stringify(body) }); }
function apiPatch(url, body) { return apiFetch(url, { method: 'PATCH', body: JSON.stringify(body) }); }
function apiDelete(url) { return apiFetch(url, { method: 'DELETE' }); }

/* ── Toast notifications ───────────────────────── */
function ensureToastContainer() {
  let c = document.querySelector('.toast-container');
  if (!c) {
    c = document.createElement('div');
    c.className = 'toast-container';
    document.body.appendChild(c);
  }
  return c;
}

function showToast(message, type = 'info') {
  const container = ensureToastContainer();
  const el = document.createElement('div');
  el.className = `toast toast-${type}`;
  el.textContent = message;
  container.appendChild(el);
  setTimeout(() => el.remove(), 3200);
}

/* ── Cart (Local Storage) ──────────────────────── */
const CART_KEY = 'tascaeats_cart';

function getCart() {
  try { return JSON.parse(localStorage.getItem(CART_KEY)) || []; } catch (_) { return []; }
}

function saveCart(cart) {
  localStorage.setItem(CART_KEY, JSON.stringify(cart));
  updateCartBadge();
}

function addToCart(product) {
  const cart = getCart();
  const idx = cart.findIndex(i => i.productId === product.productId);
  if (idx >= 0) {
    cart[idx].quantity += 1;
  } else {
    cart.push({ ...product, quantity: 1 });
  }
  saveCart(cart);
  showToast(`${product.name} adicionado ao carrinho`, 'success');
}

function removeFromCart(productId) {
  let cart = getCart();
  cart = cart.filter(i => i.productId !== productId);
  saveCart(cart);
}

function updateCartItemQty(productId, delta) {
  const cart = getCart();
  const item = cart.find(i => i.productId === productId);
  if (item) {
    item.quantity += delta;
    if (item.quantity <= 0) {
      removeFromCart(productId);
      return;
    }
  }
  saveCart(cart);
}

function clearCart() {
  localStorage.removeItem(CART_KEY);
  updateCartBadge();
}

function getCartTotal() {
  return getCart().reduce((sum, i) => sum + i.price * i.quantity, 0);
}

function updateCartBadge() {
  const badge = document.getElementById('cart-count');
  if (!badge) return;
  const count = getCart().reduce((s, i) => s + i.quantity, 0);
  badge.textContent = count;
  badge.style.display = count > 0 ? 'flex' : 'none';
}

/* ── Auth helpers ──────────────────────────────── */
function getSession() {
  try { return JSON.parse(sessionStorage.getItem('tascaeats_session')); } catch (_) { return null; }
}

function setSession(data) {
  sessionStorage.setItem('tascaeats_session', JSON.stringify(data));
}

function clearSession() {
  sessionStorage.removeItem('tascaeats_session');
}

/* ── On DOM ready ──────────────────────────────── */
document.addEventListener('DOMContentLoaded', () => {
  updateCartBadge();
});
