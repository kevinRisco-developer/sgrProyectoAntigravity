"use client";

import { useState, useEffect, useCallback } from 'react';
import { api } from '@/lib/api';

// --- COMPONENTES AUXILIARES ---

const Autocomplete = ({ label, placeholder, onSearch, onSelect, valueField = 'id', labelField = 'nombre' }) => {
  const [query, setQuery] = useState('');
  const [results, setResults] = useState([]);
  const [showDropdown, setShowDropdown] = useState(false);
  const [loading, setLoading] = useState(false);

  const debounceSearch = useCallback(async (q) => {
    if (q.length < 2) {
      setResults([]);
      return;
    }
    setLoading(true);
    try {
      const res = await onSearch(q);
      setResults(res.data || []);
      setShowDropdown(true);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  }, [onSearch]);

  useEffect(() => {
    const timer = setTimeout(() => {
      if (query) debounceSearch(query);
    }, 500);
    return () => clearTimeout(timer);
  }, [query, debounceSearch]);

  return (
    <div className="autocomplete-container">
      <label>{label}</label>
      <input
        type="text"
        placeholder={placeholder}
        value={query}
        onChange={(e) => setQuery(e.target.value)}
        onFocus={() => query.length >= 2 && setShowDropdown(true)}
        className="form-input"
      />
      {loading && <div className="loading-spinner">Buscando...</div>}
      {showDropdown && results.length > 0 && (
        <ul className="dropdown-list">
          {results.map((item, idx) => (
            <li
              key={`${item[valueField]}-${idx}`}
              onClick={() => {
                onSelect(item);
                setQuery(item[labelField]);
                setShowDropdown(false);
              }}
            >
              {item[labelField]} {item.apellido ? ` ${item.apellido}` : ''} 
              <small style={{display: 'block', color: '#666'}}>ID: {item[valueField]}</small>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
};

// --- PÁGINA PRINCIPAL ---

export default function CotizacionesPage() {
  const [view, setView] = useState('list'); // 'list' o 'form'
  const [cotizaciones, setCotizaciones] = useState([]);
  const [loadingList, setLoadingList] = useState(false);
  const [vendedorId, setVendedorId] = useState(null);

  useEffect(() => {
    const id = localStorage.getItem('userId');
    const role = localStorage.getItem('role');
    setVendedorId(id);
    if (view === 'list' && id) {
      cargarCotizaciones(id, role);
    }
  }, [view]);

  const cargarCotizaciones = async (id, role) => {
    setLoadingList(true);
    try {
      const endpoint = role === '1' ? '/engine/cotizaciones/todas' : `/engine/cotizaciones/vendedor/${id}`;
      const res = await api.get(endpoint);
      setCotizaciones(res.data || []);
    } catch (err) {
      console.error("Error al cargar cotizaciones", err);
    } finally {
      setLoadingList(false);
    }
  };

  const handleVerPdf = async (id) => {
    try {
      const blob = await api.getBlob(`/engine/cotizaciones/pdf/${id}`);
      const url = window.URL.createObjectURL(blob);
      window.open(url, '_blank');
    } catch (err) {
      console.error("Error al visualizar el PDF", err);
      alert("No se pudo cargar el PDF. Verifique su conexión o permisos.");
    }
  };

  const [form, setForm] = useState({
    idCliente: '',
    nombreCliente: '',
    idVendedor: '',
    diasCredito: 0,
    observacion: '',
    fechaEmision: new Date().toISOString().split('T')[0]
  });

  const [showGastosModal, setShowGastosModal] = useState(false);
  const [selectedCot, setSelectedCot] = useState(null);
  const [gastos, setGastos] = useState([]);
  const [nuevoGasto, setNuevoGasto] = useState({ categoria: '', descripcion: '', monto: 0 });
  const [resumen, setResumen] = useState(null);
  const [showFinanzasModal, setShowFinanzasModal] = useState(false);

  const handleOpenGastos = async (cot) => {
    setSelectedCot(cot);
    setShowGastosModal(true);
    cargarGastos(cot.id);
  };

  const cargarGastos = async (id) => {
    try {
      const res = await api.get(`/engine/cotizaciones/gastos/${id}`);
      setGastos(res.data || []);
    } catch (err) {
      console.error(err);
    }
  };

  const handleRegistrarGasto = async () => {
    try {
      await api.post("/engine/cotizaciones/gastos", {
        ...nuevoGasto,
        idCotizacion: selectedCot.id
      });
      setNuevoGasto({ categoria: '', descripcion: '', monto: 0 });
      cargarGastos(selectedCot.id);
      cargarCotizaciones(vendedorId, localStorage.getItem('role')); // Recargar para ver el total_gastos actualizado
    } catch (err) {
      alert(err.message);
    }
  };

  const handleOpenFinanzas = async (cot) => {
    try {
      const res = await api.get(`/engine/cotizaciones/finanzas/${cot.id}`);
      setResumen(res.data);
      setShowFinanzasModal(true);
    } catch (err) {
      alert("Error al cargar finanzas");
    }
  };

  const handleCambiarEstado = async (id, nuevoEstado) => {
    if (!confirm(`¿Está seguro de cambiar el estado a ${nuevoEstado === 2 ? 'FINALIZADA' : 'CANCELADA'}?`)) return;
    try {
      await api.patch(`/engine/cotizaciones/${id}/estado?estado=${nuevoEstado}`);
      cargarCotizaciones(vendedorId, localStorage.getItem('role'));
    } catch (err) {
      alert(err.message);
    }
  };

  // Actualizar idVendedor cuando se abre el formulario
  useEffect(() => {
    if (view === 'form' && vendedorId) {
      setForm(prev => ({ ...prev, idVendedor: vendedorId }));
    }
  }, [view, vendedorId]);

  const [detalles, setDetalles] = useState([]);
  const [imagenes, setImagenes] = useState([]);
  const [previews, setPreviews] = useState([]);
  const [showPreview, setShowPreview] = useState(false);

  const agregarDetalle = () => {
    setDetalles([...detalles, {
      idProducto: '',
      nombreProducto: '',
      idTipoUnidad: '',
      tipoUnidad: '',
      cantidad: 1,
      descripcion: '',
      subtotal: 0
    }]);
  };

  const actualizarDetalle = (index, field, value) => {
    const newDetalles = [...detalles];
    newDetalles[index][field] = value;
    setDetalles(newDetalles);
  };

  const eliminarDetalle = (index) => {
    setDetalles(detalles.filter((_, i) => i !== index));
  };

  const handleImageChange = (e) => {
    const files = Array.from(e.target.files);
    setImagenes([...imagenes, ...files]);
    const newPreviews = files.map(file => URL.createObjectURL(file));
    setPreviews([...previews, ...newPreviews]);
  };

  const eliminarImagen = (index) => {
    setImagenes(imagenes.filter((_, i) => i !== index));
    setPreviews(previews.filter((_, i) => i !== index));
  };

  const calcularTotal = () => {
    return detalles.reduce((acc, det) => acc + parseFloat(det.subtotal || 0), 0);
  };

  const handleSubmit = async () => {
    try {
      const formData = new FormData();
      const cotizacionData = {
        idCliente: form.idCliente,
        idVendedor: form.idVendedor,
        diasCredito: form.diasCredito,
        subtotal: calcularTotal(),
        totalGastos: 0,
        totalFinal: calcularTotal(),
        observacion: form.observacion
      };

      formData.append("cotizacion", JSON.stringify(cotizacionData));
      formData.append("detalles", JSON.stringify(detalles));
      imagenes.forEach(img => formData.append("imagenes", img));

      await api.postMultipart("/engine/cotizaciones", formData);
      alert("Cotización creada exitosamente");
      setView('list'); // Volver a la lista tras crear
    } catch (err) {
      alert("Error: " + err.message);
    }
  };

  if (view === 'list') {
    return (
      <div className="container">
        <div className="flex-header">
          <h1 className="title">Mis Cotizaciones</h1>
          <button className="btn-add" onClick={() => setView('form')}>+ Generar Cotización</button>
        </div>

        {loadingList ? <p>Cargando cotizaciones...</p> : (
          <div className="table-container">
            <table className="modern-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Fecha</th>
                  <th>Subtotal</th>
                  <th>Total</th>
                  <th>Estado</th>
                  <th>Acciones</th>
                </tr>
              </thead>
              <tbody>
                {cotizaciones.map(c => (
                  <tr key={c.id}>
                    <td>{c.id}</td>
                    <td>{new Date(c.fechaEmision).toLocaleDateString()}</td>
                    <td>S/ {c.subtotal.toFixed(2)}</td>
                    <td>S/ {c.totalFinal.toFixed(2)}</td>
                    <td>
                      <span className={`status-badge status-${c.estado}`}>
                        {c.estado === 1 ? 'Pendiente' : c.estado === 2 ? 'Finalizada' : 'Cancelada'}
                      </span>
                    </td>
                    <td className="actions-cell">
                      <button className="btn-view" title="Ver PDF" onClick={() => handleVerPdf(c.id)}>
                        📄 PDF
                      </button>
                      {(c.estado === 2 || c.estado === 3) && (
                        <button className="btn-expense" onClick={() => handleOpenGastos(c)}>
                          💰 Gastos
                        </button>
                      )}
                      {c.estado === 1 && (
                        <>
                          <button className="btn-finish" onClick={() => handleCambiarEstado(c.id, 2)}>
                            ✅ Finalizar
                          </button>
                          <button className="btn-cancel" onClick={() => handleCambiarEstado(c.id, 3)}>
                            ❌ Cancelar
                          </button>
                        </>
                      )}
                      <button className="btn-finance" onClick={() => handleOpenFinanzas(c)}>
                        📊 Rentabilidad
                      </button>
                    </td>
                  </tr>
                ))}
                {cotizaciones.length === 0 && (
                  <tr>
                    <td colSpan="6" style={{ textAlign: 'center', padding: '40px' }}>No tienes cotizaciones registradas.</td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        )}
        <style jsx>{`
          .container { padding: 20px; max-width: 1200px; margin: 0 auto; font-family: 'Inter', sans-serif; }
          .flex-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
          .title { color: #1a202c; }
          .btn-add { background: #3182ce; color: white; border: none; padding: 10px 20px; border-radius: 6px; cursor: pointer; font-weight: 600; }
          .modern-table { width: 100%; border-collapse: collapse; background: white; border-radius: 8px; overflow: hidden; box-shadow: 0 1px 3px rgba(0,0,0,0.1); }
          .modern-table th { background: #f7fafc; padding: 15px; text-align: left; border-bottom: 2px solid #edf2f7; color: #4a5568; }
          .modern-table td { padding: 15px; border-bottom: 1px solid #edf2f7; color: #2d3748; }
          .status-badge { padding: 4px 8px; border-radius: 4px; font-size: 12px; font-weight: 600; }
          .status-1 { background: #feebc8; color: #9c4221; }
          .btn-view { background: #edf2f7; border: none; padding: 5px 10px; border-radius: 4px; cursor: pointer; color: #3182ce; }
        `}</style>
      </div>
    );
  }

  return (
    <div className="container">
      <div className="flex-header">
        <h1 className="title">Nueva Cotización</h1>
        <button className="btn-secondary" onClick={() => setView('list')}>Volver a la lista</button>
      </div>

      <div className="form-grid">
        <Autocomplete
          label="Cliente"
          placeholder="Buscar por Razón Social, DNI o RUC..."
          onSearch={(q) => api.get(`/engine/cotizaciones/buscar/clientes?q=${q}`)}
          onSelect={(c) => setForm({...form, idCliente: c.id, nombreCliente: c.nombre})}
        />

        <div className="form-group">
          <label>Fecha Emisión</label>
          <input type="date" value={form.fechaEmision} readOnly className="form-input disabled" />
        </div>

        <div className="form-group">
          <label>Días de Crédito</label>
          <select 
            value={form.diasCredito} 
            onChange={(e) => setForm({...form, diasCredito: e.target.value})}
            className="form-input"
          >
            <option value="0">Contra entrega</option>
            <option value="7">7 días</option>
            <option value="15">15 días</option>
            <option value="30">30 días</option>
          </select>
        </div>
      </div>

      <div className="details-section">
        <div className="flex-header">
          <h2>Detalles de Cotización</h2>
          <button onClick={agregarDetalle} className="btn-add"> + Agregar Detalle</button>
        </div>

        <table className="details-table">
          <thead>
            <tr>
              <th>Producto</th>
              <th>Unidad</th>
              <th>Cant.</th>
              <th>Descripción</th>
              <th>Subtotal</th>
              <th>P. Unit</th>
              <th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            {detalles.map((det, index) => (
              <tr key={index}>
                <td>
                   <Autocomplete
                      placeholder="Producto..."
                      valueField="idProducto"
                      onSearch={(q) => api.get(`/engine/cotizaciones/buscar/productos?q=${q}`)}
                      onSelect={(p) => {
                        actualizarDetalle(index, 'idProducto', p.idProducto);
                        actualizarDetalle(index, 'nombreProducto', p.nombre);
                      }}
                    />
                </td>
                <td>
                  <Autocomplete
                      placeholder="Und..."
                      labelField="tipo"
                      onSearch={(q) => api.get(`/engine/cotizaciones/buscar/unidades?q=${q}`)}
                      onSelect={(u) => {
                        actualizarDetalle(index, 'idTipoUnidad', u.id);
                        actualizarDetalle(index, 'tipoUnidad', u.tipo);
                      }}
                    />
                </td>
                <td>
                  <input 
                    type="number" 
                    value={det.cantidad} 
                    onChange={(e) => actualizarDetalle(index, 'cantidad', e.target.value)}
                    className="table-input"
                  />
                </td>
                <td>
                  <textarea 
                    value={det.descripcion} 
                    onChange={(e) => actualizarDetalle(index, 'descripcion', e.target.value)}
                    className="table-input"
                  />
                </td>
                <td>
                  <input 
                    type="number" 
                    value={det.subtotal} 
                    onChange={(e) => actualizarDetalle(index, 'subtotal', e.target.value)}
                    className="table-input"
                  />
                </td>
                <td className="read-only">
                  {(det.subtotal / (det.cantidad || 1)).toFixed(2)}
                </td>
                <td>
                  <button onClick={() => eliminarDetalle(index)} className="btn-delete">Eliminar</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>

        <div className="total-section">
          <h3>TOTAL GENERAL: S/ {calcularTotal().toFixed(2)}</h3>
        </div>
      </div>

      <div className="images-section">
        <h3>Imágenes Temporales (Referenciales para PDF)</h3>
        <input type="file" multiple onChange={handleImageChange} accept="image/*" className="file-input" />
        <div className="preview-grid">
          {previews.map((src, index) => (
            <div key={index} className="preview-card">
              <img src={src} alt="preview" />
              <button onClick={() => eliminarImagen(index)}>×</button>
            </div>
          ))}
        </div>
      </div>

      <div className="actions">
         <button onClick={() => setShowPreview(true)} className="btn-preview">Continuar (Vista Previa)</button>
      </div>

      {showPreview && (
        <div className="modal">
          <div className="modal-content">
            <h2>Vista Preliminar de Cotización</h2>
            <div className="document-preview">
               <header>
                 <h1>RISCO SAC - COTIZACIÓN</h1>
                 <p>ID: [PENDIENTE GENERACIÓN]</p>
               </header>
               <section>
                 <p><strong>Cliente:</strong> {form.nombreCliente}</p>
                 <p><strong>Días de Crédito:</strong> {form.diasCredito === 0 ? 'Contra entrega' : form.diasCredito + ' días'}</p>
                 <p><strong>Vendedor:</strong> {vendedorId}</p>
               </section>
               <table>
                 <thead>
                   <tr>
                     <th>Cant.</th>
                     <th>Descripción</th>
                     <th>Unidad</th>
                     <th>Subtotal</th>
                   </tr>
                 </thead>
                 <tbody>
                   {detalles.map((d, i) => (
                     <tr key={i}>
                       <td>{d.cantidad}</td>
                       <td>
                         <strong>{d.nombreProducto}</strong><br/>
                         <small>{d.descripcion}</small>
                       </td>
                       <td>{d.tipoUnidad}</td>
                       <td>S/ {parseFloat(d.subtotal).toFixed(2)}</td>
                     </tr>
                   ))}
                 </tbody>
               </table>
               <div className="total-right">
                 <h3>TOTAL: S/ {calcularTotal().toFixed(2)}</h3>
               </div>
               <div className="preview-images">
                  {previews.map((src, i) => <img key={i} src={src} width="100" />)}
               </div>
            </div>
            <div className="modal-actions">
              <button onClick={() => setShowPreview(false)} className="btn-secondary">Regresar</button>
              <button onClick={handleSubmit} className="btn-primary">Crear Cotización</button>
            </div>
          </div>
        </div>
      )}

      {showGastosModal && (
        <div className="modal">
          <div className="modal-content">
            <h2>Gastos de Producción - {selectedCot?.id}</h2>
            <div className="expense-form">
              <input 
                type="text" 
                placeholder="Categoría (Ej: Papelería)" 
                value={nuevoGasto.categoria}
                onChange={(e) => setNuevoGasto({...nuevoGasto, categoria: e.target.value})}
                className="form-input"
              />
              <input 
                type="text" 
                placeholder="Descripción" 
                value={nuevoGasto.descripcion}
                onChange={(e) => setNuevoGasto({...nuevoGasto, descripcion: e.target.value})}
                className="form-input"
              />
              <input 
                type="number" 
                placeholder="Monto" 
                value={nuevoGasto.monto}
                onChange={(e) => setNuevoGasto({...nuevoGasto, monto: parseFloat(e.target.value)})}
                className="form-input"
              />
              <button onClick={handleRegistrarGasto} className="btn-primary">Registrar</button>
            </div>
            
            <div className="expenses-list">
              <table className="modern-table small">
                <thead>
                  <tr>
                    <th>Categoría</th>
                    <th>Descripción</th>
                    <th>Monto</th>
                  </tr>
                </thead>
                <tbody>
                  {gastos.map((g, i) => (
                    <tr key={i}>
                      <td>{g.categoria}</td>
                      <td>{g.descripcion}</td>
                      <td>S/ {g.monto.toFixed(2)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <div className="modal-actions">
              <button onClick={() => setShowGastosModal(false)} className="btn-secondary">Cerrar</button>
            </div>
          </div>
        </div>
      )}

      {showFinanzasModal && (
        <div className="modal">
          <div className="modal-content finance-modal">
            <h2>Análisis de Rentabilidad - {resumen?.idCotizacion}</h2>
            <div className="finance-grid">
              <div className="finance-card">
                <small>Ingreso Total</small>
                <p>S/ {resumen?.totalIngresos.toFixed(2)}</p>
              </div>
              <div className="finance-card">
                <small>Gastos Totales</small>
                <p className="text-red">S/ {resumen?.totalGastos.toFixed(2)}</p>
              </div>
              <div className={`finance-card ${resumen?.utilidad >= 0 ? 'bg-green' : 'bg-red'}`}>
                <small>Utilidad / Pérdida</small>
                <p>S/ {resumen?.utilidad.toFixed(2)}</p>
              </div>
              <div className="finance-card">
                <small>Margen</small>
                <p>{resumen?.porcentajeUtilidad.toFixed(1)}%</p>
              </div>
            </div>
            
            {localStorage.getItem('role') === '2' && (
              <div className="vendedor-details">
                <p>💡 Como vendedor, asegúrate de registrar todos los gastos operativos para una métrica real.</p>
              </div>
            )}

            <div className="modal-actions">
              <button onClick={() => setShowFinanzasModal(false)} className="btn-secondary">Cerrar</button>
            </div>
          </div>
        </div>
      )}

      <style jsx>{`
        .container { padding: 20px; max-width: 1200px; margin: 0 auto; font-family: 'Inter', sans-serif; }
        .title { color: #1a202c; border-bottom: 2px solid #edf2f7; padding-bottom: 10px; margin-bottom: 30px; }
        .form-grid { display: grid; grid-template-columns: 2fr 1fr 1fr; gap: 20px; margin-bottom: 30px; }
        .form-group label { display: block; margin-bottom: 5px; font-weight: 600; color: #4a5568; }
        .form-input { width: 100%; padding: 10px; border: 1px solid #cbd5e0; border-radius: 6px; }
        .disabled { background: #f7fafc; cursor: not-allowed; }
        
        .details-section { background: white; padding: 20px; border-radius: 8px; box-shadow: 0 1px 3px rgba(0,0,0,0.1); }
        .flex-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
        .btn-add { background: #3182ce; color: white; border: none; padding: 10px 20px; border-radius: 6px; cursor: pointer; }
        
        .details-table { width: 100%; border-collapse: collapse; }
        .details-table th { text-align: left; background: #f7fafc; padding: 12px; border-bottom: 2px solid #edf2f7; }
        .details-table td { padding: 10px; border-bottom: 1px solid #edf2f7; }
        .table-input { width: 100%; padding: 8px; border: 1px solid #e2e8f0; border-radius: 4px; }
        .read-only { font-weight: 600; color: #2d3748; }
        .btn-delete { color: #e53e3e; background: none; border: none; cursor: pointer; }
        
        .total-section { text-align: right; margin-top: 20px; }
        .total-section h3 { font-size: 24px; color: #2d3748; }
        
        .images-section { margin-top: 40px; }
        .preview-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(150px, 1fr)); gap: 15px; margin-top: 20px; }
        .preview-card { position: relative; border-radius: 8px; overflow: hidden; border: 1px solid #e2e8f0; }
        .preview-card img { width: 100%; height: 150px; object-fit: cover; }
        .preview-card button { position: absolute; top: 5px; right: 5px; background: rgba(229, 62, 62, 0.8); color: white; border: none; border-radius: 50%; width: 25px; height: 25px; cursor: pointer; }
        
        .actions { margin-top: 50px; text-align: center; }
        .btn-preview { background: #38a169; color: white; padding: 15px 40px; font-size: 18px; border: none; border-radius: 8px; cursor: pointer; transition: 0.2s; }
        .btn-preview:hover { background: #2f855a; }

        .modal { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0,0,0,0.5); display: flex; align-items: center; justify-content: center; z-index: 1000; }
        .modal-content { background: white; padding: 40px; border-radius: 12px; max-width: 800px; width: 90%; max-height: 90vh; overflow-y: auto; }
        .document-preview { border: 2px solid #e2e8f0; padding: 40px; border-radius: 8px; margin: 20px 0; }
        .document-preview header { text-align: center; margin-bottom: 40px; }
        .document-preview table { width: 100%; border-collapse: collapse; margin-top: 20px; }
        .document-preview th, .document-preview td { padding: 10px; border-bottom: 1px solid #edf2f7; text-align: left; }
        .total-right { text-align: right; margin-top: 20px; }
        
        .modal-actions { display: flex; justify-content: flex-end; gap: 15px; margin-top: 30px; }
        .btn-secondary { background: #edf2f7; padding: 10px 20px; border: none; border-radius: 6px; cursor: pointer; }
        .btn-primary { background: #3182ce; color: white; padding: 10px 30px; border: none; border-radius: 6px; cursor: pointer; }

        .autocomplete-container { position: relative; }
        .dropdown-list { position: absolute; top: 100%; left: 0; right: 0; background: white; border: 1px solid #e2e8f0; border-radius: 4px; list-style: none; padding: 0; margin: 0; z-index: 100; box-shadow: 0 4px 6px rgba(0,0,0,0.1); }
        .dropdown-list li { padding: 10px; cursor: pointer; border-bottom: 1px solid #f7fafc; }
        .dropdown-list li:hover { background: #ebf8ff; }

        .actions-cell { display: flex; gap: 8px; }
        .btn-expense { background: #ed8936; color: white; border: none; padding: 5px 10px; border-radius: 4px; cursor: pointer; font-size: 12px; }
        .btn-finance { background: #38a169; color: white; border: none; padding: 5px 10px; border-radius: 4px; cursor: pointer; font-size: 12px; }
        .btn-finish { background: #48bb78; color: white; border: none; padding: 5px 10px; border-radius: 4px; cursor: pointer; font-size: 12px; }
        .btn-cancel { background: #e53e3e; color: white; border: none; padding: 5px 10px; border-radius: 4px; cursor: pointer; font-size: 12px; }
        
        .status-2 { background: #c6f6d5; color: #22543d; }
        .status-3 { background: #fed7d7; color: #822727; }

        .expense-form { display: grid; grid-template-columns: 1fr 2fr 1fr auto; gap: 10px; margin-bottom: 20px; }
        .modern-table.small { font-size: 14px; }
        .finance-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 20px; margin: 20px 0; }
        .finance-card { padding: 20px; border-radius: 10px; background: #f7fafc; border: 1px solid #e2e8f0; }
        .finance-card p { font-size: 24px; font-weight: 700; margin: 0; }
        .text-red { color: #e53e3e; }
        .bg-green { background: #c6f6d5 !important; }
        .bg-red { background: #fed7d7 !important; }
        .vendedor-details { margin-top: 20px; padding: 15px; background: #ebf8ff; border-radius: 8px; border-left: 4px solid #3182ce; }
      `}</style>
    </div>
  );
}
