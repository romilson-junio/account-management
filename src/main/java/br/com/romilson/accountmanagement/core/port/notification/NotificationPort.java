package br.com.romilson.accountmanagement.core.port.notification;

import br.com.romilson.accountmanagement.core.model.Notification;

public interface NotificationPort {

    void send(Notification notification);
}
