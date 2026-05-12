"use client";
import { useState, useEffect } from "react";
import { api } from "@/lib/api";
import styles from "../categorias/categorias.module.css"; // Reuse styles

export default function GramajesPage() {
  const [gramajes, setGramajes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingGram, setEditingGram] = useState(null);
  const [formData, setFormData] = useState({ descripcion: "" });

  useEffect(() => {
    fetchGramajes();
  }, []);

  const fetchGramajes = async () => {
    try {
      const res = await api.get("/gramajes");
      setGramajes(res?.data || []);
    } catch (err) {
      console.error(err);
      setGramajes([]);
    } finally {
      setLoading(false);
    }
  };

  const handleOpenModal = (gram = null) => {
    setEditingGram(gram);
    setFormData({ descripcion: gram ? gram.descripcion : "" });
    setIsModalOpen(true);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (editingGram) {
        await api.put(`/gramajes/${editingGram.idGramaje}`, formData);
      } else {
        await api.post("/gramajes", formData);
      }
      fetchGramajes();
      setIsModalOpen(false);
    } catch (err) {
      alert(err.message);
    }
  };

  const handleDelete = async (id) => {
    if (confirm("¿Estás seguro de eliminar este gramaje?")) {
      try {
        await api.delete(`/gramajes/${id}`);
        fetchGramajes();
      } catch (err) {
        alert("No se puede eliminar el gramaje porque está en uso.");
      }
    }
  };

  if (loading) return <div className={styles.loader}>Cargando...</div>;

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <h1>Gestión de Gramajes</h1>
        <button className={styles.addBtn} onClick={() => handleOpenModal()}>
          + Nuevo Gramaje
        </button>
      </div>

      <div className={styles.tableCard}>
        <table className={styles.table}>
          <thead>
            <tr>
              <th>ID</th>
              <th>Descripción</th>
              <th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            {gramajes.map((g) => (
              <tr key={g.idGramaje}>
                <td>{g.idGramaje}</td>
                <td className={styles.nameCell}>{g.descripcion}</td>
                <td className={styles.actions}>
                  <button onClick={() => handleOpenModal(g)} className={styles.editBtn}>✏️</button>
                  <button onClick={() => handleDelete(g.idGramaje)} className={styles.toggleBtn}>🗑️</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {isModalOpen && (
        <div className={styles.overlay}>
          <div className={styles.modal}>
            <h2>{editingGram ? "Editar Gramaje" : "Nuevo Gramaje"}</h2>
            <form onSubmit={handleSubmit}>
              <div className={styles.formGroup}>
                <label>Descripción del Gramaje</label>
                <input 
                  type="text" 
                  value={formData.descripcion}
                  onChange={(e) => setFormData({ descripcion: e.target.value })}
                  placeholder="Ej: 90 gr, 300 gr"
                  required
                />
              </div>
              <div className={styles.modalActions}>
                <button type="button" onClick={() => setIsModalOpen(false)} className={styles.cancelBtn}>Cancelar</button>
                <button type="submit" className={styles.saveBtn}>Guardar</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
