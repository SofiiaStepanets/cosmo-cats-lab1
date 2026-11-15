package lab1.controller;

import lab1.dto.DeliveryInfoDTO;
import lab1.exception.DeliveryInfoNotFoundException;
import lab1.exception.GlobalExceptionHandler;
import lab1.service.DeliveryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class DeliveryControllerTest {

    private DeliveryService deliveryService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        deliveryService = mock(DeliveryService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new DeliveryController(deliveryService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getDeliveryInfoShouldReturnInfo() throws Exception {
        DeliveryInfoDTO info = new DeliveryInfoDTO();
        info.setOrderId(123L);
        info.setStatus("SHIPPED");
        info.setCarrier("DHL");
        when(deliveryService.getDeliveryInfo(123L)).thenReturn(info);

        mockMvc.perform(get("/api/v1/delivery/123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(123))
                .andExpect(jsonPath("$.status").value("SHIPPED"))
                .andExpect(jsonPath("$.carrier").value("DHL"));
    }

    @Test
    void getDeliveryInfoShouldReturnNotFoundProblem() throws Exception {
        when(deliveryService.getDeliveryInfo(999L)).thenThrow(new DeliveryInfoNotFoundException(999L));

        mockMvc.perform(get("/api/v1/delivery/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("https://cosmo-cats.market/errors/delivery-not-found"))
                .andExpect(jsonPath("$.detail").value("Delivery information for order 999 not found."));
    }
}
