"use client";
import { useState, useEffect } from "react";
import { api } from "@/lib/api";
import styles from "../categorias/categorias.module.css";

export default function ProductosPage() {
  const [productos, setProductos] = useState([]);
  const [categorias, setCategorias] = useState([]);
  const [gramajes, setGramajes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingProd, setEditingProd] = useState(null);
  
  const [formData, setFormData] = useState({
    nombre: "",
    descripcion: "",
    imgUrl: "",
    idCategoria: "",
    idGramajes: []
  });

  useEffect(() => {
    fetchData();
  }, []);

  const fetchData = async () => {
    try {
      const [prodRes, catRes, gramRes] = await Promise.all([
        api.get("/productos"),
        api.get("/categorias/activas"),
        api.get("/gramajes")
      ]);
      console.log("DEBUG - Productos Recibidos:", prodRes?.data);
      setProductos(prodRes?.data || []);
      setCategorias(catRes?.data || []);
      setGramajes(gramRes?.data || []);
    } catch (err) {
      console.error(err);
      setProductos([]);
      setCategorias([]);
      setGramajes([]);
    } finally {
      setLoading(false);
    }
  };

  const handleOpenModal = (prod = null) => {
    setEditingProd(prod);
    if (prod) {
      setFormData({
        nombre: prod.nombre,
        descripcion: prod.descripcion,
        imgUrl: prod.imgUrl || "",
        idCategoria: prod.idCategoria,
        idGramajes: prod.gramajes.map(g => g.idGramaje)
      });
    } else {
      setFormData({
        nombre: "",
        descripcion: "",
        imgUrl: "",
        idCategoria: categorias[0]?.idCategoria || "",
        idGramajes: []
      });
    }
    setIsModalOpen(true);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const payload = {
        ...formData,
        idCategoria: parseInt(formData.idCategoria)
      };
      
      if (editingProd) {
        await api.put(`/productos/${editingProd.idProducto}`, payload);
      } else {
        await api.post("/productos", payload);
      }
      fetchData();
      setIsModalOpen(false);
    } catch (err) {
      alert(err.message);
    }
  };

  const toggleGramaje = (id) => {
    setFormData(prev => ({
      ...prev,
      idGramajes: prev.idGramajes.includes(id)
        ? prev.idGramajes.filter(gId => gId !== id)
        : [...prev.idGramajes, id]
    }));
  };

  const toggleEstado = async (prod) => {
    const nuevoEstado = prod.estado === 1 ? 0 : 1;
    
    if (nuevoEstado === 0) {
      const confirmacion = window.confirm("¿Estás seguro de desactivar el producto?");
      if (!confirmacion) return; // Si el usuario cancela, no hacemos nada
    }

    try {
      await api.patch(`/productos/${prod.idProducto}/estado/${nuevoEstado}`);
      fetchData();
    } catch (err) {
      alert("Error al cambiar el estado");
    }
  };

  if (loading) return <div className={styles.loader}>Cargando...</div>;

  return (
    <div className={styles.container} style={{ maxWidth: "1200px" }}>
      <div className={styles.header}>
        <h1>Catálogo de Productos</h1>
        <button className={styles.addBtn} onClick={() => handleOpenModal()}>
          + Nuevo Producto
        </button>
      </div>

      <div className={styles.tableCard}>
        <table className={styles.table}>
          <thead>
            <tr>
              <th>Producto</th>
              <th>Categoría</th>
              <th>Gramajes</th>
              <th>Estado</th>
              <th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            {productos.map((p) => (
              <tr key={p.idProducto}>
                <td className={styles.nameCell}>
                  <div style={{ display: "flex", alignItems: "center", gap: "10px", justifyContent: "center" }}>
                    {p.imgUrl ? (
                       <img src={p.imgUrl} alt={p.nombre} style={{ width: "40px", height: "40px", borderRadius: "4px", objectFit: "cover" }} />
                    ) : (
                       <div style={{ width: "40px", height: "40px", background: "#eee", borderRadius: "4px", display: "flex", alignItems: "center", justifyContent: "center" }}>📦</div>
                    )}
                    <div>
                      <div>{p.nombre}</div>
                      <small style={{ color: "#888", fontWeight: "normal" }}>{p.descripcion}</small>
                    </div>
                  </div>
                </td>
                <td>{p.nombreCategoria}</td>
                <td>
                  <div style={{ display: "flex", flexWrap: "wrap", gap: "4px" }}>
                    {p.gramajes.map(g => (
                      <span key={g.idGramaje} style={{ background: "#f1f3f5", padding: "2px 6px", borderRadius: "4px", fontSize: "0.7rem" }}>
                        {g.descripcion}
                      </span>
                    ))}
                  </div>
                </td>
                <td>
                  <span className={`${styles.badge} ${p.estado === 1 ? styles.active : styles.inactive}`}>
                    {p.estado === 1 ? "Activo" : "Inactivo"}
                  </span>
                </td>
                <td className={styles.actions}>
                  <button onClick={() => handleOpenModal(p)} className={styles.editBtn}>✏️</button>
                  <button onClick={() => toggleEstado(p)} className={styles.toggleBtn}>
                    {p.estado === 1 ? "🚫" : "✅"}
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {isModalOpen && (
        <div className={styles.overlay}>
          <div className={styles.modal} style={{ maxWidth: "600px" }}>
            <h2>{editingProd ? "Editar Producto" : "Nuevo Producto"}</h2>
            <form onSubmit={handleSubmit}>
              <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: "1rem" }}>
                <div className={styles.formGroup}>
                  <label>Nombre</label>
                  <input 
                    type="text" 
                    value={formData.nombre}
                    onChange={(e) => setFormData({ ...formData, nombre: e.target.value })}
                    required
                  />
                </div>
                <div className={styles.formGroup}>
                  <label>Categoría</label>
                  <select 
                    style={{ width: "100%", padding: "0.75rem", borderRadius: "8px", border: "1px solid #ddd" }}
                    value={formData.idCategoria}
                    onChange={(e) => setFormData({ ...formData, idCategoria: e.target.value })}
                    required
                  >
                    {categorias.map(c => (
                      <option key={c.idCategoria} value={c.idCategoria}>{c.nombre}</option>
                    ))}
                  </select>
                </div>
              </div>

              <div className={styles.formGroup}>
                <label>Descripción</label>
                <textarea 
                  style={{ width: "100%", padding: "0.75rem", borderRadius: "8px", border: "1px solid #ddd", minHeight: "80px" }}
                  value={formData.descripcion}
                  onChange={(e) => setFormData({ ...formData, descripcion: e.target.value })}
                  required
                />
              </div>

              <div className={styles.formGroup}>
                <label>URL de Imagen (Opcional)</label>
                <input 
                  type="url"
                  placeholder="https://ejemplo.com/imagen.jpg"
                  style={{ width: "100%", padding: "0.75rem", borderRadius: "8px", border: "1px solid #ddd" }}
                  value={formData.imgUrl}
                  onChange={(e) => setFormData({ ...formData, imgUrl: e.target.value })}
                />
              </div>

              <div className={styles.formGroup}>
                <label>Gramajes Disponibles</label>
                <div style={{ display: "flex", flexWrap: "wrap", gap: "0.5rem", padding: "0.5rem", border: "1px solid #eee", borderRadius: "8px" }}>
                   {gramajes.map(g => (
                    <div 
                      key={g.idGramaje}
                      onClick={() => toggleGramaje(g.idGramaje)}
                      style={{
                        padding: "0.4rem 0.8rem",
                        borderRadius: "20px",
                        fontSize: "0.85rem",
                        cursor: "pointer",
                        background: formData.idGramajes.includes(g.idGramaje) ? "#1a1c1e" : "#f1f3f5",
                        color: formData.idGramajes.includes(g.idGramaje) ? "#fff" : "#666",
                        transition: "all 0.2s"
                      }}
                    >
                      {g.descripcion}
                    </div>
                  ))}
                </div>
              </div>

              <div className={styles.modalActions}>
                <button type="button" onClick={() => setIsModalOpen(false)} className={styles.cancelBtn}>Cancelar</button>
                <button type="submit" className={styles.saveBtn}>Guardar Producto</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
