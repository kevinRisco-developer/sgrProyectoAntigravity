"use client";
import { useState, useEffect } from "react";
import { api } from "@/lib/api";
import styles from "../categorias/categorias.module.css";

export default function ClientesPage() {
  const [clientes, setClientes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingCliente, setEditingCliente] = useState(null);
  const [isConsulting, setIsConsulting] = useState(false);

  const [formData, setFormData] = useState({
    nombre: "",
    apellido: "",
    correo: "",
    telefono: "",
  });

  const [docType, setDocType] = useState("DNI");
  const [docNumber, setDocNumber] = useState("");

  useEffect(() => {
    fetchClientes();
  }, []);

  const fetchClientes = async () => {
    try {
      const res = await api.get("/clientes");
      setClientes(res?.data || []);
    } catch (err) {
      console.error("Error obteniendo clientes", err);
      // Puede arrojar error si es Admin (Rol 1) o Vendedor (Rol 2) pero no tiene el token bien, etc.
    } finally {
      setLoading(false);
    }
  };

  const handleOpenModal = (cliente = null) => {
    setEditingCliente(cliente);
    if (cliente) {
      setFormData({
        nombre: cliente.nombre || "",
        apellido: cliente.apellido || "",
        correo: cliente.correo || "",
        telefono: cliente.telefono || "",
      });
      setDocNumber("");
    } else {
      setFormData({ nombre: "", apellido: "", correo: "", telefono: "" });
      setDocNumber("");
      setDocType("DNI");
    }
    setIsModalOpen(true);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (editingCliente) {
        await api.put(`/clientes/${editingCliente.idUsuario}`, formData);
      } else {
        if (!docNumber) {
          alert("Por favor, ingrese el número de DNI o RUC.");
          return;
        }
        await api.post("/clientes", { ...formData, idUsuario: docNumber });
        alert("Cliente creado exitosamente. Se ha enviado un correo con sus credenciales.");
      }
      fetchClientes();
      setIsModalOpen(false);
    } catch (err) {
      alert(err.message || "Error al guardar el cliente");
    }
  };

  const handleConsultarAPI = async () => {
    if (!docNumber) return;
    setIsConsulting(true);
    try {
      const endpoint = docType === "DNI" 
        ? `/clientes/consulta/dni/${docNumber}` 
        : `/clientes/consulta/ruc/${docNumber}`;
        
      const res = await api.get(endpoint);
      if (res?.data) {
        setFormData(prev => ({
          ...prev,
          nombre: res.data.nombre || "",
          apellido: res.data.apellido || ""
        }));
      }
    } catch (err) {
      alert(err.message || "Error al consultar API");
    } finally {
      setIsConsulting(false);
    }
  };

  const toggleEstado = async (cliente) => {
    const nuevoEstado = cliente.estado === 1 ? 0 : 1;
    if (nuevoEstado === 0) {
      if (!window.confirm("¿Estás seguro de desactivar al cliente? No podrá iniciar sesión.")) return;
    }
    try {
      await api.patch(`/clientes/${cliente.idUsuario}/estado/${nuevoEstado}`);
      fetchClientes();
    } catch (err) {
      alert("Error al cambiar el estado");
    }
  };

  if (loading) return <div className={styles.loader}>Cargando Clientes...</div>;

  return (
    <div className={styles.container} style={{ maxWidth: "1200px" }}>
      <div className={styles.header}>
        <h1>Gestión de Clientes</h1>
        <button className={styles.addBtn} onClick={() => handleOpenModal()}>
          + Nuevo Cliente
        </button>
      </div>

      <div className={styles.tableCard}>
        <table className={styles.table}>
          <thead>
            <tr>
              <th>ID</th>
              <th>Nombre y Apellido</th>
              <th>Correo</th>
              <th>Teléfono</th>
              <th>Estado</th>
              <th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            {clientes.length > 0 ? clientes.map((c) => (
              <tr key={c.idUsuario}>
                <td>CLI-{c.idUsuario}</td>
                <td>
                  <div style={{ fontWeight: "500" }}>{c.nombre} {c.apellido}</div>
                  <small style={{ color: "#888" }}>Registrado: {new Date(c.fechaCreacion).toLocaleDateString()}</small>
                </td>
                <td>{c.correo}</td>
                <td>{c.telefono || "N/A"}</td>
                <td>
                  <span className={`${styles.badge} ${c.estado === 1 ? styles.active : styles.inactive}`}>
                    {c.estado === 1 ? "Activo" : "Inactivo"}
                  </span>
                </td>
                <td className={styles.actions}>
                  <button onClick={() => handleOpenModal(c)} className={styles.editBtn}>✏️</button>
                  <button onClick={() => toggleEstado(c)} className={styles.toggleBtn}>
                    {c.estado === 1 ? "🚫" : "✅"}
                  </button>
                </td>
              </tr>
            )) : (
              <tr>
                <td colSpan="6" style={{ textAlign: "center", padding: "2rem", color: "#666" }}>
                  No hay clientes registrados o no tienes permisos para verlos.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>

      {isModalOpen && (
        <div className={styles.overlay}>
          <div className={styles.modal} style={{ maxWidth: "600px" }}>
            <h2>{editingCliente ? "Editar Cliente" : "Nuevo Cliente"}</h2>
            
            {/* Solo mostramos la consulta a SUNAT/RENIEC si estamos creando un nuevo cliente */}
            {!editingCliente && (
              <div style={{ background: "#f8f9fa", padding: "1rem", borderRadius: "8px", marginBottom: "1.5rem", border: "1px solid #eee" }}>
                <div style={{ display: "flex", gap: "10px", alignItems: "flex-end" }}>
                  <div style={{ flex: 1 }}>
                    <label style={{ display: "block", fontSize: "0.85rem", marginBottom: "0.5rem", color: "#666" }}>Documento</label>
                    <select 
                      value={docType} 
                      onChange={(e) => setDocType(e.target.value)}
                      style={{ padding: "0.6rem", borderRadius: "8px", border: "1px solid #ddd", width: "100%", background: "#fff" }}
                    >
                      <option value="DNI">DNI (Persona Natural)</option>
                      <option value="RUC">RUC (Empresa)</option>
                    </select>
                  </div>
                  <div style={{ flex: 2 }}>
                    <input 
                      type="text" 
                      placeholder={`Ingrese ${docType}...`}
                      value={docNumber}
                      onChange={(e) => setDocNumber(e.target.value)}
                      style={{ padding: "0.6rem", borderRadius: "8px", border: "1px solid #ddd", width: "100%" }}
                    />
                  </div>
                  <button 
                    type="button" 
                    onClick={handleConsultarAPI}
                    disabled={isConsulting || !docNumber}
                    style={{ 
                      padding: "0.6rem 1rem", 
                      background: "#1a1c1e", 
                      color: "#fff", 
                      border: "none", 
                      borderRadius: "8px", 
                      cursor: "pointer",
                      opacity: isConsulting || !docNumber ? 0.7 : 1
                    }}
                  >
                    {isConsulting ? "Buscando..." : "Consultar"}
                  </button>
                </div>
              </div>
            )}

            <form onSubmit={handleSubmit}>
              <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: "1rem", marginBottom: "1rem" }}>
                <div className={styles.formGroup}>
                  <label>Nombre / Razón Social</label>
                  <input 
                    type="text" 
                    value={formData.nombre}
                    onChange={(e) => setFormData({ ...formData, nombre: e.target.value })}
                    required
                  />
                </div>
                <div className={styles.formGroup}>
                  <label>Apellidos</label>
                  <input 
                    type="text" 
                    value={formData.apellido}
                    onChange={(e) => setFormData({ ...formData, apellido: e.target.value })}
                    placeholder={docType === "RUC" && !editingCliente ? "No aplica" : ""}
                  />
                </div>
              </div>

              <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: "1rem" }}>
                <div className={styles.formGroup}>
                  <label>Correo Electrónico (Para envío de clave)</label>
                  <input 
                    type="email" 
                    value={formData.correo}
                    onChange={(e) => setFormData({ ...formData, correo: e.target.value })}
                    required
                  />
                </div>
                <div className={styles.formGroup}>
                  <label>Teléfono</label>
                  <input 
                    type="text" 
                    value={formData.telefono}
                    onChange={(e) => setFormData({ ...formData, telefono: e.target.value })}
                  />
                </div>
              </div>

              {!editingCliente && (
                <div style={{ fontSize: "0.85rem", color: "#666", marginTop: "1rem", display: "flex", alignItems: "center", gap: "8px" }}>
                  <span>🔒</span> La contraseña se generará automáticamente y se enviará por correo.
                </div>
              )}

              <div className={styles.modalActions} style={{ marginTop: "1.5rem" }}>
                <button type="button" onClick={() => setIsModalOpen(false)} className={styles.cancelBtn}>Cancelar</button>
                <button type="submit" className={styles.saveBtn}>Guardar Cliente</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
