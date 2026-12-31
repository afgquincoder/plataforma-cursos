package co.forja.mail;

/** Puerto de envío de correos. Hoy lo implementa Brevo. */
public interface Mailer {

    /** false si faltan las variables de entorno del proveedor. */
    boolean enabled();

    void send(String to, String subject, String text);
}
