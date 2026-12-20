import { useEffect, useState } from "react";
import axios from "axios";
import {
  LayoutDashboard, Package, Upload, ShoppingCart,
  AlertTriangle, RefreshCw, CheckCircle, XCircle,
  Boxes, Activity
} from "lucide-react";
import "./App.css";

function App() {
  const [products, setProducts] = useState([]);
  const [active, setActive] = useState("Dashboard");
  const [sku, setSku] = useState("");
  const [quantity, setQuantity] = useState(1);
  const [orderRef, setOrderRef] = useState("");
  const [message, setMessage] = useState("");
  const [messageType, setMessageType] = useState("info");
  const [busy, setBusy] = useState(false);
  const [refreshing, setRefreshing] = useState(false);
  const [selectedFile, setSelectedFile] = useState(null);
  const [importResult, setImportResult] = useState(null);

  async function loadProducts(showMessage = false) {
    setRefreshing(true);
    try {
      const response = await axios.get("/api/products");
      setProducts(response.data);

      if (response.data.length > 0 && !sku) {
        setSku(response.data[0].sku);
      }

      if (showMessage) {
        setMessage("Inventory refreshed successfully.");
        setMessageType("success");
      }
    } catch {
      setMessage("Unable to refresh inventory. Check the backend connection.");
      setMessageType("error");
    } finally {
      setRefreshing(false);
    }
  }

  useEffect(() => {
    loadProducts();
  }, []);

  useEffect(() => {
    if (!message) return;
    const timer = setTimeout(() => setMessage(""), 3000);
    return () => clearTimeout(timer);
  }, [message]);

  async function processOrder(e) {
    e.preventDefault();
    setBusy(true);
    setMessage("");

    try {
      const response = await axios.post("/api/orders", {
        orderReference: orderRef.trim(),
        sku,
        quantity: Number(quantity),
      });

      setMessage(
        `Order ${response.data.orderReference || orderRef} confirmed successfully.`
      );
      setMessageType("success");
      setOrderRef("");
      await loadProducts();
    } catch (error) {
      setMessage(
        error.response?.status === 409
          ? "Order rejected: insufficient stock or order conflict."
          : error.response?.data?.message || "Order processing failed."
      );
      setMessageType("error");
      await loadProducts();
    } finally {
      setBusy(false);
    }
  }

  async function runImport(e) {
    e.preventDefault();

    if (!selectedFile) {
      setMessage("Please select a CSV file first.");
      setMessageType("error");
      return;
    }

    setBusy(true);
    setMessage("");

    try {
      const formData = new FormData();
      formData.append("file", selectedFile);

      const response = await axios.post("/api/import", formData);

      setImportResult(response.data);
      setMessage("Inventory reconciliation completed successfully.");
      setMessageType("success");
      await loadProducts();
    } catch (error) {
      setMessage(
        error.response?.data?.message || "Import failed. Please try again."
      );
      setMessageType("error");
    } finally {
      setBusy(false);
    }
  }

  const totalStock = products.reduce(
    (sum, p) => sum + (p.quantity || 0), 0
  );

  const lowStock = products.filter(
    p => (p.availableQuantity ?? p.quantity ?? 0) <= 5
  ).length;

  const menu = [
    { name: "Dashboard", icon: LayoutDashboard },
    { name: "Inventory", icon: Package },
    { name: "Import Data", icon: Upload },
    { name: "Process Order", icon: ShoppingCart },
  ];

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">
          <div className="brand-icon"><Boxes /></div>
          <div>
            <h2>StockSync</h2>
            <span>INVENTORY OPERATIONS</span>
          </div>
        </div>

        <div className="menu-label">WORKSPACE</div>

        {menu.map(item => (
          <button
            type="button"
            key={item.name}
            onClick={() => {
              setActive(item.name);
              setMessage("");
            }}
            className={`nav-item ${active === item.name ? "active" : ""}`}
          >
            <item.icon size={19} />
            {item.name}
          </button>
        ))}

        <div className="sidebar-bottom">
          <Activity size={17} />
          Inventory system
          <span className="online-dot" />
        </div>
      </aside>

      <main className="main">
        <header className="topbar">
          <div>
            <span className="eyebrow">
              OPERATIONS / {active.toUpperCase()}
            </span>
            <h1>{active}</h1>
          </div>

          <button
            type="button"
            className="refresh"
            disabled={refreshing || busy}
            onClick={() => loadProducts(true)}
          >
            <RefreshCw size={16} className={refreshing ? "spin" : ""} />
            {refreshing ? "Refreshing..." : "Refresh data"}
          </button>
        </header>

        {message && (
          <div className={`notice ${messageType}`}>
            {messageType === "success"
              ? <CheckCircle size={18} />
              : <AlertTriangle size={18} />}
            <span>{message}</span>
            <button type="button" onClick={() => setMessage("")}>×</button>
          </div>
        )}

        {active === "Dashboard" && (
          <>
            <div className="welcome">
              <div>
                <span className="eyebrow light">INVENTORY CONTROL CENTER</span>
                <h2>Good to see you.</h2>
                <p>Monitor stock, reconcile legacy records and process orders safely.</p>
              </div>
              <Boxes size={75} />
            </div>

            <div className="stats">
              <Stat icon={<Package />} label="Total products" value={products.length} />
              <Stat icon={<Boxes />} label="Units in stock" value={totalStock.toLocaleString()} />
              <Stat icon={<AlertTriangle />} label="Low stock items" value={lowStock} />
              <Stat icon={<Activity />} label="API status" value="Connected" />
            </div>

            <section className="panel">
              <div className="panel-head">
                <div>
                  <h3>Recent inventory</h3>
                  <p>Live records from PostgreSQL</p>
                </div>
                <button
                  type="button"
                  className="text-button"
                  onClick={() => setActive("Inventory")}
                >
                  View all →
                </button>
              </div>
              <ProductTable products={products.slice(0, 5)} />
            </section>

            {importResult && (
              <section className="panel">
                <h3>Latest reconciliation</h3>
                <div className="stats compact">
                  <Stat label="Total rows" value={importResult.totalRows} />
                  <Stat label="Unchanged" value={importResult.importedUnchanged} />
                  <Stat label="Corrected" value={importResult.correctedAndImported} />
                  <Stat label="Merged" value={importResult.merged} />
                  <Stat label="Rejected" value={importResult.rejected} />
                </div>
              </section>
            )}
          </>
        )}

        {active === "Inventory" && (
          <section className="panel">
            <div className="panel-head">
              <div>
                <h3>Product inventory</h3>
                <p>Current product quantities and availability</p>
              </div>
              <button
                type="button"
                className="refresh"
                disabled={refreshing || busy}
                onClick={() => loadProducts(true)}
              >
                <RefreshCw size={15} /> Refresh
              </button>
            </div>
            <ProductTable products={products} />
          </section>
        )}

        {active === "Import Data" && (
          <section className="panel form-panel">
            <div className="form-icon"><Upload /></div>
            <h3>Reconcile legacy inventory</h3>
            <p>Import a CSV file and review reconciliation outcomes.</p>

            <form onSubmit={runImport}>
              <label>Choose CSV File</label>
              <input
                type="file"
                accept=".csv,text/csv"
                onChange={e => setSelectedFile(e.target.files[0] || null)}
                required
              />
              {selectedFile && (
                <p>Selected file: {selectedFile.name}</p>
              )}
              <button className="primary" disabled={busy} type="submit">
                {busy ? "Processing..." : "Run reconciliation"}
              </button>
            </form>

            {importResult && (
              <div className="result-grid">
                {[
                  ["Total rows", importResult.totalRows],
                  ["Imported", importResult.importedUnchanged],
                  ["Corrected", importResult.correctedAndImported],
                  ["Merged", importResult.merged],
                  ["Rejected", importResult.rejected],
                ].map(([label, value]) => (
                  <div key={label}>
                    <span>{label}</span>
                    <b>{value}</b>
                  </div>
                ))}
              </div>
            )}

            <p className="warning">
              <AlertTriangle size={16} />
              Do not import the same CSV again. This prototype does not prevent duplicate batch imports.
            </p>
          </section>
        )}

        {active === "Process Order" && (
          <section className="panel form-panel">
            <div className="form-icon"><ShoppingCart /></div>
            <h3>Process customer order</h3>
            <p>Submit an order. Stock is deducted atomically to protect the last available unit.</p>

            <form onSubmit={processOrder}>
              <label>Order reference</label>
              <input
                value={orderRef}
                onChange={e => setOrderRef(e.target.value)}
                placeholder="e.g. ORDER-1002"
                required
              />

              <label>Product SKU</label>
              <select value={sku} onChange={e => setSku(e.target.value)} required>
                {products.map(p => (
                  <option key={p.sku} value={p.sku}>
                    {p.sku} — {p.productName}
                  </option>
                ))}
              </select>

              <label>Quantity</label>
              <input
                type="number"
                min="1"
                value={quantity}
                onChange={e => setQuantity(e.target.value)}
                required
              />

              <button className="primary" disabled={busy || !products.length} type="submit">
                {busy ? "Processing..." : "Confirm order"}
              </button>
            </form>
          </section>
        )}
      </main>
    </div>
  );
}

function Stat({ icon, label, value }) {
  return (
    <div className="stat-card">
      {icon && <div className="stat-icon">{icon}</div>}
      <span>{label}</span>
      <strong>{value}</strong>
    </div>
  );
}

function ProductTable({ products }) {
  if (!products.length) {
    return <p className="empty">No product records found. Check the backend connection.</p>;
  }

  return (
    <div className="table-wrap">
      <table>
        <thead>
          <tr>
            <th>SKU</th>
            <th>PRODUCT</th>
            <th>TOTAL STOCK</th>
            <th>AVAILABLE</th>
            <th>STATUS</th>
          </tr>
        </thead>
        <tbody>
          {products.map(p => {
            const available = p.availableQuantity ?? p.quantity ?? 0;
            return (
              <tr key={p.sku}>
                <td className="sku">{p.sku}</td>
                <td>{p.productName}</td>
                <td>{p.quantity}</td>
                <td>{available}</td>
                <td>
                  <span className={`status ${available <= 5 ? "low" : "good"}`}>
                    {available <= 5
                      ? <><XCircle size={13} /> Low stock</>
                      : <><CheckCircle size={13} /> In stock</>}
                  </span>
                </td>
              </tr>
            );
          })}
        </tbody>
      </table>
    </div>
  );
}

export default App;