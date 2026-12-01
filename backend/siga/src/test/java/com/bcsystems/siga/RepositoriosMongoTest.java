package com.bcsystems.siga;

import com.bcsystems.siga.domain.*;
import com.bcsystems.siga.domain.Rol;
import com.bcsystems.siga.domain.en.*;
import com.bcsystems.siga.repository.*;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integración de los repositorios contra un MongoDB real (replica set, ver docker-compose.mongo.yml).
 * Usa una base temporal que se borra al terminar. Otra URI: -Dtest.mongodb.uri=...
 */
@SpringBootTest(properties = {
        "spring.mongodb.uri=${test.mongodb.uri:mongodb://127.0.0.1:27018/siga-test-repos?replicaSet=rs0&directConnection=true}",
        "application.security.jwt.secret-key=dGVzdC10ZXN0LXRlc3QtdGVzdC10ZXN0LXRlc3QtdGVzdC10ZXN0LXRlc3Q="
})
class RepositoriosMongoTest {

    @Autowired MongoTemplate mongo;
    @Autowired SucursalRepository sucursales;
    @Autowired CajaRepository cajas;
    @Autowired CategoriaRepository categorias;
    @Autowired ProductoRepository productos;
    @Autowired InventarioSucursalRepository inventarios;
    @Autowired ClienteRepository clientes;
    @Autowired PersonaRepository personas;
    @Autowired TokenRepository tokens;
    @Autowired VentaRepository ventas;
    @Autowired VentaDetalleRepository detalles;
    @Autowired VentaPagoRepository pagos;
    @Autowired CreditoRepository creditos;
    @Autowired AbonoRepository abonos;
    @Autowired ReservaProductoRepository reservas;
    @Autowired ProductoMultimediaRepository multimedia;
    @Autowired PermisoRepository permisos;
    @Autowired RolRepository roles;
    @Autowired TipoPagoRepository tiposPago;

    static Integer idSucursal, idCaja, idProducto, idCategoria, idVenta, idCliente, idPersona;

    @BeforeAll
    static void limpiar(@Autowired MongoTemplate mongo) {
        mongo.getDb().drop();
    }

    @AfterAll
    static void borrar(@Autowired MongoTemplate mongo) {
        mongo.getDb().drop();
    }

    @Test
    void flujoCompleto() {
        LocalDateTime ahora = LocalDateTime.now().withNano(0);

        // --- ids enteros autoincrementales + findById(Integer) ---
        Sucursal suc = sucursales.save(Sucursal.builder().nombre("Centro").activa(true).build());
        idSucursal = suc.getIdSucursal();
        assertThat(idSucursal).isPositive();
        assertThat(suc.getId()).isNotBlank(); // ObjectId
        assertThat(sucursales.findById(idSucursal)).get().extracting(Sucursal::getNombre).isEqualTo("Centro");
        assertThat(sucursales.existsById(idSucursal)).isTrue();
        assertThat(sucursales.findAllByIntegerIds(List.of(idSucursal))).hasSize(1);

        // --- DBRef + desnormalizado (caja -> sucursal) ---
        Caja caja = cajas.save(Caja.builder().nombre("C1").sucursal(suc).estado(CajaEstado.ABIERTA).activa(true).build());
        idCaja = caja.getIdCaja();
        assertThat(caja.getSucursalIdSucursal()).isEqualTo(idSucursal);
        assertThat(cajas.findBySucursalIdSucursalAndActivaTrue(idSucursal)).hasSize(1);
        assertThat(cajas.findById(idCaja).orElseThrow().getSucursal().getNombre()).isEqualTo("Centro"); // lazy

        // --- producto, categoría, inventario ---
        Categoria cat = categorias.save(Categoria.builder().nombre("Telas").build());
        idCategoria = cat.getIdCategoria();
        Producto prod = productos.save(Producto.builder().sku("SKU-1").nombre("Rollo azul").categoria(cat)
                .stockActual(new BigDecimal("10.50")).stockMinimo(new BigDecimal("2")).costoPromedio(100.0).build());
        idProducto = prod.getIdProducto();
        inventarios.save(InventarioSucursal.builder().producto(prod).sucursal(suc).stock(new BigDecimal("10.50")).build());
        assertThat(productos.findBySkuIgnoreCase("sku-1")).isPresent();
        assertThat(productos.buscarConFiltros("azul", true, idSucursal, idCategoria, PageRequest.of(0, 10)).getContent())
                .extracting(Producto::getSku).containsExactly("SKU-1");
        assertThat(productos.buscarConFiltros("azul", true, 9999, null, PageRequest.of(0, 10)).getTotalElements()).isZero();
        assertThat(productos.buscarParaVentaProyectado("rollo", idSucursal, null, PageRequest.of(0, 10)).getContent())
                .extracting(p -> p.idProducto()).containsExactly(idProducto);
        assertThat(productos.sumStockActual()).isEqualByComparingTo("10.50");
        assertThat(productos.sumCostoTotalInventario()).isEqualTo(1050.0);
        assertThat(productos.countByActivoTrue()).isEqualTo(1);
        assertThat(prod.getFechaCreacion()).isNotNull(); // @CreatedDate

        // referencias inversas de solo lectura
        assertThat(productos.findById(idProducto).orElseThrow().getInventarioSucursales()).hasSize(1);
        assertThat(inventarios.findByProductoIdProductoAndSucursalIdSucursal(idProducto, idSucursal)).isPresent();
        var proy = inventarios.findProyeccionPorIds(idSucursal, List.of(idProducto));
        assertThat(proy).hasSize(1);
        assertThat(proy.get(0).sucursalNombre()).isEqualTo("Centro");
        assertThat(inventarios.sumCostoPorSucursal()).hasSize(1);
        assertThat((Double) inventarios.sumCostoPorSucursal().get(0)[1]).isEqualTo(1050.0);

        // --- venta (dos niveles de referencia) ---
        Cliente cli = clientes.save(Cliente.builder().nombre("Ana").apellidoPaterno("López").telefono("5551234")
                .activo(true).tieneCredito(true).enListaNegra(false).build());
        idCliente = cli.getIdCliente();
        Persona usr = personas.save(Persona.builder().nombre("Luis").apellido("Pérez").usuario("luis").activa(true).build());
        idPersona = usr.getIdPersona();
        Venta venta = ventas.save(Venta.builder().caja(caja).cliente(cli).usuario(usr).tipoVenta(TipoVenta.CREDITO)
                .estado(EstadoVenta.ESPERA).total(500.0).fecha(ahora).build());
        idVenta = venta.getIdVenta();
        assertThat(venta.getCajaSucursalIdSucursal()).isEqualTo(idSucursal);
        assertThat(ventas.findByCajaIdCajaAndEstadoOrderByFechaDesc(idCaja, EstadoVenta.ESPERA)).hasSize(1);
        assertThat(ventas.findByCajaSucursalIdSucursalAndEstadoInOrderByFechaDesc(idSucursal, List.of(EstadoVenta.ESPERA, EstadoVenta.COMPLETADA))).hasSize(1);
        assertThat(ventas.listarConFiltros(idSucursal, null, EstadoVenta.ESPERA, ahora.minusDays(1), ahora.plusDays(1), PageRequest.of(0, 5)).getContent()).hasSize(1);
        assertThat(ventas.listarConFiltros(null, null, EstadoVenta.CANCELADA, null, null, PageRequest.of(0, 5)).getContent()).isEmpty();

        detalles.save(VentaDetalle.builder().venta(venta).producto(prod).cantidad(new BigDecimal("3.25")).precioUnitario(10.0).subtotal(32.5).build());
        assertThat(detalles.findByVentaIdVenta(idVenta)).hasSize(1);
        assertThat(detalles.sumCantidadEnEspera(idProducto, idSucursal)).isEqualByComparingTo("3.25");
        assertThat(detalles.sumCantidadEnEspera(idProducto, 9999)).isEqualByComparingTo("0");

        pagos.save(VentaPago.builder().venta(venta).monto(500.0).build());
        assertThat(pagos.findByCajaAndFechaRange(idCaja, ahora.minusHours(1), ahora.plusHours(1))).hasSize(1);

        // --- crédito / abonos ---
        Credito cred = creditos.save(Credito.builder().folio("CR-1").venta(venta).cliente(cli).usuario(usr)
                .montoOriginal(500.0).saldoPendiente(500.0).estado(EstadoCredito.ACTIVO).fechaCreacion(ahora).build());
        assertThat(creditos.findByVentaIdVenta(idVenta)).isPresent();
        assertThat(creditos.findByClienteIdClienteAndEstadoOrderByFechaCreacionDesc(idCliente, EstadoCredito.ACTIVO)).hasSize(1);
        assertThat(creditos.sumarSaldoPendiente()).isEqualTo(500.0);
        assertThat(creditos.existsByFolio("CR-1")).isTrue();
        abonos.save(Abono.builder().credito(cred).monto(100.0).tipo(TipoAbono.values()[0]).usuario(usr).caja(caja).fecha(ahora).build());
        assertThat(abonos.findByCreditoIdCreditoOrderByFechaDesc(cred.getIdCredito())).hasSize(1);
        assertThat(abonos.findMaxFechaByCliente(idCliente)).contains(ahora);

        // --- clientes: búsqueda ---
        assertThat(clientes.buscar("lópez", PageRequest.of(0, 5)).getTotalElements()).isEqualTo(1);
        assertThat(clientes.buscar("5551", PageRequest.of(0, 5)).getTotalElements()).isEqualTo(1);
        assertThat(clientes.buscarConActivo("zzz", true, PageRequest.of(0, 5)).getTotalElements()).isZero();
        assertThat(clientes.findCreditClients(PageRequest.of(0, 5)).getTotalElements()).isEqualTo(1);

        // --- reservas / multimedia ---
        reservas.save(ReservaProducto.builder().caja(caja).idProducto(idProducto).cantidad(new BigDecimal("2")).expiraEn(ahora.plusHours(1)).build());
        assertThat(reservas.sumCantidadReservada(idProducto, idSucursal, ahora)).isEqualByComparingTo("2");
        assertThat(reservas.findByCajaSucursalIdSucursal(idSucursal)).hasSize(1);
        assertThat(multimedia.maxOrden(idProducto)).isEqualTo(-1);
        multimedia.save(ProductoMultimedia.builder().producto(prod).tipo("IMAGEN").url("u").orden(4).build());
        assertThat(multimedia.maxOrden(idProducto)).isEqualTo(4);
        reservas.deleteByCajaIdCaja(idCaja);
        assertThat(reservas.findByCajaIdCaja(idCaja)).isEmpty();
    }

    @Test
    void personasRolesYTokens() {
        Permiso p = permisos.findByClave("VENTA_X").orElseGet(() -> permisos.save(
                Permiso.builder().clave("VENTA_X").nombre("x").modulo("ventas").activo(true).build()));
        Rol rol = roles.save(Rol.builder().nombre("VENDEDOR_T").esSistema(false).activo(true).permisos(List.of(p)).build());
        Persona persona = personas.save(Persona.builder().nombre("Mia").apellido("Soto").usuario("mia_t").activa(true).rol(rol).build());
        assertThat(persona.getRolIdRol()).isEqualTo(rol.getIdRol());
        assertThat(personas.findByUsuarioIgnoreCase("MIA_T")).isPresent();
        assertThat(personas.existsByUsuarioIgnoreCaseAndIdPersonaNot("mia_t", persona.getIdPersona())).isFalse();
        assertThat(personas.buscar(true, "vendedor_t", PageRequest.of(0, 5)).getContent())
                .extracting(Persona::getUsuario).containsExactly("mia_t");            // por nombre de rol
        assertThat(personas.findById(persona.getIdPersona()).orElseThrow().getRol().getPermisos()).hasSize(1);
        assertThat(permisos.findAllModulos()).contains("ventas");

        // tokens: sparse unique, @Update atómico
        Token t1 = tokens.save(Token.builder().tokenHash("h1").refreshTokenHash("r1").sessionFamily("fam").isRevoked(false).isExpired(false).persona(persona).build());
        tokens.save(Token.builder().isRevoked(false).isExpired(false).persona(persona).build()); // sin hash: permitido
        assertThat(tokens.findAllValidTokensByPersona(persona.getIdPersona())).hasSize(2);
        assertThat(tokens.consumeRefreshToken(t1.getIdToken())).isEqualTo(1);
        assertThat(tokens.consumeRefreshToken(t1.getIdToken())).isZero();            // ya consumido
        assertThat(tokens.revokeAllByPersonaId(persona.getIdPersona())).isEqualTo(1);
        assertThat(tokens.findAllValidTokensByPersona(persona.getIdPersona())).isEmpty();
    }
}
