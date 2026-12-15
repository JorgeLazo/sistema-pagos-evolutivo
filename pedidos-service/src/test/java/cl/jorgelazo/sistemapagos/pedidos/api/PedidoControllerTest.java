package cl.jorgelazo.sistemapagos.pedidos.api;

import cl.jorgelazo.sistemapagos.pedidos.application.PedidoService;
import cl.jorgelazo.sistemapagos.pedidos.domain.EstadoPedido;
import cl.jorgelazo.sistemapagos.shared.exception.GlobalExceptionHandler;
import cl.jorgelazo.sistemapagos.shared.exception.RecursoNoEncontradoException;
import cl.jorgelazo.sistemapagos.shared.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PedidoController.class)
@Import(GlobalExceptionHandler.class)
class PedidoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PedidoService pedidoService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @Test
    @WithMockUser(roles = "USER")
    void deberiaRetornar201AlCrearPedidoValido() throws Exception {
        PedidoResponse respuestaMock = new PedidoResponse(
                1L, 1001L, new BigDecimal("25000"), "CLP", EstadoPedido.CREADO, OffsetDateTime.now()
        );
        when(pedidoService.crear(any(CrearPedidoRequest.class))).thenReturn(respuestaMock);

        mockMvc.perform(post("/api/v1/pedidos")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"clienteId": 1001, "monto": 25000, "moneda": "CLP"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.estado").value("CREADO"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void deberiaRetornar400CuandoMontoEsNegativo() throws Exception {
        mockMvc.perform(post("/api/v1/pedidos")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"clienteId": 1001, "monto": -500, "moneda": "CLP"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Error de validación en los datos enviados"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void deberiaRetornar404ConProblemDetailCuandoPedidoNoExiste() throws Exception {
        when(pedidoService.buscarPorId(999L))
                .thenThrow(new RecursoNoEncontradoException("Pedido no encontrado con ID: 999"));

        mockMvc.perform(get("/api/v1/pedidos/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso no encontrado"));
    }
}
