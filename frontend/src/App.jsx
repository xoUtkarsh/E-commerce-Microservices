import React, { useCallback, useEffect, useMemo, useState } from "react";
import {
  ArrowRight, ArrowUpRight, CheckCircle2, ChevronDown,
  Heart, Instagram, LoaderCircle, Menu, Minus, Package, Search, ShieldCheck,
  ShoppingBag, SlidersHorizontal, Sparkles, Star, Trash2, Truck, UserRound,
  X, Zap, Headphones, House, Laptop, Shirt, Watch, Leaf, Gift, LogOut
} from "lucide-react";
import { shopApi } from "./api.js";

const fallbackImages = [
  "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=800&q=82",
  "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=800&q=82",
  "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=800&q=82",
  "https://images.unsplash.com/photo-1583394838336-acd977736f90?w=800&q=82",
  "https://images.unsplash.com/photo-1586023492125-27b2c045efd7?w=800&q=82",
  "https://images.unsplash.com/photo-1526170375885-4d8ecf77b99f?w=800&q=82",
  "https://images.unsplash.com/photo-1546868871-7041f2a55e12?w=800&q=82",
  "https://images.unsplash.com/photo-1491553895911-0055eca6402d?w=800&q=82",
];

const demoProducts = [
  { id: 101, name: "Studio Wireless Headphones", category: "Electronics", price: 3499, stockQuantity: 24, imageUrl: fallbackImages[0], description: "The feel-good soundtrack to every day." },
  { id: 102, name: "Everyday Runner Sneakers", category: "Fashion", price: 4299, stockQuantity: 18, imageUrl: fallbackImages[1], description: "Comfort that keeps up with you." },
  { id: 103, name: "Minimalist Classic Watch", category: "Accessories", price: 2599, stockQuantity: 12, imageUrl: fallbackImages[2], description: "A little more timeless." },
  { id: 104, name: "CloudSound Over-Ear", category: "Electronics", price: 2999, stockQuantity: 36, imageUrl: fallbackImages[3], description: "Tune in, drift away." },
  { id: 105, name: "Cozy Living Accent Chair", category: "Home", price: 8999, stockQuantity: 8, imageUrl: fallbackImages[4], description: "A happier corner of your home." },
  { id: 106, name: "Retro Pocket Camera", category: "Lifestyle", price: 6499, stockQuantity: 16, imageUrl: fallbackImages[5], description: "Collect the little moments." },
  { id: 107, name: "Active Smart Watch", category: "Accessories", price: 5299, stockQuantity: 27, imageUrl: fallbackImages[6], description: "Bring your best energy." },
  { id: 108, name: "City Walk Sneakers", category: "Fashion", price: 3799, stockQuantity: 21, imageUrl: fallbackImages[7], description: "Made for the long way home." },
];

const categories = [
  { label: "Electronics", icon: Laptop, color: "lilac", phrase: "Tech to love" },
  { label: "Fashion", icon: Shirt, color: "peach", phrase: "Wear your mood" },
  { label: "Home", icon: House, color: "mint", phrase: "Your happy place" },
  { label: "Accessories", icon: Watch, color: "blue", phrase: "Little extras" },
  { label: "Lifestyle", icon: Leaf, color: "pink", phrase: "Live colorfully" },
];
const currency = import.meta.env.VITE_CURRENCY || "INR";
const money = (price) => new Intl.NumberFormat("en-IN", { style: "currency", currency, maximumFractionDigits: 0 }).format(Number(price) || 0);
const imageFor = (product, i) => product.imageUrl || fallbackImages[i % fallbackImages.length];
const safeStore = {
  read(key) { try { return JSON.parse(localStorage.getItem(key) || "[]"); } catch { return []; } },
  write(key, value) { try { localStorage.setItem(key, JSON.stringify(value)); } catch { /* optional persistence */ } }
};

function ProductCard({ product, index, onAdd, onSave, saved, busy }) {
  const isSoldOut = Number(product.stockQuantity) <= 0;
  return <article className="product-card">
    <div className="product-photo" style={{ backgroundColor: ["#eee8ff", "#fff0e5", "#e8f4f1", "#eaf2ff"][index % 4] }}>
      <img src={imageFor(product, index)} alt={product.name} loading="lazy" />
      <button className={"heart-btn" + (saved ? " is-saved" : "")} onClick={() => onSave(product.id)}
        aria-label={saved ? "Remove from favorites" : "Save to favorites"}><Heart size={19} fill={saved ? "currentColor" : "none"} /></button>
      {index < 2 && <span className="photo-tag">{index === 0 ? "POPULAR" : "HOT PICK"}</span>}
      <button className="quick-add" disabled={busy || isSoldOut} onClick={() => onAdd(product)}>
        {busy ? <LoaderCircle size={17} className="spin" /> : <ShoppingBag size={17} />}
        {isSoldOut ? "Out of stock" : "Add to cart"}
      </button>
    </div>
    <div className="product-info">
      <span className="product-category">{product.category || "Curated picks"}</span>
      <h3 title={product.name}>{product.name}</h3>
      <div className="product-row">
        <strong>{money(product.price)}</strong>
        {typeof product.rating === "number" && <span className="rating"><Star size={14} fill="currentColor" /> {product.rating.toFixed(1)}</span>}
      </div>
    </div>
  </article>;
}

function CartDrawer({ open, onClose, items, products, onRemove, onCheckout, working, demo, authenticated, onSignIn }) {
  if (!open) return null;
  const total = items.reduce((sum, item) => sum + Number(item.price ?? products.find(p => Number(p.id) === Number(item.productId))?.price ?? 0) * Number(item.quantity || 1), 0);
  return <div className="drawer-backdrop" onMouseDown={onClose}>
    <aside className="drawer" role="dialog" aria-modal="true" aria-label="Shopping bag" onMouseDown={e => e.stopPropagation()}>
      <div className="drawer-head"><div><span className="eyebrow">YOUR PICKS</span><h2>Shopping bag <span>({items.length})</span></h2></div><button className="icon-btn" onClick={onClose} aria-label="Close cart"><X size={23}/></button></div>
      {items.length === 0 ? <div className="empty-cart"><div className="empty-icon"><ShoppingBag size={39}/></div><h3>Nothing in your bag (yet)</h3><p>Good things are waiting to be discovered.</p><button className="btn primary" onClick={onClose}>Keep exploring <ArrowRight size={16}/></button></div> :
      <>
        <div className="drawer-items">{items.map((item, i) => {
          const p = products.find(p => Number(p.id) === Number(item.productId)) || {};
          return <div className="drawer-item" key={item.id || item.productId}>
            <div className="drawer-thumb"><img src={imageFor(p, i)} alt="" /></div>
            <div className="drawer-detail"><span>{p.category || "Your pick"}</span><h4>{p.name || "Product #" + item.productId}</h4><p>{money(item.price ?? p.price)} <b>× {item.quantity}</b></p></div>
            <button className="remove-btn" aria-label={"Remove " + (p.name || "item")} onClick={() => onRemove(item.productId)}><Trash2 size={18}/></button>
          </div>;
        })}</div>
        <div className="drawer-foot"><div className="subtotal"><span>Subtotal</span><strong>{money(total)}</strong></div><p className="shipping-note"><Truck size={17}/> Shipping and taxes calculated at checkout.</p>
        <button className="btn primary checkout-btn" onClick={onCheckout} disabled={working}>
          {working ? <LoaderCircle size={18} className="spin"/> : <ShoppingBag size={18}/>}
          {demo ? "Preview checkout" : authenticated ? "Place order" : "Sign in to checkout"}
          <ArrowRight size={18}/>
        </button>
        {demo && <p className="drawer-disclaimer">Sample products only. No real orders or payments are created.</p>}
        </div>
      </>}
    </aside>
  </div>;
}

export default function App({ auth }) {
  const [view, setView] = useState("shop");
  const [products, setProducts] = useState([]);
  const [demo, setDemo] = useState(false);
  const [loading, setLoading] = useState(true);
  const [refresh, setRefresh] = useState(0);
  const [category, setCategory] = useState("All");
  const [query, setQuery] = useState("");
  const [sort, setSort] = useState("featured");
  const [onlySaved, setOnlySaved] = useState(false);
  const [saved, setSaved] = useState(() => safeStore.read("chroma-favorites"));
  const [bag, setBag] = useState([]);
  const [bagOpen, setBagOpen] = useState(false);
  const [busyProduct, setBusyProduct] = useState(null);
  const [working, setWorking] = useState(false);
  const [orders, setOrders] = useState([]);
  const [toast, setToast] = useState("");
  const [mobileNav, setMobileNav] = useState(false);
  const token = auth.user?.access_token || null;
  const authenticated = Boolean(auth.isAuthenticated && token);

  const notice = useCallback((message) => setToast(message), []);
  useEffect(() => { if (!toast) return; const id = setTimeout(() => setToast(""), 4300); return () => clearTimeout(id); }, [toast]);
  useEffect(() => { safeStore.write("chroma-favorites", saved); }, [saved]);

  useEffect(() => {
    let alive = true;
    setLoading(true);
    shopApi.products()
      .then(result => { if (alive) { setProducts(Array.isArray(result) ? result : []); setDemo(false); } })
      .catch(() => { if (alive) { setDemo(true); setProducts(demoProducts); } })
      .finally(() => { if (alive) setLoading(false); });
    return () => { alive = false; };
  }, [refresh]);

  const loadBag = useCallback(async () => {
    if (!authenticated || demo) return;
    try { setBag(await shopApi.cart(token)); } catch (error) { notice(error.message); }
  }, [authenticated, demo, token, notice]);

  useEffect(() => {
    if (!authenticated && !demo) { setBag([]); return; }
    if (authenticated && !demo) loadBag();
  }, [authenticated, loadBag, demo]);

  useEffect(() => {
    if (view !== "orders" || !authenticated || demo) return;
    let alive = true;
    shopApi.orders(token).then(data => { if (alive) setOrders(Array.isArray(data) ? data : []); })
      .catch(error => { if (alive) notice(error.message); });
    return () => { alive = false; };
  }, [view, authenticated, demo, token, notice]);

  const visibleProducts = useMemo(() => {
    let list = products.filter(p => p.active !== false);
    if (category !== "All") list = list.filter(p => (p.category || "").toLowerCase() === category.toLowerCase());
    if (onlySaved) list = list.filter(p => saved.includes(String(p.id)));
    if (query.trim()) list = list.filter(p => (p.name + " " + (p.description || "") + " " + (p.category || "")).toLowerCase().includes(query.toLowerCase().trim()));
    if (sort === "low") list = [...list].sort((a,b) => Number(a.price) - Number(b.price));
    if (sort === "high") list = [...list].sort((a,b) => Number(b.price) - Number(a.price));
    if (sort === "name") list = [...list].sort((a,b) => a.name.localeCompare(b.name));
    return list;
  }, [products, category, query, sort, onlySaved, saved]);

  async function signIn() {
    try { await auth.signinRedirect(); } catch (error) { notice(error.message); }
  }
  async function addToBag(product) {
    if (busyProduct || Number(product.stockQuantity) <= 0) return;
    if (demo) {
      setBag(previous => {
        const found = previous.find(i => Number(i.productId) === Number(product.id));
        return found ? previous.map(i => Number(i.productId) === Number(product.id) ? {...i, quantity: i.quantity + 1} : i)
          : [...previous, { productId: product.id, quantity: 1, price: product.price }];
      });
      notice("Added to your sample bag ✨");
      return;
    }
    if (!authenticated) { await signIn(); return; }
    setBusyProduct(product.id);
    try {
      await shopApi.addCartItem(token, product.id);
      await loadBag();
      notice(product.name + " added to your bag");
    } catch (error) { notice(error.message); }
    finally { setBusyProduct(null); }
  }
  async function removeItem(productId) {
    if (demo) { setBag(b => b.filter(i => Number(i.productId) !== Number(productId))); return; }
    if (!authenticated) return;
    try { await shopApi.removeCartItem(token, productId); await loadBag(); }
    catch (error) { notice(error.message); }
  }
  async function checkout() {
    if (demo) { notice("This is a sample catalog. Connect your backend to place an order."); return; }
    if (!authenticated) { await signIn(); return; }
    setWorking(true);
    try {
      const order = await shopApi.createOrder(token);
      await loadBag();
      setBagOpen(false);
      notice("Order #" + order.id + " placed! Thank you for shopping Chroma.");
      setView("orders");
    } catch (error) { notice(error.message); }
    finally { setWorking(false); }
  }
  function toggleSaved(id) {
    setSaved(previous => previous.includes(String(id)) ? previous.filter(x => x !== String(id)) : [...previous, String(id)]);
  }
  function jumpToProducts(nextCategory = "All") {
    setView("shop"); setCategory(nextCategory); setOnlySaved(false); setMobileNav(false);
    window.requestAnimationFrame(() => document.getElementById("catalog")?.scrollIntoView({ behavior: "smooth" }));
  }
  function navigate(next) {
    setView(next); setMobileNav(false); setBagOpen(false);
    if (next !== "shop") window.scrollTo({top:0,behavior:"smooth"});
  }

  const itemCount = bag.reduce((n, item) => n + Number(item.quantity || 0), 0);
  return <div className="app-shell">
    <div className="announcement"><Sparkles size={14}/><span>Colorful finds. Everyday smiles. <strong>Shop the new edit</strong></span><ArrowRight size={14}/></div>
    <header className="site-header">
      <div className="nav-inner">
        <button className="brand" onClick={() => navigate("shop")} aria-label="Chroma home"><span className="brand-mark"><span>c</span></span>chroma<span className="brand-dot">.</span></button>
        <nav className={"nav-links" + (mobileNav ? " nav-open" : "")} aria-label="Main navigation">
          <button className={view === "shop" && !onlySaved ? "active" : ""} onClick={() => {navigate("shop");setOnlySaved(false);setCategory("All");}}>Shop</button>
          <button onClick={() => jumpToProducts("Electronics")}>Collections</button>
          <button className={onlySaved ? "active" : ""} onClick={() => {navigate("shop");setOnlySaved(true);}}>Wishlist</button>
          <button className={view === "orders" ? "active" : ""} onClick={() => navigate("orders")}>My Orders</button>
        </nav>
        <div className="nav-actions">
          <div className="header-search"><Search size={17}/><input aria-label="Search products" placeholder="Search your next favorite..." value={query} onChange={e => {setQuery(e.target.value);setView("shop");setOnlySaved(false);}} /><kbd>⌘ K</kbd></div>
          <button className="nav-icon wish-nav" aria-label="Favorites" onClick={() => {navigate("shop");setOnlySaved(true);}}><Heart size={22}/>{saved.length > 0 && <span className="dot-indicator"/>}</button>
          <button className="nav-icon user-nav" aria-label="Account" onClick={() => navigate("account")}><UserRound size={22}/></button>
          <button className="nav-icon bag-nav" aria-label="Open shopping bag" onClick={() => setBagOpen(true)}><ShoppingBag size={22}/><span className="bag-count">{itemCount}</span></button>
          <button className="nav-icon mobile-menu" aria-label="Toggle navigation" onClick={() => setMobileNav(!mobileNav)}>{mobileNav ? <X/> : <Menu/>}</button>
        </div>
      </div>
    </header>

    {view === "shop" && <>
      <main>
        {!onlySaved && <section className="hero site-width">
          <div className="hero-decor orb-a"/><div className="hero-decor orb-b"/>
          <div className="hero-copy">
            <span className="hero-eyebrow"><span className="eyebrow-star"><Sparkles size={16}/></span> THE HAPPY EDIT · 2026</span>
            <h1>Good stuff.<br/><em>Great energy.</em><br/>All yours.</h1>
            <p>Unexpected finds, everyday essentials, and a whole lot of things to love. Go on, find your happy.</p>
            <div className="hero-buttons"><button className="btn hero-cta" onClick={() => jumpToProducts()}>Explore the collection <ArrowUpRight size={19}/></button><button className="hero-link" onClick={() => jumpToProducts("Fashion")}>What's trending <ArrowRight size={17}/></button></div>
            <div className="hero-social"><span className="avatar-stack"><i>A</i><i>S</i><i>J</i><i>R</i></span><span><strong>Curated with love</strong><small>For people with personality</small></span></div>
          </div>
          <div className="hero-art" aria-hidden="true">
            <div className="hero-ring ring-one"/><div className="hero-ring ring-two"/>
            <div className="hero-main-img"><img src="https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=1000&q=90" alt=""/></div>
            <div className="floating-card top-card"><span className="floating-emoji">✦</span><span><strong>Fresh drops</strong><small>Every week</small></span></div>
            <div className="floating-card bottom-card"><span className="floating-heart">♥</span><span><strong>Picked for you</strong><small>100% good vibes</small></span></div>
            <div className="hero-sparkle s1">✳</div><div className="hero-sparkle s2">✦</div>
          </div>
          <div className="hero-label">MADE TO BRIGHTEN YOUR DAY ✷</div>
        </section>}

        {demo && <div className="demo-banner site-width"><div><Sparkles size={18}/><span><strong>Preview mode</strong> — The API gateway is unavailable, so you're browsing sample products. Checkout is disabled.</span></div><button onClick={() => setRefresh(n => n+1)}>Retry connection <ArrowRight size={15}/></button></div>}

        {!onlySaved && <section className="features site-width" aria-label="Store benefits">
          <div><span className="feature-icon lavender"><Truck size={21}/></span><span><strong>Delivering good vibes</strong><small>Fast and reliable shipping</small></span></div>
          <div><span className="feature-icon peach"><ShieldCheck size={21}/></span><span><strong>Shop with confidence</strong><small>Verified account sign-in</small></span></div>
          <div><span className="feature-icon mint"><Gift size={21}/></span><span><strong>Find your next favorite</strong><small>Thoughtfully selected picks</small></span></div>
        </section>}

        {!onlySaved && <section className="categories-section site-width">
          <div className="section-top"><div><span className="section-eyebrow"><span/> THE GOOD STUFF</span><h2>Find your <em>thing.</em></h2><p>Whatever your vibe, there's something here for you.</p></div><button className="view-all" onClick={() => jumpToProducts()}>All collections <ArrowUpRight size={17}/></button></div>
          <div className="category-grid">{categories.map(cat => <button key={cat.label} className={"category-tile " + cat.color} onClick={() => jumpToProducts(cat.label)}>
            <span className="category-icon"><cat.icon size={33} strokeWidth={1.8}/></span><span className="category-name">{cat.label}</span><small>{cat.phrase}</small><span className="tile-arrow"><ArrowUpRight size={19}/></span>
          </button>)}</div>
        </section>}

        <section className="catalog-section site-width" id="catalog">
          <div className="section-top catalog-heading"><div><span className="section-eyebrow"><span/> YOUR NEW FAVORITES</span><h2>{onlySaved ? "Saved with " : "Seriously good "}<em>{onlySaved ? "love." : "finds."}</em></h2><p>{onlySaved ? "Everything you loved, all in one place." : "A colorful collection of things worth getting excited about."}</p></div><div className="catalog-count">{visibleProducts.length} happy finds <Sparkles size={16}/></div></div>
          <div className="catalog-toolbar">
            <div className="pills">{["All",...categories.map(c=>c.label)].map(c => <button key={c} className={category === c ? "pill active-pill" : "pill"} onClick={() => setCategory(c)}>{c}</button>)}</div>
            <div className="sort-wrap"><SlidersHorizontal size={17}/><select aria-label="Sort products" value={sort} onChange={e => setSort(e.target.value)}><option value="featured">Featured</option><option value="low">Price: low to high</option><option value="high">Price: high to low</option><option value="name">Name: A to Z</option></select><ChevronDown size={15}/></div>
          </div>
          {loading ? <div className="catalog-loading"><LoaderCircle className="spin" size={32}/> Loading your favorites...</div> :
            visibleProducts.length === 0 ? <div className="catalog-empty"><Search size={36}/><h3>No matches this time</h3><p>Try another search, category, or favorites filter.</p><button className="btn primary" onClick={() => {setQuery("");setCategory("All");setOnlySaved(false);}}>Show all products</button></div> :
            <div className="product-grid">{visibleProducts.map((product, i) => <ProductCard key={product.id} product={product} index={i} onAdd={addToBag} onSave={toggleSaved} saved={saved.includes(String(product.id))} busy={busyProduct === product.id}/>)}</div>}
        </section>

        <section className="newsletter site-width"><div className="newsletter-flower">✳</div><div><span className="eyebrow">BETTER DAYS START HERE</span><h2>More color. More joy.<br/><em>More you.</em></h2><p>Our favorite finds are always just around the corner.</p></div><button className="btn dark" onClick={() => jumpToProducts()}>Keep discovering <ArrowUpRight size={18}/></button></section>
      </main>
    </>}

    {view === "orders" && <main className="inside-page site-width"><div className="page-title"><span className="section-eyebrow"><span/> MY SPACE</span><h1>My <em>orders.</em></h1><p>All your colorful finds in one place.</p></div>{!authenticated ? <div className="empty-state"><Package size={52}/><h2>Sign in to see your orders</h2><p>We'll keep your order history safely in one place.</p><button className="btn primary" onClick={signIn}>Sign in <ArrowRight size={17}/></button></div> : demo ? <div className="empty-state"><Package size={52}/><h2>Orders need a live backend</h2><p>Connect your API to view real orders.</p></div> : orders.length === 0 ? <div className="empty-state"><Package size={52}/><h2>No orders here yet</h2><p>Your next favorite is just a click away.</p><button className="btn primary" onClick={() => jumpToProducts()}>Start exploring <ArrowRight size={17}/></button></div> : <div className="orders-grid">{orders.map(o => <article className="order-card" key={o.id}><div><span>ORDER #{o.id}</span><strong>{o.status}</strong></div><h3>{money(o.totalAmount)}</h3><p>{o.items?.length || 0} items · {new Date(o.createdAt).toLocaleDateString()}</p></article>)}</div>}</main>}

    {view === "account" && <main className="inside-page site-width"><div className="page-title"><span className="section-eyebrow"><span/> HELLO THERE</span><h1>Your <em>space.</em></h1><p>A little corner that's all yours.</p></div><div className="account-panel"><span className="profile-icon"><UserRound size={44}/></span><h2>{authenticated ? "Hey, " + (auth.user?.profile?.given_name || auth.user?.profile?.preferred_username || "you") + "!" : "Good to see you!"}</h2><p>{authenticated ? "You're securely signed in. Keep exploring the good stuff." : "Sign in to manage orders and shopping across devices."}</p>{authenticated ? <button className="btn outline" onClick={async () => { try { await auth.signoutRedirect(); } catch(error) { notice(error.message); } }}><LogOut size={18}/> Sign out</button> : <button className="btn primary" onClick={signIn}>Sign in <ArrowRight size={18}/></button>}</div></main>}

    <footer className="footer"><div className="site-width footer-main"><div className="footer-brand"><div className="brand footer-logo"><span className="brand-mark"><span>c</span></span>chroma<span className="brand-dot">.</span></div><p>Adding a little extra color to the everyday. One delightful find at a time.</p><div className="footer-social"><span><Instagram size={18}/></span><span><Heart size={18}/></span><span><Sparkles size={18}/></span></div></div><div className="footer-links"><h4>Explore</h4><button onClick={() => jumpToProducts()}>All products</button><button onClick={() => jumpToProducts("Electronics")}>Electronics</button><button onClick={() => jumpToProducts("Fashion")}>Fashion</button></div><div className="footer-links"><h4>Your account</h4><button onClick={() => navigate("account")}>My account</button><button onClick={() => navigate("orders")}>My orders</button><button onClick={() => {navigate("shop");setOnlySaved(true);}}>Saved items</button></div><div className="footer-message"><span>✶ A little reminder</span><strong>Good things<br/>look good on you.</strong></div></div><div className="site-width footer-bottom"><span>© 2026 Chroma. Crafted with a whole lot of ♥.</span><span>Stay colorful ✳</span></div></footer>

    <CartDrawer open={bagOpen} onClose={() => setBagOpen(false)} items={bag} products={products} onRemove={removeItem} onCheckout={checkout} working={working} demo={demo} authenticated={authenticated} onSignIn={signIn}/>
    {toast && <div className="toast" role="status"><span><CheckCircle2 size={19}/></span>{toast}<button onClick={() => setToast("")} aria-label="Dismiss notice"><X size={16}/></button></div>}
  </div>;
}
