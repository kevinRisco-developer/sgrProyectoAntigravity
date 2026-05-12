"use client";
import { useState, useEffect } from "react";
import { api } from "@/lib/api";
import styles from "./categorias.module.css";

export default function CategoriasPage() {
  const [categorias, setCategorias] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingCat, setEditingCat] = useState(null);
  const [formData, setFormData] = useState({ nombre: "" });

  useEffect(() => {
    fetchCategorias();
  }, []);

  const fetchCategorias = async () => {
    try {
      const res = await api.get("/categorias");
      console.log("DEBUG - Categorías Recibidas:", res?.data);
      setCategorias(res?.data || []);
    } catch (err) {
      setError("No se pudieron cargar las categorías");
      setCategorias([]);
    } finally {
      setLoading(false);
    }
  };

  const handleOpenModal = (cat = null) => {
    setEditingCat(cat);
    setFormData({ nombre: cat ? cat.nombre : "" });
    setIsModalOpen(true);
  };

  const handleCloseModal = () => {
    setIsModalOpen(false);
    setEditingCat(null);
    setFormData({ nombre: "" });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (editingCat) {
        await api.put(`/categorias/${editingCat.idCategoria}`, formData);
      } else {
        await api.post("/categorias", formData);
      }
      fetchCategorias();
      handleCloseModal();
    } catch (err) {
      alert(err.message);
    }
  };

  const toggleEstado = async (cat) => {
    const nuevoEstado = cat.estado === 1 ? 0 : 1;
    try {
      await api.patch(`/categorias/${cat.idCategoria}/estado/${nuevoEstado}`);
      fetchCategorias();
    } catch (err) {
      alert("Error al cambiar el estado");
    }
  };

  if (loading) return <div className={styles.loader}>Cargando...</div>;

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <h1>Gestión de Categorías</h1>
        <button className={styles.addBtn} onClick={() => handleOpenModal()}>
          + Nueva Categoría
        </button>
      </div>

      {error && <div className={styles.error}>{error}</div>}

      <div className={styles.tableCard}>
        <table className={styles.table}>
          <thead>
            <tr>
              <th>ID</th>
              <th>Nombre</th>
              <th>Estado</th>
              <th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            {categorias.map((cat) => (
              <tr key={cat.idCategoria}>
                <td>{cat.idCategoria}</td>
                <td className={styles.nameCell}>{cat.nombre}</td>
                <td>
                  <span className={`${styles.badge} ${cat.estado === 1 ? styles.active : styles.inactive}`}>
                    {cat.estado === 1 ? "Activo" : "Inactivo"}
                  </span>
                </td>
                <td className={styles.actions}>
                  <button onClick={() => handleOpenModal(cat)} className={styles.editBtn}>✏️</button>
                  <button onClick={() => toggleEstado(cat)} className={styles.toggleBtn}>
                    {cat.estado === 1 ? "🚫" : "✅"}
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {isModalOpen && (
        <div className={styles.overlay}>
          <div className={styles.modal}>
            <h2>{editingCat ? "Editar Categoría" : "Nueva Categoría"}</h2>
            <form onSubmit={handleSubmit}>
              <div className={styles.formGroup}>
                <label>Nombre de la Categoría</label>
                <input 
                  type="text" 
                  value={formData.nombre}
                  onChange={(e) => setFormData({ ...formData, nombre: e.target.value })}
                  placeholder="Ej: Impresión Offset"
                  required
                />
              </div>
              <div className={styles.modalActions}>
                <button type="button" onClick={handleCloseModal} className={styles.cancelBtn}>Cancelar</button>
                <button type="submit" className={styles.saveBtn}>Guardar</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
