
package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import ma.est.hotelservices.modele.Notification;

class NotificationServiceTest {

    private final NotificationService service = new NotificationService();

    @Test
    void simulerDoitAjouterUneNotification() {
        service.simuler("C01", "Confirmation R01");

        assertEquals(1, service.getNotifications().size());

        Notification notification = service.getNotifications().get(0);

        assertEquals("C01", notification.getDestinataire());
        assertEquals("Confirmation R01", notification.getMessage());
    }

    @Test
    void getNotificationsDoitRetournerUneListeNonModifiable() {
        service.simuler("C01", "Confirmation R01");

        assertThrows(
                UnsupportedOperationException.class,
                () -> service.getNotifications().clear()
        );
    }
}
