const REGIMENES = [
  ['601', 'General de Ley Personas Morales'], ['603', 'Personas Morales con Fines no Lucrativos'],
  ['605', 'Sueldos y Salarios'], ['606', 'Arrendamiento'], ['607', 'Enajenación o Adquisición de Bienes'],
  ['608', 'Demás Ingresos'], ['612', 'Personas Físicas con Act. Empresariales'],
  ['616', 'Sin Obligaciones Fiscales'], ['621', 'Incorporación Fiscal'],
  ['625', 'Plataformas Tecnológicas'], ['626', 'Simplificado de Confianza']
];

const state = { page: 0, totalPages: 0, actual: null };

export function init() {
  const reg = document.getElementById('facturaReceptorRegimen');
  if (reg) reg.innerHTML = '<option value="">Del cliente / automático</option>' +
    REGIMENES.map(r => `<option value="${r[0]}">${r[0]} - ${r[1]}</option>`).join('');

  if (!Utils.hasPermiso('FACTURAS_CREAR')) document.getElementById('btnNuevaFactura').style.display = 'none';

  document.getElementById('btnNuevaFactura').addEventListener('click', () => abrirNueva(null));
  document.getElementById('btnBuscarVentaFactura').addEventListener('click', buscarVenta);
  document.getElementById('btnEmitirFactura').addEventListener('click', emitir);
  document.getElementById('btnImprimirFactura').addEventListener('click', () => state.actual && imprimir(state.actual));
  document.getElementById('tableFacturasBody').addEventListener('click', onTabla);
  document.getElementById('filtroFacturaTexto').addEventListener('input', Utils.debounce(() => cargar(0), 400));
  ['filtroFacturaEstado', 'filtroFacturaDesde', 'filtroFacturaHasta'].forEach(id =>
    document.getElementById(id).addEventListener('change', () => cargar(0)));

  cargar(0);

  // Venga desde "Facturar" en Historial de ventas
  let pendiente = null;
  try { pendiente = sessionStorage.getItem('facturarVenta'); sessionStorage.removeItem('facturarVenta'); } catch (e) { /* sin storage */ }
  if (pendiente && Utils.hasPermiso('FACTURAS_CREAR')) abrirNueva(parseInt(pendiente));
}

function filtros() {
  const p = new URLSearchParams();
  const t = document.getElementById('filtroFacturaTexto').value.trim();
  const e = document.getElementById('filtroFacturaEstado').value;
  const d = document.getElementById('filtroFacturaDesde').value;
  const h = document.getElementById('filtroFacturaHasta').value;
  if (t) p.set('texto', t);
  if (e) p.set('estado', e);
  if (d) p.set('fechaInicio', d + 'T00:00:00');
  if (h) p.set('fechaFin', h + 'T23:59:59');
  return p;
}

async function cargar(page) {
  state.page = page;
  const p = filtros();
  try {
    const stats = await API.get('/facturas/stats?' + p.toString());
    document.getElementById('statEmitidas').textContent = stats.emitidas;
    document.getElementById('statCanceladas').textContent = stats.canceladas;
    document.getElementById('statTotal').textContent = Utils.formatMonto(stats.totalEmitido);
    document.getElementById('statIva').textContent = Utils.formatMonto(stats.ivaEmitido);
    p.delete('estado');
    const e = document.getElementById('filtroFacturaEstado').value;
    if (e) p.set('estado', e);
    p.set('page', page); p.set('size', 15);
    const data = await API.get('/facturas?' + p.toString());
    state.totalPages = data.totalPages;
    render(data.content);
    paginar();
  } catch (err) {
    Utils.showToast(err.message, 'error');
  }
}

function render(lista) {
  const tb = document.getElementById('tableFacturasBody');
  if (!lista.length) {
    tb.innerHTML = '<tr><td colspan="8"><div class="empty-state"><i class="fas fa-file-invoice"></i><p>No hay facturas</p></div></td></tr>';
    return;
  }
  tb.innerHTML = lista.map(f => {
    const cancelada = f.estado === 'CANCELADA';
    const badge = cancelada ? '<span class="badge bg-danger">Cancelada</span>' : '<span class="badge bg-success">Emitida</span>';
    const puedeCancelar = !cancelada && Utils.hasPermiso('FACTURAS_CANCELAR');
    return `<tr${cancelada ? ' class="text-muted"' : ''}>
      <td><strong>${Utils.esc(f.folioTexto)}</strong></td>
      <td>${Utils.formatDateTime(f.fecha)}</td>
      <td>#${f.idVenta ?? ''}</td>
      <td>${Utils.esc(f.receptorNombre || '')}</td>
      <td>${Utils.esc(f.receptorRfc || '')}</td>
      <td class="text-end">${Utils.formatMonto(f.total)}</td>
      <td>${badge}</td>
      <td class="text-end">
        <button class="btn btn-sm btn-light" data-ver="${f.idFactura}" title="Ver"><i class="fas fa-eye"></i></button>
        <button class="btn btn-sm btn-light" data-imprimir="${f.idFactura}" title="Imprimir"><i class="fas fa-print"></i></button>
        ${puedeCancelar ? `<button class="btn btn-sm btn-light text-danger" data-cancelar="${f.idFactura}" data-folio="${Utils.esc(f.folioTexto)}" title="Cancelar"><i class="fas fa-ban"></i></button>` : ''}
      </td></tr>`;
  }).join('');
}

function paginar() {
  const c = document.getElementById('paginationFacturas');
  if (state.totalPages <= 1) { c.innerHTML = ''; return; }
  let h = '<nav><ul class="pagination pagination-sm justify-content-center mb-0">';
  for (let i = 0; i < state.totalPages; i++) {
    h += `<li class="page-item ${i === state.page ? 'active' : ''}"><a class="page-link" href="#" data-page="${i}">${i + 1}</a></li>`;
  }
  c.innerHTML = h + '</ul></nav>';
  c.querySelectorAll('[data-page]').forEach(a => a.addEventListener('click', e => {
    e.preventDefault(); cargar(parseInt(a.dataset.page));
  }));
}

async function onTabla(e) {
  const ver = e.target.closest('[data-ver]');
  const imp = e.target.closest('[data-imprimir]');
  const can = e.target.closest('[data-cancelar]');
  try {
    if (ver) abrirDetalle(await API.get('/facturas/' + ver.dataset.ver));
    else if (imp) imprimir(await API.get('/facturas/' + imp.dataset.imprimir));
    else if (can) await cancelar(parseInt(can.dataset.cancelar), can.dataset.folio);
  } catch (err) { Utils.showToast(err.message, 'error'); }
}

// ---------------------------------------------------------------- nueva
function abrirNueva(idVenta) {
  ['facturaIdVenta', 'facturaReceptorNombre', 'facturaReceptorRfc', 'facturaReceptorRegimen', 'facturaReceptorCp', 'facturaNota']
    .forEach(id => { document.getElementById(id).value = ''; });
  document.getElementById('facturaVentaResumen').innerHTML = '';
  new bootstrap.Modal(document.getElementById('facturaModal')).show();
  if (idVenta) {
    document.getElementById('facturaIdVenta').value = idVenta;
    buscarVenta();
  }
}

async function buscarVenta() {
  const id = parseInt(document.getElementById('facturaIdVenta').value);
  const box = document.getElementById('facturaVentaResumen');
  if (!id) { box.innerHTML = '<span class="text-danger">Escribe el número de venta</span>'; return; }
  try {
    const v = await API.get('/ventas/' + id);
    const previas = await API.get('/facturas/venta/' + id);
    const vigente = previas.find(f => f.estado === 'EMITIDA');
    box.innerHTML = `<div class="p-2 rounded border">
      <strong>Venta #${v.idVenta}</strong> &middot; ${Utils.formatDateTime(v.fecha)} &middot; ${Utils.formatMonto(v.total)}
      &middot; ${Utils.esc(v.clienteNombre || 'Sin cliente (Público en general)')}
      &middot; ${Utils.esc(v.estado)}
      ${vigente ? `<div class="text-danger mt-1">Ya tiene la factura ${Utils.esc(vigente.folioTexto)} vigente.</div>` : ''}
    </div>`;
  } catch (err) { box.innerHTML = `<span class="text-danger">${Utils.esc(err.message)}</span>`; }
}

async function emitir() {
  const idVenta = parseInt(document.getElementById('facturaIdVenta').value);
  if (!idVenta) { Utils.showToast('Escribe el número de venta', 'warning'); return; }
  const v = id => document.getElementById(id).value.trim();
  const body = {
    idVenta,
    receptorNombre: v('facturaReceptorNombre') || null,
    receptorRfc: v('facturaReceptorRfc').toUpperCase() || null,
    receptorRegimen: v('facturaReceptorRegimen') || null,
    receptorCp: v('facturaReceptorCp') || null,
    nota: v('facturaNota') || null
  };
  const btn = document.getElementById('btnEmitirFactura');
  btn.disabled = true;
  try {
    const f = await API.post('/facturas', body);
    bootstrap.Modal.getInstance(document.getElementById('facturaModal'))?.hide();
    Utils.showToast('Factura ' + f.folioTexto + ' emitida', 'success');
    cargar(0);
    abrirDetalle(f);
  } catch (err) {
    Utils.showToast(err.message, 'error');
  } finally { btn.disabled = false; }
}

async function cancelar(id, folio) {
  const motivo = await Utils.promptInput('Motivo de cancelación de ' + folio, 'Escribe el motivo (mínimo 5 caracteres)...');
  if (!motivo) return;
  await API.post('/facturas/' + id + '/cancelar', { motivo });
  Utils.showToast('Factura cancelada', 'success');
  cargar(state.page);
}

// -------------------------------------------------------------- detalle
function abrirDetalle(f) {
  state.actual = f;
  document.getElementById('facturaDetalleTitulo').textContent = 'Factura ' + f.folioTexto + (f.estado === 'CANCELADA' ? ' (CANCELADA)' : '');
  const filas = f.conceptos.map(c => `<tr><td>${Utils.esc(c.descripcion)}</td><td class="text-end">${c.cantidad}</td>
    <td class="text-end">${Utils.formatMonto(c.valorUnitario)}</td><td class="text-end">${Utils.formatMonto(c.importe)}</td></tr>`).join('');
  document.getElementById('facturaDetalleBody').innerHTML = `
    ${f.estado === 'CANCELADA' ? `<div class="alert alert-danger py-2">Cancelada el ${Utils.formatDateTime(f.fechaCancelacion)} por ${Utils.esc(f.canceladaPor || '')}: ${Utils.esc(f.motivoCancelacion || '')}</div>` : ''}
    <div class="row g-3 small mb-3">
      <div class="col-md-6"><strong>Emisor</strong><br>${Utils.esc(f.emisorNombre)}<br>RFC ${Utils.esc(f.emisorRfc)}<br>Régimen ${Utils.esc(f.emisorRegimen || '—')} &middot; C.P. ${Utils.esc(f.emisorCp || '—')}</div>
      <div class="col-md-6"><strong>Receptor</strong><br>${Utils.esc(f.receptorNombre)}<br>RFC ${Utils.esc(f.receptorRfc)}<br>Régimen ${Utils.esc(f.receptorRegimen || '—')} &middot; C.P. ${Utils.esc(f.receptorCp || '—')}
        ${f.receptorDomicilio ? '<br>' + Utils.esc(f.receptorDomicilio) : ''}</div>
      <div class="col-md-6">Fecha: ${Utils.formatDateTime(f.fecha)} &middot; Venta #${f.idVenta}</div>
      <div class="col-md-6">Método: ${f.metodoPago} &middot; Forma de pago: ${Utils.esc(f.formaPago || '')}</div>
    </div>
    <table class="table table-sm"><thead><tr><th>Concepto</th><th class="text-end">Cant.</th><th class="text-end">V. unitario</th><th class="text-end">Importe</th></tr></thead><tbody>${filas}</tbody></table>
    <div class="text-end small">
      <div>Subtotal: ${Utils.formatMonto(f.subtotal)}</div>
      ${f.descuento ? `<div>Descuento: -${Utils.formatMonto(f.descuento)}</div>` : ''}
      <div>IVA (${f.tasaIva}%): ${Utils.formatMonto(f.iva)}</div>
      <div class="fs-5 fw-bold">Total: ${Utils.formatMonto(f.total)}</div>
    </div>
    ${f.nota ? `<div class="small mt-2"><strong>Nota:</strong> ${Utils.esc(f.nota)}</div>` : ''}`;
  new bootstrap.Modal(document.getElementById('facturaDetalleModal')).show();
}

// ------------------------------------------------------------- impresion
function imprimir(f) {
  const win = window.open('', '_blank', 'width=850,height=950');
  if (!win) { Utils.showToast('Bloqueador de popups activo. Permite las ventanas emergentes.', 'warning'); return; }
  const m = n => Utils.formatMonto(n);
  const filas = f.conceptos.map(c => `<tr><td>${Utils.esc(c.descripcion)}${c.sku ? '<br><small>SKU: ' + Utils.esc(c.sku) + '</small>' : ''}</td>
    <td class="r">${c.cantidad}</td><td>${Utils.esc(c.unidad || '')}</td><td class="r">${m(c.valorUnitario)}</td><td class="r">${m(c.importe)}</td></tr>`).join('');
  win.document.write(`<!DOCTYPE html><html lang="es"><head><meta charset="UTF-8"><title>Factura ${Utils.esc(f.folioTexto)}</title>
<style>
 @page{size:letter;margin:0.5in}*{box-sizing:border-box}body{font-family:'Segoe UI',Arial,sans-serif;font-size:10pt;color:#222;position:relative}
 h1{font-size:20pt;margin:0}.top{display:flex;justify-content:space-between;border-bottom:3px solid #3E63DD;padding-bottom:10px;margin-bottom:14px}
 .folio{text-align:right}.folio b{font-size:15pt;color:#3E63DD}.cols{display:flex;gap:20px;margin-bottom:14px}.cols>div{flex:1;border:1px solid #ddd;border-radius:6px;padding:8px 10px}
 .cols h3{margin:0 0 4px;font-size:9pt;text-transform:uppercase;color:#666}
 table{width:100%;border-collapse:collapse}th{background:#0E1526;color:#fff;font-size:9pt;text-align:left;padding:6px}td{padding:6px;border-bottom:1px solid #eee;vertical-align:top}
 .r{text-align:right}.tot{width:260px;margin:14px 0 0 auto}.tot td{border:0;padding:3px 6px}.tot .g td{font-size:13pt;font-weight:700;border-top:2px solid #222}
 .meta{margin:10px 0;font-size:9pt}.foot{margin-top:30px;font-size:8pt;color:#777;text-align:center;border-top:1px solid #ddd;padding-top:8px}
 .marca{position:fixed;top:40%;left:12%;font-size:90pt;font-weight:800;color:rgba(220,38,38,.18);transform:rotate(-25deg)}
</style></head><body>
${f.estado === 'CANCELADA' ? '<div class="marca">CANCELADA</div>' : ''}
<div class="top"><div><h1>FACTURA</h1><div>${Utils.esc(f.emisorNombre)}</div></div>
<div class="folio"><b>${Utils.esc(f.folioTexto)}</b><br>${Utils.formatDateTime(f.fecha)}<br>Venta #${f.idVenta}</div></div>
<div class="cols">
 <div><h3>Emisor</h3><b>${Utils.esc(f.emisorNombre)}</b><br>RFC: ${Utils.esc(f.emisorRfc)}<br>Régimen fiscal: ${Utils.esc(f.emisorRegimen || '—')}<br>Lugar de expedición: ${Utils.esc(f.emisorCp || '—')}</div>
 <div><h3>Receptor</h3><b>${Utils.esc(f.receptorNombre)}</b><br>RFC: ${Utils.esc(f.receptorRfc)}<br>Régimen fiscal: ${Utils.esc(f.receptorRegimen || '—')}<br>C.P.: ${Utils.esc(f.receptorCp || '—')}${f.receptorDomicilio ? '<br>' + Utils.esc(f.receptorDomicilio) : ''}</div>
</div>
<table><thead><tr><th>Concepto</th><th class="r">Cant.</th><th>Unidad</th><th class="r">V. unitario</th><th class="r">Importe</th></tr></thead><tbody>${filas}</tbody></table>
<table class="tot">
 <tr><td>Subtotal</td><td class="r">${m(f.subtotal)}</td></tr>
 ${f.descuento ? `<tr><td>Descuento</td><td class="r">-${m(f.descuento)}</td></tr>` : ''}
 <tr><td>IVA ${f.tasaIva}%</td><td class="r">${m(f.iva)}</td></tr>
 <tr class="g"><td>Total</td><td class="r">${m(f.total)}</td></tr>
</table>
<div class="meta"><b>Método de pago:</b> ${f.metodoPago === 'PPD' ? 'PPD - Pago en parcialidades o diferido' : 'PUE - Pago en una sola exhibición'} &nbsp; <b>Forma de pago:</b> ${Utils.esc(f.formaPago || '')}</div>
${f.nota ? `<div class="meta"><b>Nota:</b> ${Utils.esc(f.nota)}</div>` : ''}
${f.estado === 'CANCELADA' ? `<div class="meta" style="color:#b91c1c"><b>Cancelada:</b> ${Utils.formatDateTime(f.fechaCancelacion)} — ${Utils.esc(f.motivoCancelacion || '')}</div>` : ''}
<div class="foot">Factura interna. No es un CFDI ni tiene validez ante el SAT.</div>
</body></html>`);
  win.document.close();
  win.focus();
  setTimeout(() => win.print(), 300);
}
