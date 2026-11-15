package lab1.service;

import lab1.client.DeliveryClient;
import lab1.dto.DeliveryInfoDTO;
import lab1.exception.DeliveryInfoNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DeliveryServiceTest {

    private final DeliveryClient client = mock(DeliveryClient.class);
    private final DeliveryService service = new DeliveryService(client);

    @Test
    void shouldReturnInfoFromClient() {
        DeliveryInfoDTO info = new DeliveryInfoDTO();
        when(client.getDeliveryInfo(1L)).thenReturn(info);

        assertSame(info, service.getDeliveryInfo(1L));
    }

    @Test
    void shouldTranslateUpstream404IntoOwnException() {
        when(client.getDeliveryInfo(999L)).thenThrow(
                HttpClientErrorException.create(HttpStatus.NOT_FOUND, "Not Found", HttpHeaders.EMPTY, new byte[0], null));

        DeliveryInfoNotFoundException ex = assertThrows(DeliveryInfoNotFoundException.class,
                () -> service.getDeliveryInfo(999L));
        assertEquals(999L, ex.getOrderId());
    }
}
