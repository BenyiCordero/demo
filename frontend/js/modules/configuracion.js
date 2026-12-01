const CAMPOS = {
  fondoCajaChica: 'cfg-fondoCajaChica',
  tasaInteresMoraPagare: 'cfg-tasaInteresMoraPagare',
  diasListaNegra: 'cfg-diasListaNegra',
  titularPagare: 'cfg-titularPagare',
  descripcionEmpresa: 'cfg-descripcionEmpresa',
  direccionEmpresa: 'cfg-direccionEmpresa',
  facturaRazonSocial: 'cfg-facturaRazonSocial',
  facturaRfc: 'cfg-facturaRfc',
  facturaRegimen: 'cfg-facturaRegimen',
  facturaCp: 'cfg-facturaCp',
  facturaSerie: 'cfg-facturaSerie',
  ivaTasa: 'cfg-ivaTasa',
  preciosIncluyenIva: 'cfg-preciosIncluyenIva'
};

// Datos fiscales: pueden quedar vacios hasta que se configure la facturacion.
const OPCIONALES = new Set(['facturaRazonSocial', 'facturaRfc', 'facturaRegimen', 'facturaCp']);

const REGIMENES = [
  ['601', 'General de Ley Personas Morales'], ['603', 'Personas Morales con Fines no Lucrativos'],
  ['605', 'Sueldos y Salarios'], ['606', 'Arrendamiento'], ['607', 'Enajenaci\u00f3n o Adquisici\u00f3n de Bienes'],
  ['608', 'Dem\u00e1s Ingresos'], ['612', 'Personas F\u00edsicas con Act. Empresariales'],
  ['616', 'Sin Obligaciones Fiscales'], ['621', 'Incorporaci\u00f3n Fiscal'],
  ['625', 'Plataformas Tecnol\u00f3gicas'], ['626', 'Simplificado de Confianza']
];

function valorCampo(clave, el) {
  if (el.type === 'checkbox') return el.checked ? 'true' : 'false';
  return el.value;
}

let configs = [];

export function init() {
  const reg = document.getElementById('cfg-facturaRegimen');
  if (reg) reg.innerHTML = '<option value="">Selecciona...</option>' +
    REGIMENES.map(r => `<option value="${r[0]}">${r[0]} - ${r[1]}</option>`).join('');
  bindEvents();
  cargar();
}

function bindEvents() {
  if (!Utils.hasPermiso('CONFIGURACION_EDITAR')) {
    const btn = document.getElementById('btnGuardarConfig');
    if (btn) btn.style.display = 'none';
  }
  document.getElementById('btnGuardarConfig')?.addEventListener('click', guardarTodo);
  document.querySelectorAll('.form-control').forEach(i => {
    i.addEventListener('keydown', e => { if (e.key === 'Enter') guardarTodo(); });
  });
}

async function cargar() {
  try {
    configs = await API.get('/configuraciones');
    configs.forEach(c => {
      const id = CAMPOS[c.clave];
      if (!id) return;
      const el = document.getElementById(id);
      if (el) { if (el.type === 'checkbox') el.checked = String(c.valor).toLowerCase() === 'true'; else el.value = c.valor; }
      const desc = document.getElementById('desc-' + c.clave);
      if (desc) desc.textContent = c.descripcion || '';
    });
  } catch (err) {
    Utils.showToast(err.message, 'error');
  }
}

async function guardarTodo() {
  let ok = true;
  for (const c of configs) {
    const id = CAMPOS[c.clave];
    if (!id) continue;
    const el = document.getElementById(id);
    const valor = el ? valorCampo(c.clave, el) : c.valor;
    if (valor === '' && !OPCIONALES.has(c.clave)) { Utils.showToast('El campo ' + c.clave + ' no puede estar vac&iacute;o', 'warning'); ok = false; break; }
    try {
      await API.put('/configuraciones/' + encodeURIComponent(c.clave), { clave: c.clave, valor: ['facturaRfc', 'facturaSerie'].includes(c.clave) ? String(valor).trim().toUpperCase() : String(valor).trim() });
    } catch (err) {
      Utils.showToast(err.message, 'error');
      ok = false;
      break;
    }
  }
  if (ok) Utils.showToast('Configuraci&oacute;n guardada', 'success');
}